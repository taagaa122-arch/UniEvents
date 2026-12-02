# 🎓 UniEvents

University Training Courses and Events Management System — CS3809.

A Java web application for browsing university activities, managing courses and events, and registering students. Built with Java 17, Spring Boot, Thymeleaf and MySQL. The project is a reference implementation and learning aid; acknowledge AI assistance as required by the course, and record actual student contributions and reviews.

<img width="1141" height="608" alt="image" src="https://github.com/user-attachments/assets/4f90ce6f-8929-413b-8fb1-9945fbf38a90" />

## Project Demo

[Watch Project Demo](/demo.mp4)

## Setup

1. Install JDK 17, Eclipse with Maven support (or Maven), MySQL Server 8 and MySQL Workbench.
2. Run `database/01_schema.sql`, then `database/02_demo_data.sql` in MySQL Workbench.
3. In Eclipse choose File > Import > Maven > Existing Maven Projects, select the project directory containing `pom.xml`, and finish. Wait for dependency downloads.
4. Select `edu.unievents.UniEventsLauncher` and use Run As > Java Application. Set environment variables in Run Configurations > Environment before running if needed: `DB_HOST` (default localhost), `DB_PORT` (3306), `DB_USER` (root), `DB_PASSWORD` (empty by default). Use the password of your own MySQL account. `PORT` defaults to 8080.
5. Once all modules are integrated, open http://localhost:8080/signin. Sample accounts (local demo only): `sara@gmail.com`, `noura@gmail.com`, `huda@gmail.com`. Password for all: `12345678`.

The project keeps its web files and runtime settings under `src/main/campus`. `unievents.properties` is loaded explicitly by `UniEventsLauncher`; HTML is in `views` and CSS is in `public/css`. Maven copies these folders to the runtime classpath. Verification classes live in `src/checks/java` with the isolated H2 settings in `src/checks/config/checks.properties`. Maven is configured to discover classes ending in `Check`.

The Gmail-formatted addresses are local demo identifiers only; they are not verified accounts, and UniEvents does not send email. If you already imported the previous demo data, use the new addresses for new demo accounts or keep your existing records; rerunning the script does not remove old accounts.

Do not commit real database credentials or student personal data. Demo dates are relative to the first SQL execution. Use the staff page to add new future activities if needed.

## Modules

- `core`, `persistence`: shared model and database access
- `access`: login and role permissions
- `organizer`: staff activity management
- `directory`: browsing, search and JSON service
- `booking`: student registration and workflow tests

The first module can initialize the database and start the application but does not yet have the final pages. Intermediate modules depend on earlier modules; some navigation targets are only implemented later. Use the fully merged project for a complete demo.

## Tests

Run `mvn test` or Eclipse Run As > Maven test. In the complete project, an optional Selenium test can be run with `mvn -Dbrowser.tests=true -Dtest=BrowserWorkflowCheck test`. See `documentation/testing.md` after integrating the booking module. Tests use H2 rather than MySQL. Verify the MySQL application manually as well.

## Packaging

Run `mvn clean package` and start the resulting jar with `java -jar target/unievents-1.0.0.jar` after setting the database environment variables. MySQL must be running. This is a local deployment, not a public production deployment.
