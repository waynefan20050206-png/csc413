package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Optional;

/**
 * Connects the player's decisions to the game: carry out what was asked, then
 * ask the view to redraw.
 *
 * <p>This is the C in MVC. It is the only class that knows about both the
 * {@link Game} and the {@link BoardView}. It holds no game state of its own:
 * the model owns the position, the view owns the display, and the controller
 * owns only the conversation between them.
 *
 * <p>When you are done, this class mentions no {@code Scanner}, no
 * {@code System.out}, no window, and none of the words "undo", "moves", or
 * "quit". Those belong to the view and to {@link PlayerAction#parse}.
 */
public class GameController {

    private final Game game;
    private final BoardView view;
    private boolean playerStopped;

    public GameController(Game game, BoardView view) {
        this.game = game;
        this.view = view;
    }

    /** The game being played, so a view can read it in order to draw it. */
    public Game game() {
        return game;
    }

    /**
     * Greets the player, draws the opening position, and hands control to the
     * view with {@link BoardView#start}.
     */
    public void start() {
        view.showMessage("Welcome to CSC 413 Chess.");
        view.render(game);
        view.start(this);
    }

    /**
     * The ask-and-handle loop, for views that can wait for input.
     *
     * <p>Asks the view for the next action and handles it, until the player
     * quits or the game is over. A console view calls this from its
     * {@code start}; an event-driven view never calls it.
     */
    public void runLoop() {
        while (!playerStopped && !game.isGameOver()) {
            handle(view.nextAction(game));
        }
    }

    /**
     * Carries out one player action and redraws.
     *
     * <p>Every route into the game goes through here: {@link #runLoop()} calls
     * it, and so will a button's click handler in M7. The handout lists what
     * each of the four actions does and what the player is told.
     */
    public void handle(PlayerAction action) {
        switch (action) {
            case PlayerAction.Move requested -> play(requested.notation());
            case PlayerAction.Undo ignored -> takeBack();
            case PlayerAction.ShowMoves ignored -> showLegalChoices();
            case PlayerAction.Quit ignored -> {
                playerStopped = true;
                view.showMessage("Goodbye.");
                view.close();
                return;
            }
        }

        view.render(game);
        announceResult();
    }

    private void play(String notation) {
        Optional<Move> move = game.findLegalMove(notation);
        if (move.isEmpty() && notation != null && notation.length() == 4) {
            String promotedNotation = notation
                    + Character.toLowerCase(view.promotionChoice(game).symbol());
            move = game.findLegalMove(promotedNotation);
        }

        if (move.isPresent()) {
            game.play(move.orElseThrow());
        } else {
            view.showMessage("Not a legal move: '" + notation + "'.");
        }
    }

    private void takeBack() {
        if (game.undoLastMove().isEmpty()) {
            view.showMessage("Nothing to undo.");
        }
    }

    private void showLegalChoices() {
        List<String> choices = game.legalMoves().stream()
                .map(Move::toString)
                .sorted()
                .toList();
        view.showMessage(choices.size() + " legal moves: " + String.join(" ", choices));
    }

    private void announceResult() {
        switch (game.status()) {
            case CHECKMATE -> {
                view.showMessage("Checkmate. " + game.sideToMove().opposite() + " wins.");
                view.close();
            }
            case STALEMATE -> {
                view.showMessage("Stalemate. The game is a draw.");
                view.close();
            }
            case IN_PROGRESS, CHECK -> {
                // The game continues.
            }
        }
    }
}
