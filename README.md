# DevTest Platform

Plataforma de evaluaciones técnicas con ejecución de código en contenedores aislados (Java, Python, JavaScript, TypeScript y COBOL), construida con Spring Boot, Angular y MySQL.

## Requisitos previos

- Git
- Docker y Docker Compose (Docker Desktop debe estar en ejecución, ya que el backend levanta contenedores efímeros para el sandbox mediante `/var/run/docker.sock`)
- Puertos `80`, `8080` y `3307` disponibles en el equipo local

## Instalación y ejecución

1. Clonar el repositorio e ingresar al directorio:

```bash
git clone https://github.com/LuisAlexanderBarajas/DevTest-FullStack.git
cd DevTest-FullStack
```

2. Construir las imágenes y levantar los servicios en segundo plano:

```bash
docker compose up --build -d
```

3. (Opcional) Verificar que el backend haya iniciado correctamente y cargado los datos semilla:

```bash
docker compose logs -f backend
```

La primera ejecución compila el proyecto y descarga las imágenes del sandbox, por lo que puede tardar algunos minutos.

## Acceso a los servicios

| Servicio | Dirección / Host | Detalles |
|---|---|---|
| Frontend (Angular) | http://localhost | Interfaz web principal |
| Backend (API REST) | http://localhost:8080 | API v1 |
| Documentación OpenAPI | http://localhost:8080/swagger-ui.html | Contrato de endpoints |
| Health Check (Actuator) | http://localhost:8080/actuator/health | Estado del servicio y probes |
| Base de Datos (MySQL 8) | `localhost:3307` | BD: `mid_challenge_db` / Usuario: `root` / Clave: `admin` |

## Credenciales de prueba

La base de datos se inicializa automáticamente con cinco evaluaciones activas, casos de prueba públicos/ocultos y un historial de intentos para visualizar el podio.

| Rol | Usuario | Contraseña | Propósito |
|---|---|---|---|
| Administrador | `admin` | `Admin123!` | Gestión de evaluaciones y consulta de podio |
| Candidato | `andresQa` | `Candidate123!` | Usuario sin intentos previos para pruebas desde cero |
| Candidatos con historial | `carlosDev`, `lauraCloud`, `sofiaBack`, `diegoFull` | `Candidate123!` | Cuentas con evaluaciones completadas en el podio |

Es posible registrar nuevos candidatos desde la pantalla de registro utilizando nombres de usuario alfanuméricos.

## Gestión y reinicio del entorno

Detener los contenedores conservando los datos de MySQL:

```bash
docker compose down
```

Detener los contenedores y eliminar los volúmenes para reiniciar la base de datos desde cero:

```bash
docker compose down -v
docker compose up -d
```

Si se desea restablecer únicamente los datos de demostración sin detener los contenedores, se puede ejecutar manualmente el script `reset-demo.sql` de la raíz del proyecto sobre la base `mid_challenge_db` en `localhost:3307`.