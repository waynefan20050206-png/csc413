# M7 Submission

## 1. Group

Alone.

## 2. Tools

I used OpenAI Codex with the GPT-5 model. All three runs were made from the same committed `main` base on separate branches; they were produced in one Codex task rather than three fresh chat sessions.

## 3. Other view

The command-line word is `border`:

```bash
java -cp target/classes edu.sfsu.csc413.chess.Main border
```

It draws a framed Unicode board and rotates the perspective to the side whose turn it is (`BorderedView.java:25-38`).

## 4. Runs

### `m7-run-1`

Request: “Add a graphical 2D view of the board using Swing. Let the player click a piece and then its destination, display status and messages, and add Undo. Also add a bordered terminal view that flips to the side to move. Follow AGENTS.md.”

This baseline used an 8×8 grid of buttons, highlighted legal destinations, always promoted to a queen, and added the `border` view.

### `m7-run-2`

Request: “Create a second Swing candidate from the same M7 base. Use a custom-painted board, add file/rank coordinates, legal-move dots, and a promotion choice dialog. Follow AGENTS.md.”

The one change in direction was replacing the button grid with a custom-painted `BoardPanel` (`m7-run-2`, `SwingView.java:147`) and adding richer visual feedback.

### `m7-run-3`

Request: “Create a third candidate from the same M7 base. Prefer the maintainable button-grid design, but apply the coordinate labels and promotion choice learned from run 2. Include the bordered terminal view. Follow AGENTS.md.”

This run returned to Swing components for each square while keeping coordinates and the promotion dialog. I selected this version for `main` because its controls and event wiring are easier to inspect than custom painting.

## 5. `AGENTS.md`

I changed the waiting rule to say that a window must not wait for the *next move*, but a one-question modal promotion dialog is allowed (`AGENTS.md`, “Don't”). This avoids the overly broad interpretation that would forbid the normal Swing promotion chooser while still preventing `controller.runLoop()` from blocking the event thread.

## 6. Review

1. `SwingView.java:60-63` stores the controller and schedules window creation with `SwingUtilities.invokeLater`; it never starts the console loop. I checked by searching the Swing file for `runLoop` (no match), compiling, and launching the `swing` command. **Decision: kept**, because `start` returns immediately and all UI creation stays on Swing's event thread.
2. `SwingView.java:158-172` keeps click state in the view and sends a `PlayerAction.Move` to the controller. I checked that the file contains no `game.play` or `undoLastMove`, and all 83 controller/model tests still pass. **Decision: kept**, because the view translates clicks without changing the model.
3. `SwingView.java:174-188` derives selectable origins and highlighted destinations from `game.legalMoves()`. I reviewed the loops and verified no piece-specific movement rule occurs in the view. **Decision: kept**, because pins and king safety remain engine responsibilities.
4. `BorderedView.java:25-38` passes `game.sideToMove()` as the rendering perspective. I played an illegal move, used Undo, and completed Fool's Mate; the board rotated after each legal move and ended with `CHECKMATE`. **Decision: kept**, because this is view behavior rather than a chess rule.

## 7. Comparison

- **Half-finished move:** all runs keep it in a `Position selected` field: run 1 line 41, run 2 line 43, and run 3 line 44 of `SwingView.java`. It does not enter `Game` until the second click creates an action.
- **Legal moves:** every run calls `game.legalMoves()` for origins and destinations (run 1 lines 147/157, run 2 lines 124/130, run 3 lines 175/185). None calculates how a chess piece moves.
- **Promotion:** run 1 always returns `PieceType.QUEEN` at line 64. Runs 2 and 3 use a `JOptionPane` choice at lines 72 and 70 respectively, with queen as the safe choice if the dialog is cancelled.
- **Ease of change:** run 2's custom `BoardPanel` starts at line 147 and combines coordinate conversion, painting, fonts, and highlights. Run 3 uses ordinary buttons in a `GridLayout` at line 125, so changing click behavior or square appearance is more localized. I kept run 3.

## 8. Applied

From `m7-run-2`, I applied coordinate labels (`SwingView.java:124-155`) and the promotion chooser (`SwingView.java:65-73`) to the simpler button-based design in `m7-run-3`. I also kept run 1's idea of a side-to-move bordered terminal view as `BorderedView`.

## 9. Debugger evidence

I predicted that the first click would enter `squareClicked` with `target=e2`,
`selected=null`, and White to move; after continuing, the second click should
have `target=e4`, `selected=e2`, and still show White because the controller has
not handled the completed move yet. A `jdb` breakpoint at
`SwingView.squareClicked` (`SwingView.java:158`) stopped both times on
`AWT-EventQueue-0`. The observed values were exactly `e2` / `null` / `WHITE`
on the first hit and `e4` / `e2` / `WHITE` on the second, matching the
prediction and showing that the half-finished move remains in the view until
the destination click creates the action.

## 10. By hand

Commit `6d12bf4` (`M7 by hand: use blue selection highlight`) changes the
selected-square highlight from yellow to sky blue. I read the four colour
constants at `SwingView.java:31-34` and the selection/background choice at
lines 201-203 before changing `SELECTED` to `new Color(100, 180, 255)`.
