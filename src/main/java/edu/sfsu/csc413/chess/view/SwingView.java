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
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

/** A painted Swing board with click-to-move input. */
public class SwingView implements BoardView {

    private final BoardPanel board = new BoardPanel();
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final JButton undo = new JButton("Undo");

    private JFrame frame;
    private GameController controller;
    private Game game;
    private Position selected;
    private String pendingMessage = " ";

    @Override
    public void render(Game game) {
        this.game = game;
        onEventThread(() -> {
            board.repaint();
            status.setText(game.sideToMove() + " to move  |  " + game.status());
        });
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
            board.setEnabled(false);
            undo.setEnabled(false);
        });
    }

    private void buildWindow() {
        frame = new JFrame("CSC 413 Chess — Painted View");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.add(status, BorderLayout.NORTH);
        frame.add(board, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
        undo.addActionListener(event -> controller.handle(new PlayerAction.Undo()));
        controls.add(undo, BorderLayout.WEST);
        controls.add(message, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        message.setText(pendingMessage);
        if (game != null) {
            status.setText(game.sideToMove() + " to move  |  " + game.status());
        }
        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }

    private void squareClicked(Position target) {
        if (!board.isEnabled() || game == null || game.isGameOver()) {
            return;
        }
        if (selected == null || hasLegalMoveFrom(target)) {
            selected = hasLegalMoveFrom(target) ? target : null;
            board.repaint();
            return;
        }

        String notation = selected.toString() + target;
        selected = null;
        controller.handle(new PlayerAction.Move(notation));
    }

    private boolean hasLegalMoveFrom(Position position) {
        return game.legalMoves().stream().anyMatch(move -> move.from().equals(position));
    }

    private Set<Position> legalTargets() {
        Set<Position> targets = new HashSet<>();
        if (selected != null) {
            for (Move move : game.legalMoves()) {
                if (move.from().equals(selected)) {
                    targets.add(move.to());
                }
            }
        }
        return targets;
    }

    private void onEventThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

    private final class BoardPanel extends JPanel {

        private static final int MARGIN = 28;
        private static final int SQUARE = 70;

        private BoardPanel() {
            setPreferredSize(new Dimension(MARGIN * 2 + SQUARE * 8,
                    MARGIN * 2 + SQUARE * 8));
            setBackground(new Color(43, 45, 48));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    int file = (event.getX() - MARGIN) / SQUARE;
                    int row = (event.getY() - MARGIN) / SQUARE;
                    if (event.getX() >= MARGIN && event.getY() >= MARGIN
                            && Position.isOnBoard(file, row)) {
                        squareClicked(new Position(file, 7 - row));
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Set<Position> targets = game == null ? Set.of() : legalTargets();

            for (int file = 0; file < 8; file++) {
                for (int rank = 0; rank < 8; rank++) {
                    Position position = new Position(file, rank);
                    int x = MARGIN + file * SQUARE;
                    int y = MARGIN + (7 - rank) * SQUARE;
                    g.setColor((file + rank) % 2 == 0
                            ? new Color(118, 150, 86) : new Color(238, 238, 210));
                    g.fillRect(x, y, SQUARE, SQUARE);

                    if (position.equals(selected)) {
                        g.setColor(new Color(255, 215, 0, 180));
                        g.setStroke(new BasicStroke(5));
                        g.drawRect(x + 3, y + 3, SQUARE - 6, SQUARE - 6);
                    }
                    if (targets.contains(position)) {
                        g.setColor(new Color(25, 25, 25, 120));
                        g.fillOval(x + 27, y + 27, 16, 16);
                    }

                    if (game != null) {
                        drawPiece(g, game.board().pieceAt(position), x, y);
                    }
                }
            }
            drawCoordinates(g);
            g.dispose();
        }

        private void drawPiece(Graphics2D g, Piece piece, int x, int y) {
            if (piece == null) {
                return;
            }
            String glyph = PieceGlyphs.FIGURES.glyphFor(piece);
            g.setFont(new Font(Font.SERIF, Font.PLAIN, 48));
            FontMetrics metrics = g.getFontMetrics();
            int textX = x + (SQUARE - metrics.stringWidth(glyph)) / 2;
            int textY = y + (SQUARE - metrics.getHeight()) / 2 + metrics.getAscent();
            g.setColor(piece.color() == edu.sfsu.csc413.chess.model.Color.WHITE
                    ? Color.WHITE : Color.BLACK);
            g.drawString(glyph, textX, textY);
        }

        private void drawCoordinates(Graphics2D g) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.setColor(Color.WHITE);
            for (int index = 0; index < 8; index++) {
                g.drawString(String.valueOf((char) ('a' + index)),
                        MARGIN + index * SQUARE + SQUARE / 2, MARGIN + SQUARE * 8 + 18);
                g.drawString(String.valueOf(8 - index), 9,
                        MARGIN + index * SQUARE + SQUARE / 2 + 5);
            }
        }
    }
}
