import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
 
/**
 * ChessBoardPanel.java
 *
 * Draws the 8×8 board in the arcade pixel style from the original demo,
 * but now wired to real chess rules (via ChessRules → Piece.isValidMove).
 *
 * Features added / integrated:
 *   • Turn enforcement  – clicking the wrong colour shows an error
 *   • Legal-move hints  – green dots / tinted squares when a piece is selected
 *   • Capture tracking  – notifies CapturedPiecesPanel on every capture
 *   • Illegal-move msg  – notifies StatusPanel with a timed red message (PDF req.)
 *   • Coordinate labels – a-h files and 1-8 ranks drawn around the board
 *   • Game-over detect  – king capture ends the game (extending GameManager logic)
 *
 * Board indexing: row 0 = top (Black's back rank), row 7 = bottom (White's back rank).
 * This matches the original ChessBoardPanel convention.
 */
public class ChessBoardPanel extends JPanel {
 
    private static final int N       = 8;
    private static final int SQUARE  = 72;
    private static final int LABEL_W = 20;   // width of rank-label gutter
    private static final int LABEL_H = 20;   // height of file-label gutter
 
    private static final Color LIGHT        = new Color(0xE8C08C);
    private static final Color DARK         = new Color(0x8B5A2B);
    private static final Color SELECT       = new Color(0x00E5FF);
    private static final Color HOVER        = new Color(0xFF, 0xEB, 0x3B, 120);
    private static final Color LEGAL_FILL   = new Color(0x00, 0xFF, 0x00,  50);
    private static final Color LEGAL_DOT    = new Color(0x00, 0xCC, 0x00, 160);
    private static final Color CAPTURE_RING = new Color(0xFF, 0x30, 0x30, 180);
    private static final Color LABEL_COLOR  = new Color(0xA0, 0x80, 0x50);
    private static final Color BG           = new Color(0x1A1A24);
 
    private final Piece[][]          board         = new Piece[N][N];
    private final ChessRules         rules         = new ChessRules();
    private final PixelSpriteRenderer sprites      = new PixelSpriteRenderer();
    private final StatusPanel        statusPanel;
    private final CapturedPiecesPanel capturedPanel;
 
    private int          selRow = -1, selCol = -1;
    private int          hoverRow = -1, hoverCol = -1;
    private Piece.Color  turn    = Piece.Color.WHITE;
    private boolean      gameOver = false;
 
