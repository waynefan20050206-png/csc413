package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpecialMoveTest {

    @Test
    void castlesAndUndoRestoresKingRookAndRights() {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        Move castle = game.findLegalMove("e1g1").orElseThrow();

        game.play(castle);

        assertEquals(PieceType.KING,
                game.board().pieceAt(Position.parse("g1")).type());
        assertEquals(PieceType.ROOK,
                game.board().pieceAt(Position.parse("f1")).type());
        assertFalse(game.castlingRights().whiteKingSide());
        assertFalse(game.castlingRights().whiteQueenSide());

        game.undoLastMove();

        assertEquals(PieceType.KING,
                game.board().pieceAt(Position.parse("e1")).type());
        assertEquals(PieceType.ROOK,
                game.board().pieceAt(Position.parse("h1")).type());
        assertEquals(CastlingRights.all(), game.castlingRights());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    void enPassantRemovesAdjacentPawnAndUndoRestoresIt() {
        Game game = Fen.load("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        Move capture = game.findLegalMove("e5d6").orElseThrow();

        game.play(capture);

        assertEquals(Color.WHITE,
                game.board().pieceAt(Position.parse("d6")).color());
        assertNull(game.board().pieceAt(Position.parse("d5")));
        assertNull(game.enPassantTarget());

        game.undoLastMove();

        assertEquals(Color.WHITE,
                game.board().pieceAt(Position.parse("e5")).color());
        assertEquals(Color.BLACK,
                game.board().pieceAt(Position.parse("d5")).color());
        assertEquals(Position.parse("d6"), game.enPassantTarget());
    }

    @Test
    void enPassantExpiresAfterOneReply() {
        Game game = Fen.load("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        game.play(game.findLegalMove("e1f1").orElseThrow());
        game.play(game.findLegalMove("e8f8").orElseThrow());

        assertTrue(game.findLegalMove("e5d6").isEmpty());
    }

    @Test
    void rookMovePermanentlyRemovesOnlyItsOwnRight() {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        game.play(game.findLegalMove("h1h2").orElseThrow());
        game.play(game.findLegalMove("e8e7").orElseThrow());
        game.play(game.findLegalMove("h2h1").orElseThrow());
        game.play(game.findLegalMove("e7e8").orElseThrow());

        assertFalse(game.castlingRights().whiteKingSide());
        assertTrue(game.castlingRights().whiteQueenSide());
        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    void cannotCastleAcrossAnAttackedSquare() {
        Game game = Fen.load("4kr2/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    void enPassantCannotExposeOwnKingAlongRank() {
        Game game = Fen.load("8/8/8/KPp4r/8/8/8/4k3 w - c6 0 1");

        assertTrue(game.findLegalMove("b5c6").isEmpty());
    }
}
