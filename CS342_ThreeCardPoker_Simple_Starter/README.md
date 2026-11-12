# CS 342 Project 2 — Three Card Poker (JavaFX)

A two-player Three Card Poker game built with JavaFX 25, FXML, CSS, and Maven.
Each player plays independently against the dealer.

**Team:** _Name 1_ · _Name 2_

---

## Requirements
- JDK 25
- Maven 3.9+

## Build and Run
```bash
mvn clean javafx:run
```

## Run the Automated Tests
```bash
mvn test
```

## Project Structure
| Path | Contents |
|---|---|
| `src/main/java/edu/uic/cs342/poker/` | Application entry point (`Main`) |
| `src/main/java/edu/uic/cs342/poker/model/` | `Card`, `Deck`, `Dealer`, `Player` _(TODO: confirm package names)_ |
| `src/main/java/edu/uic/cs342/poker/logic/` | `ThreeCardLogic` _(TODO)_ |
| `src/main/java/edu/uic/cs342/poker/service/` | Game coordination (`GameService`) _(TODO)_ |
| `src/main/java/edu/uic/cs342/poker/controller/` | JavaFX FXML controllers |
| `src/main/resources/edu/uic/cs342/poker/fxml/` | FXML layouts for each screen |
| `src/main/resources/edu/uic/cs342/poker/css/` | Stylesheets for both themes |
| `src/main/resources/edu/uic/cs342/poker/images/` | Card images and other assets |
| `src/test/java/` | JUnit Jupiter tests |
| `docs/` | Wireframes, UML class diagram |

---

## Major Software Components
_TODO: one or two sentences each on what the class is responsible for._

- **Card** —
- **Deck** —
- **Dealer** —
- **Player** —
- **ThreeCardLogic** —
- **GameService** (or equivalent) —
- **Controllers** —
- **Screen navigation** —

## Screens
| Screen | FXML / Controller | Purpose |
|---|---|---|
| Welcome / Main Menu | `welcome.fxml` / `WelcomeController` | _TODO_ |
| Game Play | _TODO_ | _TODO_ |
| Results / Round Summary | _TODO_ | _TODO_ |

## Animations
| Animation | Where | UI/UX purpose |
|---|---|---|
| _TODO_ | | |
| _TODO_ | | |
| _TODO_ | | |

## Themes
_TODO: describe the two themes and how the user switches between them._

## Changes from Part 1 Usability Testing
_TODO: list each revision, the usability finding that prompted it, and how it was implemented._

---

## Design Reflection

**1. Why did you separate game logic from the FXML controllers?**
_TODO_

**2. What usability problems did other students identify?**
_TODO_

**3. Which wireframe revisions most improved the user experience?**
_TODO_

**4. How do the animations help users understand game events?**
_TODO_

**5. How could the interface be redesigned without changing the game rules?**
_TODO_

**6. How does your architecture make the application easier to test and maintain?**
_TODO_

---

## Team Contributions
- **_Name 1_:** _TODO_
- **_Name 2_:** _TODO_
