# Instructions for coding agents

This repository is currently implementing M8: special moves proved by Perft.
The M7 views are complete and must continue to work through the existing
`Game` and `GameController` APIs.

## Do

- Keep every existing test green and add the eleven published Perft counts.
- Implement castling and en passant as legal moves of `Game`.
- Track castling rights and the en passant target as game state that undo can
  restore exactly.
- Add `Fen.load(String)` and `Perft.count(Game, int)` with the signatures from
  the M8 handout.
- Make `Perft.count` restore the board, side to move, move history, castling
  rights, and en passant state after every branch.
- Keep the console and Swing views working without putting chess rules in a
  view.
- Use only the JDK and the dependencies already present in `pom.xml`.

## Don't

- Don't modify or delete an existing test to make the build pass.
- Don't copy a groupmate's implementation. Work from the official M8 rules and
  published Perft counts.
- Don't implement castling or en passant in a view.
- Don't push or create the `submit-m8` tag until the user explicitly asks.
- Don't write the student's reflective answers in `DECISIONS.md` or
  `m8-submission.md`; the handout requires those answers in the student's own
  words. An agent may fact-check them after the student writes them.

## Check your work

- Run `./mvnw test` and keep all existing tests green.
- Verify all eleven published Perft counts for the start position, Kiwipete,
  and Position 3.
- Verify Perft leaves the entire game unchanged.
- Exercise castling and en passant through `Game.findLegalMove` and undo each.
- Confirm `git status` is clean before any eventual submission tag.
