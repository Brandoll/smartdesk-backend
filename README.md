# SmartDesk Backend

Este es el backend de la plataforma SaaS **SmartDesk**, un sistema multi-tenant de ticketing. Está construido con Java 21, Spring Boot y PostgreSQL.

## Requisitos Previos

Asegúrate de tener instalados los siguientes componentes en tu máquina:

- [Docker](https://www.docker.com/get-started) y Docker Compose
- [Java 21](https://jdk.java.net/21/) (Opcional, si deseas correrlo localmente sin Docker)
- [Maven](https://maven.apache.org/) (Opcional, para compilar manualmente)

## Configuración del Entorno

1. Copia el archivo de ejemplo para crear tu propio archivo de variables de entorno:
   ```bash
   cp .env.example .env
   ```
2. Abre el archivo `.env` y configura las variables según tu entorno (puedes dejar las que vienen por defecto para desarrollo local).

## Despliegue con Docker (Recomendado)

El proyecto incluye un archivo `docker-compose.yml` que levantará tanto la base de datos PostgreSQL como la aplicación Spring Boot.

Para levantar los contenedores, ejecuta:

```bash
docker-compose up -d
```

Para ver los logs de la aplicación:

```bash
docker-compose logs -f app
```

Para detener los contenedores:

```bash
docker-compose down
```

La API estará disponible en: `http://localhost:8080`

## Desarrollo Local (Sin Docker para la App)

Si prefieres ejecutar la aplicación localmente en tu IDE (IntelliJ, Eclipse, VS Code) y usar Docker solo para la base de datos:

1. Levanta solo la base de datos:
   ```bash
   docker-compose up -d db
   ```
2. Ejecuta la aplicación usando el wrapper de Maven:
   ```bash
   ./mvnw spring-boot:run
   ```

## Estructura del Proyecto

- `src/main/java`: Código fuente de la aplicación.
- `src/main/resources`: Archivos de configuración (como `application.yml` y migraciones de Flyway si las hay).
- `Dockerfile`: Definición de la imagen Docker para la aplicación.
- `docker-compose.yml`: Orquestación de contenedores para desarrollo y despliegue.

## Consideraciones Adicionales

- **Migraciones de Base de Datos**: Asegúrate de que las migraciones de Flyway se ejecuten correctamente al iniciar la aplicación.
- **Seguridad**: Recuerda cambiar el `JWT_SECRET` y las contraseñas de la base de datos para entornos de producción.
