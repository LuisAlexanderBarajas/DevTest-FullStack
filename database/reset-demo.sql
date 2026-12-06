-- Demo credentials:
-- admin / Admin123!
-- carlosDev, lauraCloud, sofiaBack, diegoFull, andresQa / Candidate123!
USE mid_challenge_db;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE candidate_answers;
TRUNCATE TABLE candidate_assessments;
TRUNCATE TABLE test_cases;
TRUNCATE TABLE questions;
TRUNCATE TABLE assessments;
TRUNCATE TABLE users;

ALTER TABLE candidate_answers AUTO_INCREMENT = 1;
ALTER TABLE candidate_assessments AUTO_INCREMENT = 1;
ALTER TABLE test_cases AUTO_INCREMENT = 1;
ALTER TABLE questions AUTO_INCREMENT = 1;
ALTER TABLE assessments AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- Users
INSERT INTO users (id, username, password, email, role) VALUES
(1, 'admin', '$2a$10$.BTMLussVcrZPEdtLY2M/uGAIQ5tKUn.p.9lBn7fOw8PxP48Kn4RC', 'admin@devtest.demo', 'ROLE_ADMIN'),
(2, 'carlosDev', '$2a$10$TO4xS/OHnsPmH58y5o5.vuaAi7uYpNWtUa1tyX1T.I9kRIP9DLwv.', 'carlos.dev@devtest.demo', 'ROLE_CANDIDATE'),
(3, 'lauraCloud', '$2a$10$TO4xS/OHnsPmH58y5o5.vuaAi7uYpNWtUa1tyX1T.I9kRIP9DLwv.', 'laura.cloud@devtest.demo', 'ROLE_CANDIDATE'),
(4, 'sofiaBack', '$2a$10$TO4xS/OHnsPmH58y5o5.vuaAi7uYpNWtUa1tyX1T.I9kRIP9DLwv.', 'sofia.back@devtest.demo', 'ROLE_CANDIDATE'),
(5, 'diegoFull', '$2a$10$TO4xS/OHnsPmH58y5o5.vuaAi7uYpNWtUa1tyX1T.I9kRIP9DLwv.', 'diego.full@devtest.demo', 'ROLE_CANDIDATE'),
(6, 'andresQa', '$2a$10$TO4xS/OHnsPmH58y5o5.vuaAi7uYpNWtUa1tyX1T.I9kRIP9DLwv.', 'andres.qa@devtest.demo', 'ROLE_CANDIDATE');

-- Assessments: each assessment totals 100 points across its questions.
INSERT INTO assessments (id, name, description, time_limit_minutes, question_count, is_active) VALUES
(1, 'Fundamentos de Lógica y Algoritmia', 'Resuelve cada problema leyendo los datos desde stdin y escribiendo únicamente el resultado solicitado en stdout.', 45, 3, 1),
(2, 'Manipulación de Cadenas y Texto', 'Procesa texto desde stdin. Para el conteo de vocales ignora mayúsculas/minúsculas; para palíndromos ignora espacios y diferencias entre mayúsculas/minúsculas.', 50, 2, 1),
(3, 'Arreglos y Procesamiento de Secuencias', 'Cada entrada de arreglo comienza con n y continúa con n enteros. Escribe el resultado solicitado sin etiquetas.', 60, 3, 1),
(4, 'Matemática Computacional', 'Implementa factorial para n entre 0 y 12 y genera los primeros n términos de Fibonacci comenzando por 0, 1.', 45, 2, 1),
(5, 'Retos de Negocio y Validaciones', 'Aplica las reglas de descuento y cuenta calificaciones aprobatorias según las descripciones de cada pregunta.', 40, 2, 1);

