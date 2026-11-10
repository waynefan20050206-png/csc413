package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashSet;
import java.util.Set;

/** A click-to-move Swing chess board. */
public class SwingView implements BoardView {

    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);
    private static final Color SELECTED = new Color(246, 246, 105);
    private static final Color LEGAL = new Color(145, 190, 95);

    private final JButton[][] squares = new JButton[8][8];
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final JButton undo = new JButton("Undo");

    private GameController controller;
    private Game game;
    private JFrame frame;
    private Position selected;
    private String pendingMessage = " ";

    @Override
    public void render(Game game) {
        this.game = game;
        onEventThread(this::refresh);
    }

    @Override
    public void showMessage(String text) {
        pendingMessage = text;
        onEventThread(() -> message.setText(text));
    }

    @Override
    public void start(GameController controller) {
        this.controller = controller;
        SwingUtilities.invokeLater(this::buildWindow);
    }

    @Override
    public PieceType promotionChoice(Game game) {
        return PieceType.QUEEN;
    }

    @Override
    public void close() {
        onEventThread(() -> {
            for (JButton[] row : squares) {
                for (JButton square : row) {
                    if (square != null) {
                        square.setEnabled(false);
                    }
                }
            }
            undo.setEnabled(false);
        });
    }

    private void buildWindow() {
        if (frame != null) {
            frame.toFront();
            return;
        }

        frame = new JFrame("CSC 413 Chess");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.add(status, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(8, 8));
        for (int displayRow = 0; displayRow < 8; displayRow++) {
            int rank = 7 - displayRow;
            for (int file = 0; file < 8; file++) {
                Position position = new Position(file, rank);
                JButton square = new JButton();
                square.setPreferredSize(new Dimension(72, 72));
                square.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
                square.setFocusPainted(false);
                square.addActionListener(event -> squareClicked(position));
                squares[file][rank] = square;
                board.add(square);
            }
        }
        board.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        frame.add(board, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        undo.addActionListener(event -> controller.handle(new PlayerAction.Undo()));
        controls.add(undo, BorderLayout.WEST);
        controls.add(message, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationByPlatform(true);
        refresh();
        message.setText(pendingMessage);
        frame.setVisible(true);
    }

    private void squareClicked(Position target) {
        if (game == null || game.isGameOver()) {
            return;
        }

        if (selected == null) {
            if (hasLegalMoveFrom(target)) {
                selected = target;
                refresh();
            }
            return;
        }

        if (hasLegalMoveFrom(target)) {
            selected = target;
            refresh();
            return;
        }

        String notation = selected.toString() + target;
        selected = null;
        controller.handle(new PlayerAction.Move(notation));
    }

    private boolean hasLegalMoveFrom(Position position) {
        return game.legalMoves().stream().anyMatch(move -> move.from().equals(position));
    }

    private void refresh() {
        if (frame == null || game == null) {
            return;
        }

        Set<Position> legalTargets = new HashSet<>();
        if (selected != null) {
            for (Move move : game.legalMoves()) {
                if (move.from().equals(selected)) {
                    legalTargets.add(move.to());
                }
            }
        }

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Position position = new Position(file, rank);
                JButton square = squares[file][rank];
                Piece piece = game.board().pieceAt(position);
                square.setText(piece == null ? "" : String.valueOf(piece.symbol()));
                square.setForeground(Color.BLACK);
                Color base = (file + rank) % 2 == 0 ? DARK : LIGHT;
                square.setBackground(position.equals(selected) ? SELECTED
                        : legalTargets.contains(position) ? LEGAL : base);
            }
        }
        status.setText(game.sideToMove() + " to move  |  " + game.status());
    }

    private void onEventThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
