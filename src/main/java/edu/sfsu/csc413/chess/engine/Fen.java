package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;

/** Loads a game position from Forsyth-Edwards Notation. */
public final class Fen {

    private Fen() {
    }

    /**
     * Loads the placement and side-to-move fields needed by the M7 engine.
     * M8 will extend this to retain the history-dependent fields as well.
     */
    public static Game load(String fen) {
        if (fen == null) {
            throw new IllegalArgumentException("FEN cannot be null");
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

        return new Game(BoardFactory.fromFen(fields[0]), sideToMove);
    }
}
