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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Set;

/** A compact Swing board that sends click actions through the controller. */
public class SwingView implements BoardView {

    private static final Color LIGHT = new Color(238, 238, 210);
    private static final Color DARK = new Color(118, 150, 86);
    private static final Color SELECTED = new Color(100, 180, 255);
    private static final Color LEGAL = new Color(186, 202, 68);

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
        PieceType[] choices = {
                PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
        };
        Object chosen = JOptionPane.showInputDialog(frame, "Promote pawn to:",
                "Promotion", JOptionPane.QUESTION_MESSAGE, null, choices, PieceType.QUEEN);
        return chosen instanceof PieceType type ? type : PieceType.QUEEN;
    }

    @Override
    public void close() {
        onEventThread(() -> {
            if (frame == null) {
                return;
            }
            if (game != null && game.isGameOver()) {
                setInputEnabled(false);
            } else {
                frame.dispose();
            }
        });
    }

    private void buildWindow() {
        if (frame != null) {
            frame.toFront();
            return;
        }

        frame = new JFrame("CSC 413 Chess");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                controller.handle(new PlayerAction.Quit());
            }
        });
        frame.setLayout(new BorderLayout(8, 8));
        frame.add(status, BorderLayout.NORTH);
        frame.add(createBoard(), BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
        undo.addActionListener(event -> {
            selected = null;
            controller.handle(new PlayerAction.Undo());
        });
        controls.add(undo, BorderLayout.WEST);
        controls.add(message, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationByPlatform(true);
        refresh();
        message.setText(pendingMessage);
        frame.setVisible(true);
    }

    private JPanel createBoard() {
        JPanel board = new JPanel(new GridLayout(10, 10));
        board.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        for (int row = 0; row < 10; row++) {
            for (int column = 0; column < 10; column++) {
                if (row == 0 || row == 9 || column == 0 || column == 9) {
                    board.add(coordinateLabel(row, column));
                } else {
                    int file = column - 1;
                    int rank = 8 - row;
                    Position position = new Position(file, rank);
                    JButton square = new JButton();
                    square.setPreferredSize(new Dimension(68, 68));
                    square.setFont(new Font(Font.SERIF, Font.PLAIN, 42));
                    square.setFocusPainted(false);
                    square.addActionListener(event -> squareClicked(position));
                    squares[file][rank] = square;
                    board.add(square);
                }
            }
        }
        return board;
    }

    private JLabel coordinateLabel(int row, int column) {
        String text = "";
        if ((row == 0 || row == 9) && column > 0 && column < 9) {
            text = String.valueOf((char) ('a' + column - 1));
        } else if ((column == 0 || column == 9) && row > 0 && row < 9) {
            text = String.valueOf(9 - row);
        }
        return new JLabel(text, SwingConstants.CENTER);
    }

    private void squareClicked(Position target) {
        if (game == null || game.isGameOver()) {
            return;
        }
        if (selected == null || hasLegalMoveFrom(target)) {
            selected = hasLegalMoveFrom(target) ? target : null;
            refresh();
            return;
        }

        String notation = selected.toString() + target;
        selected = null;
        message.setText(" ");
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
                square.setText(piece == null ? "" : PieceGlyphs.FIGURES.glyphFor(piece));
                square.setForeground(piece != null
                        && piece.color() == edu.sfsu.csc413.chess.model.Color.WHITE
                        ? new Color(25, 55, 95) : new Color(35, 20, 20));
                Color base = (file + rank) % 2 == 0 ? DARK : LIGHT;
                square.setBackground(position.equals(selected) ? SELECTED
                        : legalTargets.contains(position) ? LEGAL : base);
            }
        }
        status.setText(game.sideToMove() + " to move  |  " + game.status());
    }

    private void setInputEnabled(boolean enabled) {
        for (JButton[] row : squares) {
            for (JButton square : row) {
                square.setEnabled(enabled);
            }
        }
        undo.setEnabled(enabled);
    }

    private void onEventThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