-- Questions.
INSERT INTO questions (id, assessment_id, title, description, allowed_languages, score) VALUES
(1, 1, 'Suma de dos números', 'Lee dos enteros separados por espacios y escribe su suma. Puntuación: 40.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 40),
(2, 1, 'Número par o impar', 'Lee un entero y escribe PAR si es divisible entre 2; en otro caso escribe IMPAR. Puntuación: 15.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 15),
(3, 1, 'Mayor de tres números', 'Lee tres enteros separados por espacios y escribe el mayor. Puntuación: 45.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 45),
(4, 2, 'Contar vocales', 'Lee una línea completa y escribe cuántas vocales ASCII contiene, sin distinguir mayúsculas/minúsculas. Puntuación: 40.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 40),
(5, 2, 'Palíndromo', 'Lee una línea. Ignora espacios y mayúsculas/minúsculas; escribe SI si es palíndromo o NO si no lo es. Puntuación: 60.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 60),
(6, 3, 'Suma de elementos', 'Lee n y luego n enteros; escribe la suma de todos los elementos. Puntuación: 40.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 40),
(7, 3, 'Elemento máximo', 'Lee n y luego n enteros; escribe el valor máximo. Puntuación: 15.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 15),
(8, 3, 'Invertir lista', 'Lee n y luego n enteros; escribe los elementos en orden inverso, separados por un espacio. Puntuación: 45.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 45),
(9, 4, 'Factorial', 'Lee n (0 <= n <= 12) y escribe n factorial. Puntuación: 40.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 40),
(10, 4, 'Serie de Fibonacci', 'Lee n y escribe los primeros n términos de Fibonacci empezando por 0, separados por un espacio. Puntuación: 60.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 60),
(11, 5, 'Cálculo de descuento por rangos', 'Lee un importe entero. Menos de 1000: sin descuento; de 1000 a 4999: 5%; 5000 o más: 10%. Los datos son múltiplos que producen importes enteros. Escribe el total a pagar como entero. Puntuación: 40.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 40),
(12, 5, 'Contador de aprobados', 'Lee n y luego n calificaciones enteras de 0 a 100; cuenta como aprobadas las calificaciones mayores o iguales a 70. Escribe la cantidad. Puntuación: 60.', 'JAVA,PYTHON,JAVASCRIPT,TYPESCRIPT,COBOL', 60);

-- Test cases. 
INSERT INTO test_cases (id, question_id, input_data, expected_output, is_hidden) VALUES
(1, 1, '3 5', '8', 0),
(2, 1, '-2 7', '5', 1),
(3, 1, '0 0', '0', 0),
(4, 1, '1000000 2500000', '3500000', 1),
(5, 2, '8', 'PAR', 1),
(6, 2, '-3', 'IMPAR', 0),
(7, 2, '0', 'PAR', 0),
(8, 3, '3 5 1', '5', 0),
(9, 3, '-5 -1 -10', '-1', 1),
(10, 3, '9 9 2', '9', 1),
(11, 4, 'programacion', '5', 1),
(12, 4, 'aeiou', '5', 0),
(13, 4, 'rhythm', '0', 0),
(14, 4, 'DevTest 2026', '2', 1),
(15, 5, 'reconocer', 'SI', 0),
(16, 5, 'Anita lava la tina', 'SI', 1),
(17, 5, 'Hola', 'NO', 1),
(18, 5, '1221', 'SI', 0),
(19, 6, CONCAT('5', CHAR(10), '1 2 3 4 5'), '15', 0),
(20, 6, CONCAT('4', CHAR(10), '-2 0 7 1'), '6', 1),
(21, 6, CONCAT('1', CHAR(10), '9'), '9', 0),
(22, 6, CONCAT('6', CHAR(10), '10 -10 3 2 0 5'), '10', 1),
(23, 7, CONCAT('5', CHAR(10), '-4 -1 -8 2 0'), '2', 1),
(24, 7, CONCAT('4', CHAR(10), '7 7 1 3'), '7', 0),
(25, 7, CONCAT('3', CHAR(10), '-9 -2 -5'), '-2', 0),
(26, 8, CONCAT('5', CHAR(10), '1 2 3 4 5'), '5 4 3 2 1', 0),
(27, 8, CONCAT('4', CHAR(10), '10 -1 0 8'), '8 0 -1 10', 1),
(28, 8, CONCAT('1', CHAR(10), '42'), '42', 0),
(29, 9, '0', '1', 1),
(30, 9, '1', '1', 0),
(31, 9, '5', '120', 1),
(32, 9, '7', '5040', 0),
(33, 10, '1', '0', 0),
(34, 10, '2', '0 1', 1),
(35, 10, '6', '0 1 1 2 3 5', 0),
(36, 11, '800', '800', 1),
(37, 11, '2000', '1900', 0),
(38, 11, '5000', '4500', 1),
(39, 12, CONCAT('5', CHAR(10), '60 70 85 69 100'), '3', 0),
(40, 12, CONCAT('4', CHAR(10), '0 69 70 71'), '2', 1),
(41, 12, CONCAT('3', CHAR(10), '90 90 90'), '3', 1),
(42, 12, CONCAT('6', CHAR(10), '55 66 77 88 99 100'), '4', 0);

-- Completed demo attempts.
INSERT INTO candidate_assessments (id, user_id, assessment_id, status, total_score, started_at, submitted_at) VALUES
(1, 2, 1, 'COMPLETED', 100, '2026-12-01 09:00:00', '2026-12-01 09:31:00'),
(2, 2, 3, 'COMPLETED', 85,  '2026-12-02 10:00:00', '2026-12-02 10:42:00'),
(3, 2, 5, 'COMPLETED', 70,  '2026-12-03 09:00:00', '2026-12-03 09:25:00'),
(4, 3, 1, 'COMPLETED', 85,  '2026-12-01 11:00:00', '2026-12-01 11:29:00'),
(5, 3, 2, 'COMPLETED', 100, '2026-12-02 13:00:00', '2026-12-02 13:36:00'),
(6, 3, 4, 'COMPLETED', 70,  '2026-12-03 14:00:00', '2026-12-03 14:31:00'),
(7, 4, 2, 'COMPLETED', 70,  '2026-12-01 14:00:00', '2026-12-01 14:38:00'),
(8, 4, 3, 'COMPLETED', 100, '2026-12-02 09:00:00', '2026-12-02 09:48:00'),
(9, 4, 5, 'COMPLETED', 85,  '2026-12-03 10:00:00', '2026-12-03 10:29:00'),
(10, 5, 1, 'COMPLETED', 50, '2026-12-01 15:00:00', '2026-12-01 15:34:00'),
(11, 5, 4, 'COMPLETED', 70, '2026-12-02 15:00:00', '2026-12-02 15:33:00'),
(12, 5, 5, 'COMPLETED', 100, '2026-12-04 09:00:00', '2026-12-04 09:30:00');

-- Answer scores follow EvaluationService: question score * passed_tests / test_case_count, truncated to int.
INSERT INTO candidate_answers (id, candidate_assessment_id, question_id, submitted_code, passed_tests, score_obtained) VALUES
-- Carlos, assessment 1: 100 points
(1, 1, 1, '// Demo submission', 4, 40),
(2, 1, 2, '// Demo submission', 3, 15),
(3, 1, 3, '// Demo submission', 3, 45),
-- Carlos, assessment 3: 85 points
(4, 2, 6, '// Demo submission', 4, 40),
(5, 2, 7, '// Demo submission', 3, 15),
(6, 2, 8, '// Demo submission', 2, 30),
-- Carlos, assessment 5: 70 points
(7, 3, 11, '// Demo submission', 3, 40),
(8, 3, 12, '// Demo submission', 2, 30),
-- Laura, assessment 1: 85 points
(9, 4, 1, '// Demo submission', 4, 40),
(10, 4, 2, '// Demo submission', 3, 15),
(11, 4, 3, '// Demo submission', 2, 30),
-- Laura, assessment 2: 100 points
(12, 5, 4, '// Demo submission', 4, 40),
(13, 5, 5, '// Demo submission', 4, 60),
-- Laura, assessment 4: 70 points
(14, 6, 9, '// Demo submission', 3, 30),
(15, 6, 10, '// Demo submission', 2, 40),
-- Sofia, assessment 2: 70 points
(16, 7, 4, '// Demo submission', 4, 40),
(17, 7, 5, '// Demo submission', 2, 30),
-- Sofia, assessment 3: 100 points
(18, 8, 6, '// Demo submission', 4, 40),
(19, 8, 7, '// Demo submission', 3, 15),
(20, 8, 8, '// Demo submission', 3, 45),
-- Sofia, assessment 5: 85 points
(21, 9, 11, '// Demo submission', 3, 40),
(22, 9, 12, '// Demo submission', 3, 45),
-- Diego, assessment 1: 50 points
(23, 10, 1, '// Demo submission', 2, 20),
(24, 10, 2, '// Demo submission', 3, 15),
(25, 10, 3, '// Demo submission', 1, 15),
-- Diego, assessment 4: 70 points
(26, 11, 9, '// Demo submission', 3, 30),
(27, 11, 10, '// Demo submission', 2, 40),
-- Diego, assessment 5: 100 points
(28, 12, 11, '// Demo submission', 3, 40),
(29, 12, 12, '// Demo submission', 4, 60);