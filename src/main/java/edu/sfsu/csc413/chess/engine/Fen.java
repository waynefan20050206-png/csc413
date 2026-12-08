package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/** Loads a game position from Forsyth-Edwards Notation. */
public final class Fen {

    private Fen() {
    }

    /** Loads all six FEN fields, retaining the state relevant to legal moves. */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN cannot be null or blank");
        }

        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) {
            throw new IllegalArgumentException("FEN must have six fields");
        }

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid active color: " + fields[1]);
        };

        Board board = BoardFactory.fromFen(fields[0]);
        CastlingRights castlingRights = CastlingRights.parse(fields[2]);
        Position enPassantTarget = parseEnPassant(fields[3], sideToMove, board);

        parseCounter(fields[4], "halfmove clock", 0);
        parseCounter(fields[5], "fullmove number", 1);

        return new Game(
                board, sideToMove, castlingRights, enPassantTarget);
    }

    private static Position parseEnPassant(
            String field, Color sideToMove, Board board) {
        if (field.equals("-")) {
            return null;
        }
        if (!field.matches("[a-h][36]")) {
            throw new IllegalArgumentException(
                    "Invalid en passant target: " + field);
        }

        Position target = Position.parse(field);
        int expectedRank = sideToMove == Color.WHITE ? 5 : 2;
        if (target.rank() != expectedRank || !board.isEmpty(target)) {
            throw new IllegalArgumentException(
                    "En passant target is inconsistent with the position");
        }
        return target;
    }

    private static int parseCounter(
            String field, String name, int minimum) {
        try {
            int value = Integer.parseInt(field);
            if (value < minimum) {
                throw new IllegalArgumentException(
                        name + " must be at least " + minimum);
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid " + name + ": " + field, exception);
        }
    }
}
