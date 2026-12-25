# Report and presentation guide

## Suggested team roles
- Member 1: model/ and exception/ packages (OOP), unit tests of classes.
- Member 2: gui/ package, screenshots, usability testing.
- Member 3: logic/ and data/ packages (scoring, file and JDBC storage), schema.sql, integration.
Everyone: documentation sections for their own part, and the final demo.

## Report outline (matches the rubric)
1. Problem statement, objectives, users, functional and non-functional requirements, constraints.
2. Architecture: packages model / logic / gui / data / exception. Draw: use-case diagram, class diagram, ER diagram (detectives 1-to-many results).
3. Java concepts used (copy the rubric map in README.md, add code snippets).
4. GUI screens with screenshots.
5. Database design, SQL and JDBC operations.
6. Testing, with the table below filled in with real results.
7. Conclusion and future scope (more cases, cases stored in the database, login with passwords).

## Test table (fill in Actual and Pass/Fail)
| No | Test | Expected |
|---|---|---|
| 1 | Name "A" on welcome screen | Error message, no navigation |
| 2 | Name "Asha 01" | Opens case screen |
| 3 | Open Case with nothing selected | Warning dialog |
| 4 | Accuse before analysing any clue | Warning dialog |
| 5 | Analyse evidence without selecting a row | Warning dialog |
| 6 | Solve The Missing Necklace correctly after analysing all 5 clues and asking 5 questions | Score 50 + 30 + 20 = 100 |
| 7 | Accuse wrong suspect | "Wrong suspect" message, no 70 points |
| 8 | Restart app, open History | Previous results still listed |
| 9 | Delete a history row | Row removed after confirmation |
| 10 | Set db.mode=jdbc with MySQL stopped | App still opens using local files; History screen says so |
| 11 | Play a case with MySQL running, then check the tables in MySQL Workbench | Rows in detectives and results; cases, people, answers, evidence filled |
