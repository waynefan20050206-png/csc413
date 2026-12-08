package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    @ParameterizedTest(name = "depth {1} of {0}")
    @CsvSource({
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 1, 20",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 2, 400",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 3, 8902",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 4, 197281",
            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 1, 48",
            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 2, 2039",
            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 3, 97862",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 1, 14",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 2, 191",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 3, 2812",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 4, 43238"
    })
    void matchesPublishedCounts(String fen, int depth, long expected) {
        assertEquals(expected, Perft.count(Fen.load(fen), depth));
    }

    @Test
    void restoresEveryPartOfGameState() {
        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        String boardBefore = game.board().toString();
        List<Move> historyBefore = game.history();
        CastlingRights rightsBefore = game.castlingRights();
        Position enPassantBefore = game.enPassantTarget();
        var sideBefore = game.sideToMove();

        Perft.count(game, 2);

        assertEquals(boardBefore, game.board().toString());
        assertEquals(historyBefore, game.history());
        assertEquals(rightsBefore, game.castlingRights());
        assertEquals(enPassantBefore, game.enPassantTarget());
        assertEquals(sideBefore, game.sideToMove());
    }
}
