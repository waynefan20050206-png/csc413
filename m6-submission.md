# M6 Submission

## 1. Who detects and announces checkmate?

`MoveGenerator.status` detects checkmate because it owns the chess-rule logic for check and legal moves. `GameController.announceResult` announces the result through `BoardView`, because coordinating game state with player-facing messages is a controller responsibility rather than an engine rule.

## 2. Which classes import the view package?

`Main` imports the view classes so it can select a `BoardView` and connect it to `GameController`. The model, engine, and factory classes must not import the view package, because the chess rules should remain independent of whether the game is shown in a terminal or a graphical window.

## 3. What should change for the Swing view in M7?

I expect M7 to add a Swing implementation of `BoardView` and update `Main` so that implementation can be selected. `GameController` and the engine should not need changes, because `BoardView` and `PlayerAction` already separate the input/display technology from game coordination and chess rules.
