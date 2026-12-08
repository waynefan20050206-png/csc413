package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/** The four castling permissions that cannot be inferred from a board. */
public record CastlingRights(
        boolean whiteKingSide,
        boolean whiteQueenSide,
        boolean blackKingSide,
        boolean blackQueenSide) {

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public boolean allows(Color color, boolean kingSide) {
        if (color == Color.WHITE) {
            return kingSide ? whiteKingSide : whiteQueenSide;
        }
        return kingSide ? blackKingSide : blackQueenSide;
    }

    public CastlingRights afterKingMove(Color color) {
        return color == Color.WHITE
                ? new CastlingRights(false, false, blackKingSide, blackQueenSide)
                : new CastlingRights(whiteKingSide, whiteQueenSide, false, false);
    }

    public CastlingRights afterRookLeaves(Position square) {
        if (square.equals(Position.parse("a1"))) {
            return new CastlingRights(whiteKingSide, false, blackKingSide, blackQueenSide);
        }
        if (square.equals(Position.parse("h1"))) {
            return new CastlingRights(false, whiteQueenSide, blackKingSide, blackQueenSide);
        }
        if (square.equals(Position.parse("a8"))) {
            return new CastlingRights(whiteKingSide, whiteQueenSide, blackKingSide, false);
        }
        if (square.equals(Position.parse("h8"))) {
            return new CastlingRights(whiteKingSide, whiteQueenSide, false, blackQueenSide);
        }
        return this;
    }

    public static CastlingRights parse(String field) {
        if ("-".equals(field)) {
            return none();
        }
        if (field == null || field.isEmpty() || !field.matches("K?Q?k?q?")) {
            throw new IllegalArgumentException("Invalid castling rights: " + field);
        }
        return new CastlingRights(
                field.indexOf('K') >= 0,
                field.indexOf('Q') >= 0,
                field.indexOf('k') >= 0,
                field.indexOf('q') >= 0);
    }
}
