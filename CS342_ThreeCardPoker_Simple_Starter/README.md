# Three Card Poker

CS 342 Project 2: a two-player Three Card Poker game built with JavaFX, FXML, CSS and Maven.

**Authors:** Aarna Patel and Shrinidhi Tanthullu

Two players play independently against one dealer. Each player places an Ante (and optionally a Pair Plus), looks at their cards, then chooses to Play or Fold.

## Requirements

- JDK 25
- Maven 3.9 or newer
- JavaFX 25.0.2 and JUnit Jupiter 5.12.2 (both are downloaded by Maven)

## How to build and run

```bash
mvn clean javafx:run
```

## How to run the automated tests

```bash
mvn test
```

The tests cover `ThreeCardLogic` (hand classification, comparison and tie-breaking, Pair Plus payouts, the Play hint), `Deck`, `Dealer`, `Card`, and `GameService` (wager validation and round state transitions). They run without launching JavaFX.

## How to play

1. **Betting:** enter an Ante of $5 to $25 for each player. A Pair Plus of $5 to $25 is optional (leave it blank for none). Press **Deal**.
2. **Decision:** each player looks at their three cards and chooses **Play** (a Play wager equal to their Ante) or **Fold** (forfeits the Ante and Pair Plus).
3. **Reveal:** once both players have decided, the dealer's cards are flipped. The dealer qualifies with Queen-high or better.
4. **Results:** each player's outcome, payout and cumulative winnings are shown. Choose **Play Again** or **Main Menu**.

Rules implemented:

- Dealer qualifies: the higher hand wins and the Ante and Play each pay 1:1. A tie returns both wagers.
- Dealer does not qualify: the Play wager is returned and the Ante is carried forward to the next round (the field is locked at the carried amount).
- Pair Plus is paid on the player's own hand, independent of the dealer, unless the player folded: Straight Flush 40:1, Three of a Kind 30:1, Straight 6:1, Flush 3:1, Pair 1:1.
- Hand ranking, best to worst: Straight Flush, Three of a Kind, Straight, Flush, Pair, High Card. A-2-3 is the lowest straight and Q-K-A is the highest. Suits never break ties.
- Winnings start at $0 and are cumulative across rounds (they can be negative).
## Project structure

```
src/main/java/edu/uic/cs342/poker/
  Main.java                    Application entry point
  model/        Card, Deck, Dealer, Player
  logic/        ThreeCardLogic
  service/      GameService, Phase, Outcome, PlayerResult, RoundResult
  controller/   Welcome, Game, PlayerPanel, Results, ResultPanel, Rules controllers
  ui/           SceneNavigator, HeaderBar, PhaseTracker, CardView, DotPattern, Animations, Format, NavigatorAware
src/main/resources/edu/uic/cs342/poker/
  fxml/         welcome, game, player_panel, results, result_panel, rules
  css/          base.css, theme-classic.css, theme-dark.css
src/test/java/edu/uic/cs342/poker/
  logic/ model/ service/        JUnit Jupiter tests
```

## Responsibilities of the major components

**Game model (`model`)**
- `Card`: immutable suit and value (2 to 14, Ace = 14).
- `Deck`: a 52-card deck (extends `ArrayList<Card>`) that can be built, shuffled, drawn from and reset.
- `Dealer`: owns the deck, deals three-card hands, holds the dealer's own hand, and reshuffles at the threshold.
- `Player`: hand, Ante, Pair Plus and Play wagers, fold status and cumulative winnings.

**Game logic (`logic`)**
- `ThreeCardLogic`: stateless, static rule and payout calculations with no JavaFX dependencies. It provides the required `evalHand`, `evalPPWinnings` and `compareHands`, plus helpers: `dealerQualifies`, `handName` and `isBestPlay` (the Play/Fold hint: Play with Queen-6-4 or better).
- Return values: `evalHand` returns 0 High Card, 1 Straight Flush, 2 Three of a Kind, 3 Straight, 4 Flush, 5 Pair. `compareHands` returns 0 for a tie, 1 if the dealer wins and 2 if the player wins.

