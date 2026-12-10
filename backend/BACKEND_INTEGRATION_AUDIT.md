# Knowledge Bank Backend — Integration Audit

Audit target: uploaded `backend.zip`, extracted and inspected before these changes.

## Project inventory

- Java source files: 87 application classes before audit changes, plus 1 test class.
- Flyway migrations: V1 through V13, all present.
- Package root: `com.example.knowledge_bank_backend`.
- Java source package declarations match their directory paths.
- Build configuration: Java 21, Spring Boot parent 4.2.0, MariaDB driver, Spring Data JPA, Flyway, validation, Actuator, and `spring-security-crypto`.
- Hibernate schema mode: `ddl-auto: validate`.
- Database: MariaDB at `jdbc:mariadb://localhost:3306/knowledge_bank`.

## Changes made during integration review

1. **Search archive filter:** changed search to filter `knowledge_items.is_archived = 0`. The `item_status` column only allows `ACTIVE` and `DRAFT`; archiving is represented by `is_archived`.
2. **Daily activity aggregation:** added updates for knowledge-item creation, AI-approved knowledge items, completed study sessions, newly completed lessons, and flashcard reviews.
3. **UTC consistency:** entity lifecycle timestamps now use `LocalDateTime.now(ZoneOffset.UTC)`. MariaDB pooled connections initialize their session timezone to UTC.
4. **Multipart upload configuration:** configured Spring multipart request/file limits to 26 MB / 25 MB, matching the file-storage service's 25 MB limit.
5. **AI conversations:** added create/list conversation, list messages, and send-message endpoints using Ollama.
6. **AI approval state:** rejecting a generation now requires it to be pending; repeated approval/rejection attempts return a conflict response.
7. **Quiz answer validation:** answers must reference questions belonging to the quiz for the submitted attempt.
8. **Learning workspace integrity:** learning-path lessons and lesson knowledge-item links are checked for same-workspace membership.
9. **Error responses:** added consistent 404 handling for empty JDBC results and 409 handling for conflict/database-integrity cases.
10. **Sync status honesty:** received sync operations are no longer marked `APPLIED` when the service has not applied their payload to knowledge records.

## Important limitations still present

These are not represented as completed functionality:

- **Authentication and authorization are not implemented.** Several endpoints accept `userId` in request bodies or URL parameters. Do not expose this backend publicly or use it with untrusted users.
- **Offline sync is not end-to-end yet.** The backend registers devices, stores operations, returns operations to other devices, and stores conflict records. It does not yet apply arbitrary operation payloads to all domain entities or perform full conflict resolution against live knowledge records. Newly pushed operations remain `RECEIVED`.
- **AI conversations are synchronous.** Ollama must be running for chat messages and generation. The AI job queue and generation-source tables are not yet wired into background processing/RAG.
- **AI-generated content is pending until approved.** Approval creates an active knowledge item.
- **Search covers title and summary only.** It is not full-text search across attachment contents, tags, topics, and sources.
- **Two attachment mechanisms coexist.** `knowledge_attachments` from V6 stores metadata-only attachments; `stored_files` from V13 stores actual local-disk files. These APIs are not yet unified.
- **File storage is local disk.** Back up `knowledge-bank-files` together with MariaDB.
- **Notifications are manually created.** Automatic notification creation from domain events and scheduled reminders are not yet wired.
- **Study goals are stored and listed, but goal progress/evaluation is not yet calculated.
- **Daily activity is updated for the events listed above; historical activity before these changes is not backfilled.
- The current test suite contains only a basic Spring application context test. The HTTP file in `tests/Backend_Integration.http` is a manual integration test plan, not an automated test suite.

## Verification status

### Static checks completed

- Project archive extracted successfully.
- Migration files V1–V13 are present.
- Java source package paths checked; no mismatches found.
- Internal imports checked; nested `FileStorageService.StoredFile` is a valid nested-type import.
- Endpoint mappings scanned; same-path entries are expected GET/POST or PUT/DELETE overloads, not duplicate same-method mappings.

### Checks not completed in this environment

A fresh Maven build and Spring application/database startup could not be run here:
- Maven is not installed in the execution environment.
- The Maven wrapper could not download its Maven distribution because network access to Maven Central was unavailable.
- No MariaDB server was available to execute Flyway migrations or run endpoint tests.
- Ollama was not running here.

The uploaded archive included pre-existing `target/classes` output, but that does not verify the source changes made during this audit.

## Windows verification steps

From the extracted backend project folder, run in PowerShell:

```powershell
.\mvnw.cmd clean test
```

Then run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Or use the VS Code Spring Boot dashboard.

Before the first run with an existing database:
1. Back up the `knowledge_bank` database.
2. Back up the `knowledge-bank-files` directory if it already contains uploaded files.
3. Do not delete or manually edit `flyway_schema_history`.
4. Let Flyway apply any pending migrations.

Then run the requests in `tests/Backend_Integration.http` in sequence, replacing example IDs with IDs returned by earlier requests. AI tests require Ollama and `qwen3:4b` to be installed.

## Production-readiness decision

This backend is a functional prototype foundation, not production-ready. The major remaining blockers are authentication/authorization, complete offline-sync application and conflict resolution, unified attachment handling, automated integration tests, and operational backup/restore validation.
