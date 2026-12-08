package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FenTest {

    @Test
    void loadsAllMoveRelevantFields() {
        Game game = Fen.load(
                "rnbqkbnr/pppp1ppp/8/4p3/8/8/PPPPPPPP/RNBQKBNR w KQkq e6 0 2");

        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(CastlingRights.all(), game.castlingRights());
        assertEquals(Position.parse("e6"), game.enPassantTarget());
    }

    @Test
    void loadsBlackWithoutHistoryRights() {
        Game game = Fen.load("8/8/8/8/8/8/8/8 b - - 0 1");

        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(CastlingRights.none(), game.castlingRights());
        assertNull(game.enPassantTarget());
    }

    @Test
    void rejectsMalformedFields() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - -"));
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 x - - 0 1"));
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w KK - 0 1"));
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - e3 0 1"));
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - - -1 1"));
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - - 0 0"));
    }
}
