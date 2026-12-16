# Field Notes

BIT235 · Assessment 2, Part B · Donghan Shi · S1580675

Field Notes is a small field guide to birds, plants and waterways. The home page shows the three newest entries. Open an entry and follow the category link to find related observations.

## Run locally

Use JDK 17. From the directory containing `pom.xml`, run the commands for your platform. The first build needs internet access for Maven and its dependencies.

| Platform | Run tests | Start the site |
| --- | --- | --- |
| macOS or Linux | `sh mvnw test` | `sh mvnw spring-boot:run` |
| Windows PowerShell | `.\mvnw.cmd test` | `.\mvnw.cmd spring-boot:run` |
| Installed Maven | `mvn test` | `mvn spring-boot:run` |

Open [the home page](http://127.0.0.1:8080/). Select **Admin** and use the classroom marking account, username `1` and password `1`. Stop the server with Ctrl+C.

For a different port, run `mvn package` and then `java -jar target/field-notes-1.0.0.jar --server.port=8081`. Open port 8081 in the browser.

## Storage and tests

H2 creates `data/field-notes.mv.db` in the working directory. Spring runs `schema.sql` and `data.sql` at startup. A setup marker prevents sample content from returning after deletion. Restart in the same directory to keep changes. No separate database server is needed.

`WikiFlowTest` uses a separate in-memory H2 database. Tests cover sign-in, protected routes, session expiry on logout, validation, category relationships and public pages.

## Follow a request

Opening `/categories/1` calls `ReadingController.byCategory`. It asks `WikiService` for the category and its entries. Spring Data implements `ArticleRepository.findByCategoryIdOrderByIdDesc`. Thymeleaf uses the model attributes `topic` and `items` in `journal.html`.

On `POST /admin/articles/save`, `AdminController` sends the submitted title, body and category ID to `WikiService`. New entries use `save`. Editing calls `revise` on the managed article and JPA writes the changes at commit. The category is a required many-to-one relationship.

`SessionGuard` checks access before the admin controller runs. `LoginController` starts a fresh session after `AuthenticationService` verifies a BCrypt hash.

## Try the editor

1. Create a category and then an article inside it. Cancel the save once to check that the draft stays in the form. Confirm the next save.
2. Edit the title and open the article from the public list. Follow its category link.
3. Try to delete the populated category. The site asks you to move its articles first.
4. Use **Delete articles** to remove the new article, then delete the empty category.
5. Log out and open `/admin` directly. The login form should appear.
