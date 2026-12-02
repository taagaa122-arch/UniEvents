# Architecture

UniEvents is a single Spring Boot web application. The browser sends HTTP requests to Spring MVC controllers; Spring Security checks authentication and role permissions. Controllers delegate application rules to services. Spring Data JPA repositories access MySQL. Thymeleaf renders HTML; the directory also provides a read-only JSON REST service. The application uses feature-oriented packages with shared entity and persistence packages.

This structure keeps database access separate from the web pages and business logic while keeping deployment simple for a small course project. The module interfaces are the shared entity types, repository methods, and agreed URL routes. The full implementation uses seven primary page templates (including the access-denied page), plus navigation and a general error page.

Core scope: student browsing, searching, viewing activity details and registration; staff activity management. Additional supporting features: sign-in, sign-out, own registration history, validation, and duplicate prevention. No payment, certificates or attendance module is included.

For local classroom use only, the demo accounts have a shared demo password stored as BCrypt hashes; create independent strong credentials and use HTTPS before any real deployment. The MySQL password is set externally. CSRF protection is enabled for state-changing forms. All user text is rendered with escaped Thymeleaf expressions.

Runtime settings are loaded from `unievents.properties`; Maven maps `src/main/campus` to the classpath, and Thymeleaf uses `views` for templates. The separate `src/checks` tree contains the verification code and H2 configuration.
