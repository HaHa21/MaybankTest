Demo Application
=================

**Purpose**: Run the Spring Boot demo application locally with a PostgreSQL database using Docker Compose.

**Important files**:
- [demo/src/main/resources/application.properties](demo/src/main/resources/application.properties)
- [docker-compose.yml](docker-compose.yml)

**Prerequisites**
- Java 21 installed and on PATH
- Docker and Docker Compose
- (Optional) Git

**Default configuration**
- Database URL: `jdbc:postgresql://localhost:5432/demo`
- Database user: `myuser`
- Database password: `mypassword`
- Spring Boot server port: `8080`

These defaults are defined in [demo/src/main/resources/application.properties](demo/src/main/resources/application.properties).

**1) Start PostgreSQL with Docker Compose**

```bash
docker compose up -d
docker compose logs -f postgres
```

Wait until the Postgres service becomes healthy (healthcheck passes).

**2) Run the application (recommended: use Maven wrapper)**

On Windows PowerShell:
```powershell
.\demo\mvnw.cmd -f demo spring-boot:run
```
On macOS / Linux:
```bash
./demo/mvnw -f demo spring-boot:run
```

To run on a different port:
```powershell
.\demo\mvnw.cmd -f demo spring-boot:run -Dserver.port=8081
```

**Swagger UI**

Once the application is running, open the browser at:
- `http://localhost:8080/swagger-ui.html`
- or `http://localhost:8080/swagger-ui/index.html`

If you run on a different port, replace `8080` with that port.

To view the OpenAPI spec directly:
- `http://localhost:8080/v3/api-docs`

**3) Build and run the packaged jar**

```powershell
.\demo\mvnw.cmd -f demo clean package
java -jar demo\target\demo-0.0.1-SNAPSHOT.jar
```

**Stopping**
- Stop the Spring Boot app with `Ctrl+C` in the terminal where it runs.
- Stop the database containers:

```bash
docker compose down
```

**Troubleshooting**
- Port 8080 already in use:
```powershell
# show PID
Get-NetTCPConnection -LocalPort 8080 | Select-Object -ExpandProperty OwningProcess
# kill process
Stop-Process -Id <PID> -Force
```
- Database authentication errors: ensure the Postgres container is running and the credentials in `application.properties` match the compose env vars (`myuser`/`mypassword`). You can also override at runtime:
```powershell
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/demo'
$env:SPRING_DATASOURCE_USERNAME='myuser'
$env:SPRING_DATASOURCE_PASSWORD='mypassword'
.\demo\mvnw.cmd -f demo spring-boot:run
```


