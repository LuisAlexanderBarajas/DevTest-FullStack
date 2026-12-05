package com.katamid.backend.assessment.service;

import com.katamid.backend.assessment.service.strategy.CodeExecutorFactory;
import com.katamid.backend.assessment.service.strategy.CodeExecutorStrategy;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CodeExecutionService {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("java", "javascript", "python", "typescript", "cobol");

    private final CodeExecutorFactory executorFactory;
    private final MeterRegistry meterRegistry;
    private final String baseTempDir;
    private final boolean isDockerized;

    public CodeExecutionService(CodeExecutorFactory executorFactory, MeterRegistry meterRegistry) {
        this.executorFactory = executorFactory;
        this.meterRegistry = meterRegistry;

        if (System.getenv("DOCKER_MODE") != null) {
            this.baseTempDir = "/app/temp_executions";
            this.isDockerized = true;
        } else {
            this.baseTempDir = System.getProperty("user.dir") + "/temp_executions";
            this.isDockerized = false;
        }
    }

    public String executeTest(String code, String language, String input) {
        String executionId = UUID.randomUUID().toString();
        Path tempDirPath = Paths.get(baseTempDir, executionId);
        String metricLanguage = normalizeLanguage(language);
        String previousLanguage = MDC.get("language");
        String previousUserId = MDC.get("userId");
        long startNanos = System.nanoTime();
        String status = "error";
        MDC.put("language", metricLanguage);

        try {
            log.info("Sandbox execution started executionId={} language={}", executionId, metricLanguage);
            Files.createDirectories(tempDirPath);
            CodeExecutorStrategy strategy = executorFactory.getStrategy(language);

            Files.writeString(tempDirPath.resolve(strategy.getFileName()), code);
            Files.writeString(tempDirPath.resolve("input.txt"), input != null ? input : "");

            String volumeMapping;
            String workDir;
            if (isDockerized) {
                volumeMapping = "code_executions:/app/temp_executions";
                workDir = "/app/temp_executions/" + executionId;
            } else {
                volumeMapping = tempDirPath.toAbsolutePath().toString().replace("\\", "/") + ":/app";
                workDir = "/app";
            }

            String[] dockerCommand = {
                    "docker", "run", "--rm",
                    "--name", executionId,
                    "--memory=256m",
                    "--cpus=0.5",
                    "--network", "none",
                    "-v", volumeMapping,
                    "-w", workDir,
                    strategy.getDockerImage(),
                    "sh", "-c", strategy.getRunCommand() + " < input.txt"
            };

            ProcessBuilder processBuilder = new ProcessBuilder(dockerCommand);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            boolean finished = process.waitFor(5, TimeUnit.SECONDS);

            if (!finished) {
                status = "timeout";
                process.destroyForcibly();
                try {
                    Runtime.getRuntime().exec("docker kill " + executionId);
                } catch (Exception e) {}
                log.warn("Sandbox execution timed out executionId={} language={}", executionId, metricLanguage);
                return "Error: Tiempo límite de ejecución excedido (Timeout).";
            }

            String output = readProcessOutput(process.getInputStream());
            status = process.exitValue() == 0 ? "success" : "error";
            log.info("Sandbox execution finished executionId={} language={} status={} exitCode={}",
                    executionId, metricLanguage, status, process.exitValue());
            return output;

        } catch (Exception e) {
            log.error("Sandbox execution failed executionId={} language={} exceptionType={}",
                    executionId, metricLanguage, e.getClass().getSimpleName());
            return "Error interno de ejecución: " + e.getMessage();
        } finally {
            long durationNanos = System.nanoTime() - startNanos;
            meterRegistry.counter("sandbox.executions", "language", metricLanguage, "status", status).increment();
            Timer.builder("sandbox.duration")
                    .tag("language", metricLanguage)
                    .register(meterRegistry)
                    .record(durationNanos, TimeUnit.NANOSECONDS);
            log.info("Sandbox execution recorded executionId={} language={} status={} durationMs={}",
                    executionId, metricLanguage, status, TimeUnit.NANOSECONDS.toMillis(durationNanos));
            restoreMdcValue("language", previousLanguage);
            restoreMdcValue("userId", previousUserId);
            deleteDirectory(tempDirPath.toFile());
        }
    }

    private String normalizeLanguage(String language) {
        if (language == null) {
            return "unknown";
        }
        String normalized = language.toLowerCase(Locale.ROOT);
        return SUPPORTED_LANGUAGES.contains(normalized) ? normalized : "unknown";
    }

    private void restoreMdcValue(String key, String previousValue) {
        if (previousValue == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, previousValue);
        }
    }

    private String readProcessOutput(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }
        return output.toString().trim();
    }

    private void deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        directoryToBeDeleted.delete();
    }
}