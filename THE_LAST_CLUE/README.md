# THE LAST CLUE - Java Swing detective game (AAT project)

5 cases, 26 clues. Cases, suspects, witnesses, answers, evidence and results are stored in MySQL.
Works with Java 8 or newer.

## Connect to MySQL (one time)
1. Install MySQL 8 and start the server.
2. Download MySQL Connector/J (Platform Independent ZIP) from dev.mysql.com/downloads/connector/j/ and copy the
   `mysql-connector-j-8.x.x.jar` into the `lib` folder.
3. Open `db.properties` and put your MySQL password in `db.password` (and change `db.user` if it is not root).
4. Run the game. The database `last_clue`, all tables and the 5 cases are created automatically the first time.
   (You can also run `schema.sql` by hand in MySQL Workbench if you want to see the tables first.)

## Compile and run (PowerShell, from this folder)
    mkdir out
    javac -d out src/Main.java src/model/*.java src/logic/*.java src/gui/*.java src/data/*.java src/exception/*.java
    java -cp "out;lib/*" Main

(Mac/Linux: use `out:lib/*`.) Delete an old `out` folder first if you are updating.
The History screen shows where data is stored: "MySQL database" or "Local files". If MySQL cannot be reached
(wrong password, server off, jar missing) the game still opens using local files and prints the reason in the console.

## Tables
detectives, results (who played what), cases, people (suspects and witnesses), answers (interrogation), evidence.
Foreign keys: people.case_id and evidence.case_id -> cases.id; answers.person_id -> people.id; results.detective_id -> detectives.id.

## Adding your own case
Add a method like `necklace()` in `logic/CaseData.java` and a line in `all()`. Because cases are copied into MySQL only
when the `cases` table is empty, also run `DELETE FROM answers; DELETE FROM people; DELETE FROM evidence; DELETE FROM cases;`
in MySQL (results can stay) and restart the game to reload everything.

## Score (max 100)
50 for the right culprit + 30 for analysing clues (scaled to the number of clues) + 4 per question asked (5 counted).

## Rubric map
| Rubric area | Where |
|---|---|
| OOP and core concepts | `model/` (abstract Person and Evidence, Interviewee, interface Questionable, overriding, overloading), `logic/Config` (static final) |
| Swing GUI | `gui/`: 5 screens, case list, evidence table, validation, dialogs |
| JDBC and database | `data/`: JdbcRepository, JdbcCaseRepository, DatabaseSetup; `schema.sql`; PreparedStatement, JOIN, transaction while seeding, create/read/delete |
| Advanced Java and exceptions | Generics (`Repository<T>`), collections, enums, file I/O (FileRepository), user-defined exceptions, SwingWorker threads |
| Docs | `docs/PROJECT_REPORT_GUIDE.md` |
