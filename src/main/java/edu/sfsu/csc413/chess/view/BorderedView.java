package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;

import java.io.PrintStream;
import java.util.Scanner;

/** A terminal board with a frame, drawn from the side whose turn it is. */
public class BorderedView implements BoardView {

    private final TextBoardRenderer renderer = new TextBoardRenderer(PieceGlyphs.FIGURES);
    private final PrintStream out;
    private final Scanner in;

    public BorderedView() {
        this(System.out, new Scanner(System.in));
    }

    BorderedView(PrintStream out, Scanner in) {
        this.out = out;
        this.in = in;
    }

    @Override
    public void render(Game game) {
        Color perspective = game.sideToMove();
        String[] lines = renderer.render(game.board(), perspective).split("\\R");
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, line.length());
        }

        String edge = "+" + "-".repeat(width + 2) + "+";
        out.println(edge);
        for (String line : lines) {
            out.printf("| %-" + width + "s |%n", line);
        }
        out.println(edge);
        out.println(game.sideToMove() + " to move  |  " + game.status());
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void start(GameController controller) {
        controller.runLoop();
    }

    @Override
    public PlayerAction nextAction(Game game) {
        out.print("Border view move: ");
        out.flush();
        return PlayerAction.parse(in.hasNextLine() ? in.nextLine() : "quit");
    }
}
