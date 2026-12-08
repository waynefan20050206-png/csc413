# M8 Submission

## 1. Group

- Andrew Lin — `zawaqt`
- Chen-Wei Fan — `Xiaomai0206`
- Hsuan-Lu Yang — `codeingn00b`

## 2. Tools

I used OpenAI Codex (GPT-5), Maven, Git, JShell, and the JDK 25 toolchain.

## 3. The gap

Before M8, `Game` remembered the board, side to move, and move history, but
legal-move generation only received a `Board` and a `Color`. It therefore had
no castling-right or en-passant state. The expected changes were in `Game`,
`MoveGenerator`, `Move`, and `Board`, with new FEN and Perft entry points.

王車易位權利和吃過路兵目標應放在 `Game` 而非 `Board`，因為它們是依賴歷史的局面狀態（同一棋盤佈局可能因過去走子不同而不同），不是單純的棋子擺放。

The implementation changed those four expected classes and added
`CastlingRights`, `Fen`, and `Perft`. It also added tests for FEN, published
Perft counts, state restoration, castling, and en passant.

## 4. Requests

The requests that mattered were:

> https://goleador.github.io/CSC413/guide.html?d=assignments/m8-special-moves/handout
>
> 幫我完成這份作業
>
> https://github.com/codeingn00b/CSC413
>
> 這是我們小組的

Result: the official M8 handout and the supplied group repository were
inspected. The group repository already contained a different M8
implementation, so no changes were made there.

> 那先幫我完成m8

Result: the existing group version and its missing student-written sections
were identified.

> https://github.com/codeingn00b/CSC413
>
> 這是我組員給我的

Result: the target was clarified as my own `wayne-csc413` repository rather
than copying the groupmate's code.

> 好 幫我更新

Result: the obsolete M7-only agent instructions were updated for M8. A red
Perft commit was made first, followed by an independent special-move
implementation and complete tests.

> 那幫我直接推送

Result: the two tested M8 commits were pushed to `origin/main`; the submission
tag was held until the required reflection files were complete.

## 5. The first red

The first `PerftTest` run had 11 cases: six passed and five failed. The start
position passed all four depths.

| Position | Depth | Expected | Actual |
|---|---:|---:|---:|
| Kiwipete | 1 | 48 | 46 |
| Kiwipete | 2 | 2,039 | 1,865 |
| Kiwipete | 3 | 97,862 | 86,585 |
| Position 3 | 3 | 2,812 | 2,810 |
| Position 3 | 4 | 43,238 | 43,087 |

This red state is preserved in commit `38f8bd3` before the rule implementation
in commit `3950212`.

## 6. A bug Perft found

At Kiwipete depth 1, the expected count was 48 and the engine returned 46.
The missing root moves were `e1g1` and `e1c1`. After the fix, a divide at depth
2 showed 43 replies under each castle:

- `e1g1: 43`, reaching piece placement
  `r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R4RK1`.
- `e1c1: 43`, reaching piece placement
  `r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R1KR3R`.

The cause was that the old generator saw only the board, had no castling-right
state, and never added castle candidates. The fix stored the rights in `Game`,
added castle candidates in `MoveGenerator`, and made `Board` apply and undo the
king and rook together. Position 3's two failures similarly exposed the
missing one-turn en passant state.

## 7. Review

| Location | What it does and how it was checked | Decision |
|---|---|---|
| `Game.java:159–185` | Saves the previous state, revokes castling rights, and sets or clears the en passant target. Checked by special-move and restoration tests. | Kept. |
| `MoveGenerator.java:68–192` | Adds en passant and castling candidates, including transit-square and final king-safety checks. Checked by Kiwipete, Position 3, castling-through-check, and exposed-rank tests. | Kept. |
| `Board.java:26–85` | Applies and undoes all affected squares for castles and en passant. Checked by direct apply/undo tests and by repeated Perft traversal. | Kept. |
| `Perft.java:14–34` | Copies the move list, recursively counts leaves, and always undoes in `finally`. Checked against all 11 published values and a complete state comparison. | Kept. |

## 8. Comparison

Both implementations keep castling rights and the en passant target in
`Game`, and both give special moves an explicit enum value. My version calls
the enum `Move.Kind`; the groupmate version calls it `Move.SpecialMove`.

我比較想維護組員的版本，因為這是我們台灣學生一起完成的。

The final local test run reported 104 tests, 0 failures, 0 errors, and 0
skipped tests.
