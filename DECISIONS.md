# M8 Design Decisions

## 1. Keep castling rights in `Game`

**Context.** A board only shows the pieces' current squares. A king or rook can
move away and return to its starting square, so the current placement cannot
prove that castling is still allowed.

**Options.** Infer the right from the pieces currently on the board, or store
the four rights as history-dependent game state.

**Decision.** 王車易位權利和吃過路兵目標應放在 `Game` 而非 `Board`，因為它們是依賴歷史的局面狀態（同一棋盤佈局可能因過去走子不同而不同），不是單純的棋子擺放。
The implementation stores the four values in
`CastlingRights` and updates them in `Game.play` when a king or rook moves, or
when a rook is captured on its original square.

**How we'd know it's wrong.** `SpecialMoveTest` moves a rook away and back and
checks that only the corresponding right stays lost. The Kiwipete Perft counts
also expose incorrect castling-right updates.

## 2. Keep one en passant target in `Game`

**Context.** En passant is legal only immediately after an opposing pawn's
two-square move. The two pawn positions alone do not say when that move
happened.

**Options.** Search the move history whenever moves are generated, or keep the
single skipped square that is available on the current turn.

**Decision.** 王車易位權利和吃過路兵目標應放在 `Game` 而非 `Board`，因為它們是依賴歷史的局面狀態（同一棋盤佈局可能因過去走子不同而不同），不是單純的棋子擺放。
`Game.play` sets the target after a pawn double-step and clears it after every
other move; undo restores the previous target.

**How we'd know it's wrong.** `SpecialMoveTest` checks the capture, one-turn
expiration, undo, and the case where en passant would expose the king.
Position 3 Perft depths 3 and 4 catch the same class of errors.

## 3. Give special moves an explicit kind

**Context.** A normal move changes its source and destination. Castling also
moves a rook, while en passant removes a pawn from a third square. Undo needs
to know which operation to reverse.

**Options.** Infer the special case repeatedly from coordinates, or record the
operation in the move itself.

**Decision.** `Move.Kind` records `NORMAL`, either castle, or `EN_PASSANT`.
`Board.apply` and `Board.undo` switch on that information, while `Game` restores
the previous rights, en passant target, and side to move from a state snapshot.

**How we'd know it's wrong.** `PerftTest.restoresEveryPartOfGameState` compares
the board and every history-dependent field before and after traversal.
`SpecialMoveTest` also applies and undoes both special moves directly.
