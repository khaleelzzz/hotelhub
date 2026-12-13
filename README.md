# HotelHub

A rebuild of the Nablus Grand Hotel booking system in clean, object-oriented Java 17
(Final Project, Advanced Software Engineering, An-Najah National University).

## Build and run

Requirements: JDK 17+ and Maven 3.8+.

```bash
mvn clean package                      # compiles, runs the unit tests, builds target/hotelhub-1.0.0.jar
java -jar target/hotelhub-1.0.0.jar    # interactive console (run from the project root)
java -jar target/hotelhub-1.0.0.jar --scenarios   # run every Appendix A scenario and exit
```

Run from the project root so that `rooms.txt` and `hotelhub.properties` are found.

Without Maven:

```bash
mkdir -p out && javac -d out $(find src/main/java -name "*.java")
java -cp out edu.najah.hotelhub.app.Main
```

## Configuration (`hotelhub.properties`)

| key | values | meaning |
|---|---|---|
| `payment.provider` | `payfast`, `globalpay` | payment provider at start-up (the manager can switch it at runtime) |
| `pricing.policy` | `standard`, `ramadan` | pricing policy at start-up (switchable at runtime) |
| `rooms.file` | path | room list, format `TYPE;NUMBER[;STATUS]` |
| `reports.dir` | path | where monthly reports are exported |

## Console

* **Receptionist**: register guests, create bookings (with extras), pay, check in, check out, cancel,
  mark no-show, **undo / redo**, audit log.
* **Housekeeping**: list tasks, mark a room cleaned.
* **Manager**: switch pricing policy, switch payment provider, monthly report (printed and exported),
  room maintenance, **set today's date** (demo clock for date rules), audit log.
* **Run acceptance scenarios**: runs P1-P5, Y1-Y3, R1-R5, L1-L8 and U1-U3 and prints expected vs actual.

Tip for a demo: set the date first (Manager → Set today's date), for example `2027-03-01`.

## Project layout

```
src/main/java/com/thirdparty/            payment SDK from the starter ZIP (unmodified)
src/main/java/edu/najah/hotelhub/
  model, model.state, model.factory      domain: entities, value objects, State, Factory Method, Builder
  pricing, refund                        Strategy + Decorator
  payment, payment.adapter               Adapter over the two SDKs
  notification, audit                    Observer
  repository, repository.memory          repository interfaces + in-memory implementations
  service, report                        application services, monthly report
  command                                Command pattern with undo/redo
  app                                    Main + CompositionRoot (the only place that creates infrastructure)
  ui, scenario                           console menus, acceptance-scenario runner
src/test/java/...                        JUnit 5 tests (incl. all Appendix A scenarios)
docs/uml/*.puml                          class diagrams (PlantUML): overview + one per package
docs/uml/generate.py                     regenerates diagrams and checks them against the code
docs/HotelHub-Design.pdf                 design document
```

## Diagrams

`docs/uml/*.puml` are PlantUML sources. Render them with the PlantUML plugin for IntelliJ/VS Code, or with
`java -jar plantuml.jar docs/uml/*.puml`. `python3 docs/uml/generate.py` (needs Graphviz) regenerates them and
fails if a class, `extends` or `implements` in the code is missing from the diagrams, or the other way round.
Relationships, multiplicities and pattern stereotypes are written by hand in `docs/uml/model.py`. Members are read from the code.
