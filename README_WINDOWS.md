# PharmaCare - Windows

These scripts must be copied into the root of the `pharmacie-app` repository, next to `run.sh`.

## Prerequisites on Windows

- JDK 17+ with `java` and `javac` on PATH (check using `java -version` and `javac -version`).
- MySQL server installed and running.
- MySQL Connector/J JAR in `lib/`, e.g. `lib/mysql-connector-j-26.10.0.jar`.
- Clone the `main` branch of the same private GitHub repository; do not share database passwords.

## First run on Yassin's Windows computer

1. Open Command Prompt in the repository directory.
2. In the project root, run `mysql -u root -p < sql\pharmacie.sql` (if `mysql` is on PATH). The script creates the database `pharmacie` and its tables; use the SQL committed in the latest `main` branch.
3. Copy `db.properties.example` to `db.properties` and edit `db.user` / `db.password` with **Yassin's local** MySQL credentials. Do not commit `db.properties`.
4. Run `setup-admin.bat` to create a local application administrator account.
5. Run `run.bat` to start PharmaCare.

MySQL data does NOT automatically synchronize via GitHub. Each computer has its own MySQL server/database by default. Export/import a database dump separately if shared data is truly needed, and never commit credentials or live customer data.

## Security and Git

Verify `.gitignore` contains `/db.properties` and that this local file does not appear in the GitHub Desktop changes or commits. If `lib/` JAR is missing on GitHub, copy the official MySQL Connector/J JAR into `lib/`; the batch files deliberately check this before attempting to compile.

## Difference from macOS

macOS: `./setup-admin.sh`, then `./run.sh`.
Windows: `setup-admin.bat`, then `run.bat`.

Both versions compile the same Java code. Windows uses `;` as the Java classpath separator, while Unix uses `:`.
