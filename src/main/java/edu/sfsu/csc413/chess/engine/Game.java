package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.King;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Rook;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private final List<StateBeforeMove> previousStates = new ArrayList<>();

    private Color sideToMove;

    private CastlingRights castlingRights;

    private Position enPassantTarget;

    private record StateBeforeMove(
            Color sideToMove,
            CastlingRights castlingRights,
            Position enPassantTarget) {
    }

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, CastlingRights.all(), null);
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, CastlingRights.none(), null);
    }

    /** Starts a game from a board and its history-dependent FEN state. */
    public Game(
            Board board,
            Color sideToMove,
            CastlingRights castlingRights,
            Position enPassantTarget) {
        if (board == null || sideToMove == null || castlingRights == null) {
            throw new IllegalArgumentException("Game state cannot be null");
        }
        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Position enPassantTarget() {
        return enPassantTarget;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(this);
    }

    /** Returns the current check or game-over state. */
    public GameStatus status() {
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);
        if (legalMoves().isEmpty()) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }

    /** Returns whether the position has reached checkmate or stalemate. */
    public boolean isGameOver() {
        return status().isGameOver();
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        previousStates.add(new StateBeforeMove(
                sideToMove, castlingRights, enPassantTarget));

        CastlingRights nextRights = castlingRights;
        if (move.moved() instanceof King) {
            nextRights = nextRights.afterKingMove(sideToMove);
        }
        if (move.moved() instanceof Rook) {
            nextRights = nextRights.afterRookLeaves(move.from());
        }
        if (move.captured() instanceof Rook) {
            nextRights = nextRights.afterRookLeaves(move.to());
        }

        Position nextEnPassantTarget = null;
        if (move.moved() instanceof Pawn
                && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            nextEnPassantTarget = new Position(
                    move.from().file(),
                    (move.from().rank() + move.to().rank()) / 2);
        }

        board.apply(move);
        history.add(move);
        castlingRights = nextRights;
        enPassantTarget = nextEnPassantTarget;
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move move = history.removeLast();
        board.undo(move);

        StateBeforeMove previous = previousStates.removeLast();
        sideToMove = previous.sideToMove();
        castlingRights = previous.castlingRights();
        enPassantTarget = previous.enPassantTarget();
        return Optional.of(move);
    }
}