**Game coordination (`service`)**
- `GameService`: the single source of truth for a game. It validates wagers, deals, records Play and Fold, reveals the dealer, settles every wager, updates winnings and starts the next round. It moves through the phases `BETTING`, `DECISION`, `REVEAL` and `RESULTS` (`Phase`). It exposes `canDeal()`, `canDecide(i)`, `canRevealDealer()` and similar methods so the interface can enable only valid actions, and calling an action in the wrong phase throws `IllegalStateException`.
- `Outcome`, `PlayerResult` and `RoundResult`: read-only records describing how a round ended (Win, Loss, Push, Fold, Dealer didn't qualify), with net amounts and a plain-English summary for the interface.

**JavaFX controllers (`controller`)**
- Controllers handle events, update the interface and call `GameService`. They contain no hand evaluation, payout or deck code.
- `WelcomeController`: main menu and the start-up intro. `GameController`: Betting, Decision and Reveal. `PlayerPanelController`: one player's cards, wager fields and Play/Fold buttons (included twice). `ResultsController` and `ResultPanelController`: the round summary. `RulesController`: the rules page.

**Navigation and shared UI (`ui`)**
- `SceneNavigator`: owns the stage, the single shared `GameService`, the current theme, screen switching, and the in-window confirmation popup. Screens are swapped inside one permanent scene root, so the active theme stays applied.
- `HeaderBar`: the header used on every screen (theme switch, Reduce motion, Rules, and Main Menu or Back).
- `PhaseTracker`: the four-step progress indicator. `CardView` and `DotPattern`: cards drawn with CSS and code, so no image files are needed. `Animations`: every animation in one place. `Format`: money formatting with an explicit sign.

## Screens

1. **Welcome / Main Menu:** game title, **Start Game**, **Rules** and **Quit**. At launch the title appears large with a loading bar, then shrinks into place as the menu fades in. Any click or key press skips the intro.
2. **Game:** the dealer's hidden hand, both players' cards, wager inputs, Play and Fold, each player's winnings, total wagers, a phase tracker, and a status line that says what to do next. The dealer's cards stay face down until the Reveal phase.
3. **Results:** the dealer's final hand and qualification, each player's hand and outcome, wager and payout breakdown, updated cumulative winnings, and **Play Again** and **Main Menu**.
4. **Rules** (additional screen): the rules and payout table, reachable from every screen. Back returns to where the player came from without resetting the game.

## Animations and their purpose

| Animation | Purpose |
|---|---|
| Title shrinks into place while the loading bar fades | Shows the loading screen and the menu are the same application, and focuses attention on the menu once it is ready. |
| Cards slide from the deck | Shows where the cards come from and that each player and the dealer received three. |
| Dealer cards flip one by one | Makes the dealer's reveal an observable event, so players see the hand that decides the round. |
| Outcome badge fades in and net winnings pulse | Draws attention to each player's result and to how their winnings changed. |
| Screen fade-in | Signals that the screen has changed. |

A **Reduce motion** checkbox in the header makes the animations near-instant. The game stays fully understandable without them: the status line, tracker and results all state the same information in text.

## Themes

Two themes, **Classic** (cream, light blue and brown) and **Dark** (charcoal, navy and gold), are chosen with the **Theme** button in the header of every screen. Each theme file (`theme-classic.css`, `theme-dark.css`) defines only color names; `base.css` holds all shared layout and styling, so no styling is hard-coded in the controllers.

## Usability and accessibility

- **Error prevention:** wager fields accept only digits; out-of-range or missing wagers show an Invalid Wager popup that states exactly what is wrong; Play and Fold are disabled until cards are dealt; a carried Ante is locked and labeled; Fold asks for confirmation; leaving a round, or closing the window mid-round, asks for confirmation; a new round cannot start before the current one is resolved.
- **Feedback:** the status line and each player's own status label explain the current phase and next action.
- **Not relying on color alone:** outcomes use words and symbols (Win, Loss, Push, Folded, Dealer didn't qualify), completed phases get a check mark, and money is shown with an explicit sign.
- **Keyboard:** every control is reachable by keyboard and shows a visible focus ring.
- **Hints:** a **Best Play** tag marks the suggested choice next to Play or Fold, and a **Show hints** checkbox turns it off.

## Changes made as a result of Part 1 usability testing

Two classmates, Mansavi and Mika, each worked through starting a game, placing bets, causing an invalid wager, and finding the results.

| Finding | Change |
|---|---|
| Players were unsure what to do next (Mansavi: "What now?") | Added game-phase information: a phase tracker and a status line that explains the current step and the next action. |
| Nothing told players how to continue after an invalid wager (Mansavi) | The Invalid Wager popup states the problem and has a **Continue** button that returns the player to the wager fields. |
| Players could not see how much they had earned (Mika) | Each player's cumulative winnings are shown during play and on the Results screen. |
| It was unclear what Play Again does (Mika) | The Results screen offers **Play Again** and **Main Menu** side by side, and the status line says what each does. |
| Card fronts and backs were hard to tell apart (Mika) | Card backs use a polka-dot pattern and card fronts show a rank and a suit symbol. |
| Mika liked the Best Play arrow | Kept and implemented as a tag next to Play or Fold, with an option to turn it off. |

Differences from the Part 1 plan: `NavigationManager` became `SceneNavigator` and `LandingController` became `WelcomeController`, which now includes the loading intro. The game screen's "Quit" is labeled **Main Menu**, since it returns to the menu and **Quit** on the menu exits the application. Invalid wagers are caught when **Deal** is pressed, and the popup explains what is wrong rather than leaving a silently disabled button. The dealer's reveal and the move to Results happen automatically after a short pause, with **Reveal Dealer** and **See Results** buttons to skip the wait.

## Design reflection

**1. Why did you separate game logic from the FXML controllers?**
The rules (hand evaluation, payouts, dealer qualification, wager validation, round progression) are the part that must be correct, and they have nothing to do with buttons or layout. Keeping them in `ThreeCardLogic`, `GameService` and the model classes means they can be tested without launching JavaFX, and the interface can change without touching them. Controllers only read state from the service and call its actions, which also made it possible for two people to work in parallel from an agreed set of methods.

**2. What usability problems did other students identify?**
Players did not know what to do at each step, had no way to continue after an invalid wager, could not easily see how much they had won, were unsure what Play Again would do, and could not tell card fronts from backs.

**3. Which wireframe revisions most improved the user experience?**
Adding game-phase information (the tracker and the status line) helped the most, because it answers "what do I do now?" at every step. The Continue button on the invalid-wager popup was a close second, since it turned a dead end into a recoverable error.

**4. How do the animations help users understand game events?**
Dealing shows the cards coming from the deck to each player, flipping shows the dealer's hidden cards becoming known, and the result animation draws the eye to each player's outcome and winnings change. Each one marks a moment that changes the state of the round, and the interface carries the same information in text, so it still works with Reduce motion on.

**5. How could the interface be redesigned without changing the game rules?**
Wagers could be placed with chip buttons instead of typed numbers, which would remove invalid input entirely. The two players could use separate color-coded seats. A short interactive tutorial could replace the static rules page, and the results could show a round history.

**6. How does your architecture make the application easier to test and maintain?**
Because the rules sit in classes with no JavaFX imports, most of the project can be tested with plain JUnit, including every payout and edge case. `GameService` exposes `can...()` methods, so the interface never has to duplicate rule knowledge to decide what to enable. The look is separated too: layout in FXML, colors in per-theme CSS files, and animations in one class, so each can be changed in one place.

## Team contributions

- **Aarna Patel:** the JavaFX interface: FXML layouts, controllers, screen navigation, CSS and both themes, animations, accessibility and error-prevention behavior.
- **Shrinidhi Tanthullu:** the game model, `ThreeCardLogic`, `GameService` and the JUnit test suites.
- **Both:** Part 1 wireframes, usability testing and software design plan, UML diagram, and README.