    // ── Constructor ───────────────────────────────────────────────────────────
    public ChessBoardPanel(StatusPanel sp, CapturedPiecesPanel cp) {
        // Panel size: board squares + gutters for coordinate labels
        setPreferredSize(new Dimension(N * SQUARE + LABEL_W,
                                       N * SQUARE + LABEL_H));
        setBackground(BG);
        this.statusPanel   = sp;
        this.capturedPanel = cp;
        setupStartingPosition();
 
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleClick(e.getX(), e.getY()); }
            @Override public void mouseMoved(MouseEvent e)   { handleHover(e.getX(), e.getY()); }
            @Override public void mouseExited(MouseEvent e)  { hoverRow = hoverCol = -1; repaint(); }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }
 
    // ── Board setup ───────────────────────────────────────────────────────────
 
    /** Standard starting position.  row 0 = Black back rank, row 7 = White back rank. */
    private void setupStartingPosition() {
        Piece.Type[] backRank = {
            Piece.Type.ROOK,   Piece.Type.KNIGHT, Piece.Type.BISHOP, Piece.Type.QUEEN,
            Piece.Type.KING,   Piece.Type.BISHOP, Piece.Type.KNIGHT, Piece.Type.ROOK
        };
        for (int c = 0; c < N; c++) {
            board[0][c] = new Piece(backRank[c],        Piece.Color.BLACK, 0, c);
            board[1][c] = new Piece(Piece.Type.PAWN,    Piece.Color.BLACK, 1, c);
            board[6][c] = new Piece(Piece.Type.PAWN,    Piece.Color.WHITE, 6, c);
            board[7][c] = new Piece(backRank[c],         Piece.Color.WHITE, 7, c);
        }
    }
 
    // ── Public reset API ─────────────────────────────────────────────────────
 
    /**
     * Resets the board to the standard starting position and clears all
     * transient state (selection, hover, turn, game-over flag).
     * Called by the "NEW GAME" button in ChessDemo.
     */
    public void resetGame() {
        // Clear board array
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                board[r][c] = null;
 
        setupStartingPosition();
        selRow = selCol = -1;
        hoverRow = hoverCol = -1;
        turn     = Piece.Color.WHITE;
        gameOver = false;
        repaint();
    }
 
    // ── Mouse handlers ────────────────────────────────────────────────────────
 
    private void handleHover(int px, int py) {
        int col = (px - LABEL_W) / SQUARE;
        int row = py / SQUARE;
        boolean inBounds = col >= 0 && col < N && row >= 0 && row < N;
        hoverRow = inBounds ? row : -1;
        hoverCol = inBounds ? col : -1;
        repaint();
    }
 
    private void handleClick(int px, int py) {
        if (gameOver) return;
 
        int col = (px - LABEL_W) / SQUARE;
        int row = py / SQUARE;
        if (row < 0 || row >= N || col < 0 || col >= N) return;
 
        if (selRow < 0) {
            Piece clicked = board[row][col];
            if (clicked == null) return;
 
            if (clicked.getColor() != turn) {
                statusPanel.showIllegalMove("That's " + clicked.getColor().name()
                        + "'s piece!");
            } else {
                selRow = row;
                selCol = col;
            }
 
        } else if (row == selRow && col == selCol) {
            selRow = selCol = -1;
 
        } else if (rules.isLegalMove(board, selRow, selCol, row, col)) {
            executeMove(selRow, selCol, row, col);
            selRow = selCol = -1;
 
        } else if (board[row][col] != null
                && board[row][col].getColor() == turn) {
            selRow = row;
            selCol = col;
 
        } else {
            Piece mover = board[selRow][selCol];
            statusPanel.showIllegalMove("Illegal move for "
                    + capitalize(mover.getType().name()) + "!");
        }
 
        repaint();
    }
 
 
    private void executeMove(int fromR, int fromC, int toR, int toC) {
        Piece captured = board[toR][toC];
 
        // Register capture
        if (captured != null) {
            capturedPanel.addCaptured(captured);
        }
 
        // Perform the move
        board[toR][toC] = board[fromR][fromC];
        board[toR][toC].setPosition(toR, toC);
        board[fromR][fromC] = null;
 
        // Check for pawn promotion (auto-queen)
        Piece moved = board[toR][toC];
        if (moved.getType() == Piece.Type.PAWN) {
            boolean whitePromotes = moved.getColor() == Piece.Color.WHITE && toR == 0;
            boolean blackPromotes = moved.getColor() == Piece.Color.BLACK && toR == N - 1;
            if (whitePromotes || blackPromotes) {
                board[toR][toC] = new Piece(Piece.Type.QUEEN, moved.getColor(), toR, toC);
                statusPanel.showMessage("Pawn promoted to QUEEN!");
            }
        }
 
        // King captured → game over  (extends original GameManager win condition)
        if (captured != null && captured.getType() == Piece.Type.KING) {
            String winner = (captured.getColor() == Piece.Color.BLACK) ? "WHITE" : "BLACK";
            statusPanel.showGameOver(winner + " WINS!");
            gameOver = true;
            return;
        }
 
        // Switch turn
        turn = (turn == Piece.Color.WHITE) ? Piece.Color.BLACK : Piece.Color.WHITE;
        statusPanel.setTurn(turn);
    }
 
 
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
 
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
 
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                int x = LABEL_W + c * SQUARE;
                int y = r * SQUARE;
 
                // Base square colour (checkerboard)
                g.setColor(((r + c) & 1) == 0 ? LIGHT : DARK);
                g.fillRect(x, y, SQUARE, SQUARE);
 
                // Hover tint (skip if this is the selected square)
                if (r == hoverRow && c == hoverCol
                        && !(r == selRow && c == selCol)) {
                    g.setColor(HOVER);
                    g.fillRect(x, y, SQUARE, SQUARE);
                }
 
                // Legal-move highlights when a piece is selected
                if (selRow >= 0 && rules.isLegalMove(board, selRow, selCol, r, c)) {
                    if (board[r][c] != null) {
                        // Enemy piece that can be captured → red ring
                        g.setColor(CAPTURE_RING);
                        g.setStroke(new BasicStroke(3f));
                        g.drawRect(x + 2, y + 2, SQUARE - 4, SQUARE - 4);
                    } else {
                        // Empty reachable square → green tint + dot
                        g.setColor(LEGAL_FILL);
                        g.fillRect(x, y, SQUARE, SQUARE);
                        g.setColor(LEGAL_DOT);
                        int dotR = 10;
                        g.fillOval(x + SQUARE / 2 - dotR,
                                   y + SQUARE / 2 - dotR,
                                   dotR * 2, dotR * 2);
                    }
                }
 
                // Draw piece sprite
                if (board[r][c] != null) {
                    sprites.draw(g, board[r][c], x, y, SQUARE);
                }
            }
        }
 
        if (selRow >= 0) {
            g.setColor(SELECT);
            g.setStroke(new BasicStroke(4f));
            int sx = LABEL_W + selCol * SQUARE;
            int sy = selRow * SQUARE;
            g.drawRect(sx + 2, sy + 2, SQUARE - 4, SQUARE - 4);
        }
 
        drawLabels(g);
 
        g.dispose();
    }
 
    /** Draws a-h file labels and 1-8 rank labels around the board. */
    private void drawLabels(Graphics2D g) {
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(LABEL_COLOR);
        FontMetrics fm = g.getFontMetrics();
 
        // Files: a–h below the board
        int fileY = N * SQUARE + 14;
        for (int c = 0; c < N; c++) {
            String lbl = String.valueOf((char)('a' + c));
            int x = LABEL_W + c * SQUARE + (SQUARE - fm.stringWidth(lbl)) / 2;
            g.drawString(lbl, x, fileY);
        }
 
        // Ranks: 8 at top → 1 at bottom, in the left gutter
        for (int r = 0; r < N; r++) {
            String lbl = String.valueOf(N - r);   // row 0 = rank 8
            int y = r * SQUARE + SQUARE / 2 + fm.getAscent() / 2;
            int x = (LABEL_W - fm.stringWidth(lbl)) / 2;
            g.drawString(lbl, x, y);
        }
    }
 
 
    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.charAt(0) + s.substring(1).toLowerCase();
    }
}









