# Testing guide

Verification classes end in `Check` and are discovered by Maven Surefire. Their source directory is `src/checks/java`; Spring integration checks load `checks.properties` explicitly from the test classpath. Tests use a separate in-memory H2 database. They never use or clear the MySQL database. Execute `mvn test` in the finished project (or Eclipse Run As > Maven test). The tests use JUnit, Mockito, Spring Boot Test and MockMvc. The automated StudentWorkflowCheck exercises login, searching, activity details, registration, private registrations and logout through Spring MVC with database persistence. The optional BrowserWorkflowCheck runs a real Chrome browser with Selenium.

For Selenium, install Chrome and allow Selenium Manager to download a compatible driver, or install the matching driver and add it to PATH. Run `mvn -Dbrowser.tests=true -Dtest=BrowserWorkflowCheck test`. In Eclipse, set the Maven goal to `test` and add these two properties. A browser/driver connection may be needed the first time.

| Module | Tests | Coverage |
|---|---|---|
| Foundation | DatabaseCheck | Persistence, unique email and duplicate booking constraint |
| Access | AccessCheck | Valid/invalid login, roles, password hashing, CSRF |
| Organizer | OrganizerServiceCheck, OrganizerWebCheck | Unit logic, add/edit/delete, invalid inputs, not found |
| Directory | DirectoryCheck | Filtering, views, REST responses, invalid filter |
| Booking | BookingServiceCheck, StudentWorkflowCheck, BrowserWorkflowCheck | Booking rules, privacy, automated workflow, optional browser workflow |

Keep the actual results from `target/surefire-reports` and Eclipse or terminal screenshots. Do not report a pass before running the tests. The browser test is skipped in the default run by design.

## Manual MySQL verification

1. Open the sign-in page and try an incorrect password.
2. Sign in as staff, add an activity with a future date, edit the location, and check the staff list.
3. Sign in as a student, search for the activity, view its details and register.
4. Open My registrations. Sign in as the other student and verify the first student's booking is not visible.
5. Try opening `/organizer` as a student. Verify the forbidden page.
6. Sign in as staff and delete the test activity. Verify the related registration is gone.
7. Try submitting an empty activity form. Browser validation stops the request; automated validation tests also send invalid values directly to the server.
8. While signed in, open `/data/activities` and `/data/activities/1`. Verify the JSON contains activity data only.
