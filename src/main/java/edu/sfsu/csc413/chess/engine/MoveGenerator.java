package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.King;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Rook;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>At M4 this is {@link #pseudoLegalMoves} unfiltered: the right colour
     * and the right geometry. M5 adds the one global rule, king safety, here
     * and only here. {@code Game.legalMoves()} calls this and does not change
     * when it tightens.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        List<Move> legalMoves = new ArrayList<>();
        for (Move move : pseudoLegalMoves(board, color)) {
            board.apply(move);
            boolean leavesKingInCheck;
            try {
                leavesKingInCheck = isInCheck(board, color);
            } finally {
                board.undo(move);
            }
            if (!leavesKingInCheck) {
                legalMoves.add(move);
            }
        }
        return legalMoves;
    }

    /**
     * Every legal move using the full game state, including castling and
     * en passant information that cannot be recovered from the board alone.
     */
    public static List<Move> legalMoves(Game game) {
        Board board = game.board();
        Color color = game.sideToMove();
        List<Move> candidates = new ArrayList<>(pseudoLegalMoves(board, color));

        addEnPassantCandidates(game, candidates);
        addCastleCandidates(game, candidates);

        List<Move> legalMoves = new ArrayList<>();
        for (Move move : candidates) {
            board.apply(move);
            try {
                if (!isInCheck(board, color)) {
                    legalMoves.add(move);
                }
            } finally {
                board.undo(move);
            }
        }
        return legalMoves;
    }

    private static void addEnPassantCandidates(Game game, List<Move> moves) {
        Position target = game.enPassantTarget();
        if (target == null || !game.board().isEmpty(target)) {
            return;
        }

        Board board = game.board();
        Color color = game.sideToMove();
        int pawnRank = target.rank() - color.pawnDirection();
        if (!Position.isOnBoard(target.file(), pawnRank)) {
            return;
        }

        Position capturedSquare = new Position(target.file(), pawnRank);
        Piece capturedPawn = board.pieceAt(capturedSquare);
        if (!(capturedPawn instanceof Pawn)
                || capturedPawn.color() == color) {
            return;
        }

        for (int fileDelta : new int[] { -1, 1 }) {
            int fromFile = target.file() + fileDelta;
            if (!Position.isOnBoard(fromFile, pawnRank)) {
                continue;
            }

            Position from = new Position(fromFile, pawnRank);
            Piece pawn = board.pieceAt(from);
            if (pawn instanceof Pawn && pawn.color() == color) {
                moves.add(Move.enPassant(from, target, pawn, capturedPawn));
            }
        }
    }

    private static void addCastleCandidates(Game game, List<Move> moves) {
        Board board = game.board();
        Color color = game.sideToMove();
        int rank = color == Color.WHITE ? 0 : 7;
        Position kingFrom = new Position(4, rank);
        Piece king = board.pieceAt(kingFrom);

        if (!(king instanceof King)
                || king.color() != color
                || isInCheck(board, color)) {
            return;
        }

        addCastleCandidate(game, moves, king, true);
        addCastleCandidate(game, moves, king, false);
    }

    private static void addCastleCandidate(
            Game game, List<Move> moves, Piece king, boolean kingSide) {
        Color color = game.sideToMove();
        if (!game.castlingRights().allows(color, kingSide)) {
            return;
        }

        Board board = game.board();
        int rank = color == Color.WHITE ? 0 : 7;
        Position kingFrom = new Position(4, rank);
        Position rookSquare = new Position(kingSide ? 7 : 0, rank);
        Piece rook = board.pieceAt(rookSquare);
        if (!(rook instanceof Rook) || rook.color() != color) {
            return;
        }

        int transitFile = kingSide ? 5 : 3;
        int destinationFile = kingSide ? 6 : 2;
        int firstEmptyFile = kingSide ? 5 : 1;
        int lastEmptyFile = kingSide ? 6 : 3;
        for (int file = firstEmptyFile; file <= lastEmptyFile; file++) {
            if (!board.isEmpty(new Position(file, rank))) {
                return;
            }
        }

        Position transit = new Position(transitFile, rank);
        if (!kingSafeAfterStep(board, kingFrom, transit, king, color)) {
            return;
        }

        moves.add(Move.castle(
                kingFrom,
                new Position(destinationFile, rank),
                king,
                kingSide));
    }

    private static boolean kingSafeAfterStep(
            Board board,
            Position from,
            Position to,
            Piece king,
            Color color) {
        Move step = Move.quiet(from, to, king);
        board.apply(step);
        try {
            return !isInCheck(board, color);
        } finally {
            board.undo(step);
        }
    }

    /**
     * Returns whether {@code color}'s king is attacked by the opposing side.
     * A partial board with no king of that color is not considered in check.
     */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);
        return king != null && isAttacked(board, king, color.opposite());
    }

    /**
     * Returns whether any piece of {@code attacker} attacks {@code target}.
     */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        for (Position from : board.positionsOf(attacker)) {
            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Describes the current position for the side whose turn it is.
     */
    public static GameStatus status(Board board, Color sideToMove) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMove = !legalMoves(board, sideToMove).isEmpty();

        if (hasLegalMove) {
            return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
        return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
    }

    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }
}
