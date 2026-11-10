# Instructions for coding agents

This is a chess engine built with MVC. The model and controller are finished.
Your job in M7 is to add views only.

## Do

- Add views as new classes in `src/main/java/edu/sfsu/csc413/chess/view/`
  or a package below it.
- Implement `BoardView`. Read it, `ConsoleView`, `PlayerAction`, and `Main`
  before writing code.
- Read the game only through `Game`: `board()`, `sideToMove()`,
  `legalMoves()`, `status()`, and `history()`.
- Send every player request to `GameController` as a `PlayerAction`.
- Extend the command-line selection in `Main` for each new view.
- Keep Swing work on the event-dispatch thread and make pieces readable on
  both light and dark squares.

## Don't

- Don't change anything in `model/`, `engine/`, or `factory/`.
- Don't change `BoardView`, `PlayerAction`, `GameController`, `ConsoleView`,
  or `EmojiView`.
- Don't call `game.play`, `game.undoLastMove`, or another method that changes
  the game. Only the controller changes the game.
- Don't implement chess rules in a view. Legal moves come from
  `game.legalMoves()`; check and checkmate come from `game.status()`.
- Don't wait for the next move inside a window. A window's `start` builds the
  window and returns; it never calls `controller.runLoop()`. A modal dialog
  that asks one question, such as which promotion piece to use, is fine.
- Don't add dependencies or change `pom.xml`; Swing is part of the JDK.

## Check your work

- Run `./mvnw test`; all existing tests must pass, with none changed or
  deleted.
- Check `git diff --stat submit-m6 HEAD`. It may list only new view files,
  `Main.java`, M7 instructions and submission files, and the M7 handout.
- Search new views for `game.play`, `undoLastMove`, and `runLoop`; there must
  be no matches.
- Exercise Fool's Mate, an illegal move, Undo, and promotion through the
  controller.

## Stop and ask

If a file under "Don't" appears necessary, stop and explain why instead of
changing it.
