package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private final Piece[][] squares;

    public Board() {
        squares = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    public void apply(Move move) {
        if (move.isCastle()) {
            applyCastle(move);
            return;
        }
        if (move.isEnPassant()) {
            place(move.from(), null);
            place(new Position(move.to().file(), move.from().rank()), null);
            place(move.to(), move.moved());
            return;
        }

        place(move.from(), null);
        Piece pieceToPlace = move.isPromotion()
                ? createPromoted(move.promotesTo(), move.moved().color())
                : move.moved();
        place(move.to(), pieceToPlace);
    }

    public void undo(Move move) {
        if (move.isCastle()) {
            undoCastle(move);
            return;
        }
        if (move.isEnPassant()) {
            place(move.to(), null);
            place(move.from(), move.moved());
            place(new Position(move.to().file(), move.from().rank()), move.captured());
            return;
        }

        place(move.from(), move.moved());
        place(move.to(), move.captured());
    }

    private void applyCastle(Move move) {
        int rank = move.from().rank();
        boolean kingSide = move.kind() == Move.Kind.CASTLE_KINGSIDE;
        Position rookFrom = new Position(kingSide ? 7 : 0, rank);
        Position rookTo = new Position(kingSide ? 5 : 3, rank);
        Piece rook = pieceAt(rookFrom);

        place(move.from(), null);
        place(move.to(), move.moved());
        place(rookFrom, null);
        place(rookTo, rook);
    }

    private void undoCastle(Move move) {
        int rank = move.from().rank();
        boolean kingSide = move.kind() == Move.Kind.CASTLE_KINGSIDE;
        Position rookFrom = new Position(kingSide ? 5 : 3, rank);
        Position rookTo = new Position(kingSide ? 7 : 0, rank);
        Piece rook = pieceAt(rookFrom);

        place(move.to(), null);
        place(move.from(), move.moved());
        place(rookFrom, null);
        place(rookTo, rook);
    }

    /**
     * Builds a promoted piece without making the model package depend on the
     * factory package. The cost is duplicating the four promotion constructors
     * that PieceFactory already knows about.
     */
    private Piece createPromoted(PieceType type, Color color) {
        return switch (type) {
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            case PAWN, KING -> throw new IllegalArgumentException(
                    "Invalid promotion type: " + type);
        };
    }

    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();
        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Piece piece = squares[file][rank];
                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }
        return positions;
    }

    /**
     * Returns the square occupied by {@code color}'s king, or {@code null} if
     * this partial board has no king of that color.
     */
    public Position kingPosition(Color color) {
        for (Position position : positionsOf(color)) {
            if (pieceAt(position).type() == PieceType.KING) {
                return position;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder fen = new StringBuilder();
        for (int rank = Position.BOARD_SIZE - 1; rank >= 0; rank--) {
            if (rank < Position.BOARD_SIZE - 1) {
                fen.append('/');
            }

            int emptySquares = 0;
            for (int file = 0; file < Position.BOARD_SIZE; file++) {
                Piece piece = squares[file][rank];
                if (piece == null) {
                    emptySquares++;
                } else {
                    if (emptySquares > 0) {
                        fen.append(emptySquares);
                        emptySquares = 0;
                    }
                    fen.append(piece.symbol());
                }
            }
            if (emptySquares > 0) {
                fen.append(emptySquares);
            }
        }
        return fen.toString();
    }
}
