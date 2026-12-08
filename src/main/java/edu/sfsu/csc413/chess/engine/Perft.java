package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;

/** Counts the leaves in a legal-move tree. */
public final class Perft {

    private Perft() {
    }

    /** Counts all legal move sequences of exactly {@code depth} plies. */
    public static long count(Game game, int depth) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
        for (Move move : List.copyOf(game.legalMoves())) {
            game.play(move);
            try {
                nodes += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }
        return nodes;
    }
}
