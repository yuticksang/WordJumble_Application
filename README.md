# Word Jumble

Word Jumble is a standalone Spring Boot application for exploring words and playing a scrambled-letter guessing game. It provides a Thymeleaf web interface, JSON REST endpoints, an interactive console client, and automated tests.

## Requirements

- JDK 20
- No separate Maven installation is required; the Maven Wrapper is included.

## Run the web application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

Then open:

- Web interface: <http://localhost:8081/>
- Swagger UI: <http://localhost:8081/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8081/api-docs>

## Run with Docker

Build the application image:

```bash
docker build -t word-jumble .
```

Run the container:

```bash
docker run --rm -p 8081:8081 word-jumble
```

Then open <http://localhost:8081/>. The image builds the application with the
included Maven Wrapper and runs it as a non-root user on Java 21.

## Run the console application

```powershell
.\mvnw.cmd compile exec:java
```

## Run tests

```powershell
.\mvnw.cmd test
```

## Main features

- Scramble a word.
- Check whether a word is in the bundled dictionary.
- Find words by prefix, first/last character, and length.
- Find palindromes and smaller words made from a word's letters.
- Play the guessing game through the browser or REST API.

## Project structure

```text
word-jumble/
|-- pom.xml                         Maven build and dependencies
|-- api-docs.yaml                   Exported OpenAPI specification
|-- word-jumble.postman_collection.json
|-- src/
|   |-- main/
|   |   |-- java/com/example/wordjumble/
|   |   |   |-- config classes     Spring, MVC, and OpenAPI configuration
|   |   |   |-- console/           Interactive command-line application
|   |   |   |-- controller/        Web MVC and REST controllers
|   |   |   |-- core/              Dictionary and game logic
|   |   |   `-- model/             Form and API data objects
|   |   `-- resources/
|   |       |-- application.properties
|   |       |-- words.txt           Bundled dictionary
|   |       |-- templates/          Thymeleaf pages
|   |       `-- static/             CSS, JavaScript, images, and UI libraries
|   `-- test/java/com/example/wordjumble/
|       `-- unit and MVC tests
`-- .mvn/, mvnw, mvnw.cmd           Maven Wrapper
```

## REST API examples

Create a game:

```http
GET /api/game/new
Accept: application/json
```

Submit a guess:

```http
POST /api/game/guess
Content-Type: application/json
Accept: application/json

{
  "id": "<game-id>",
  "word": "lion"
}
```

The included Postman collection uses `http://localhost:8081/api/game`.

## Licensing

The application includes an Apache License 2.0 file. The bundled Dashmin interface assets retain their original license and attribution documentation in `DASHMIN-LICENSE.txt` and `DASHMIN-READ-ME.txt`.
