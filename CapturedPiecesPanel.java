//wick
//SER120
//CapturedPiecePanal.java

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
 
/**
 * CapturedPiecesPanel.java
 *
 * Sidebar panel (PDF requirement) that displays captured pieces.
 * Top half  → pieces White has taken (Black pieces).
 * Bottom half → pieces Black has taken (White pieces).
 *
 * Pieces are rendered using the same PixelSpriteRenderer used on the board,
 * so the arcade aesthetic stays consistent.
 */
public class CapturedPiecesPanel extends JPanel {
 
    // Pieces taken by each side
    private final List<Piece> capturedByWhite = new ArrayList<>(); // Black pieces White captured
    private final List<Piece> capturedByBlack = new ArrayList<>(); // White pieces Black captured
 
    private final PixelSpriteRenderer sprites = new PixelSpriteRenderer();
 
    private static final int PANEL_W    = 110;
    private static final int PIECE_SIZE = 34;
    private static final int PAD        = 6;
 
    // Palette pulled from ChessBoardPanel
    private static final Color BG       = new Color(0x12121C);
    private static final Color DIVIDER  = new Color(0x8B5A2B);
    private static final Color LABEL    = new Color(0xE8C08C);
    private static final Color SUB      = new Color(0x8B7355);
 
    public CapturedPiecesPanel() {
        setPreferredSize(new Dimension(PANEL_W, 576));
        setBackground(BG);
    }
 
    /**
     * Call this whenever a piece is captured on the board.
     * The panel figures out which "taken by" list it belongs to.
     */
    public void addCaptured(Piece piece) {
        if (piece.getColor() == Piece.Color.BLACK) {
            capturedByWhite.add(piece);
        } else {
            capturedByBlack.add(piece);
        }
        repaint();
    }
 
    /** Remove all captured pieces (used for a new game). */
    public void reset() {
        capturedByWhite.clear();
        capturedByBlack.clear();
        repaint();
    }
 
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
 
        // Pixel-sharp rendering matches the board sprites
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
 
        int halfH  = getHeight() / 2;
        int colW   = getWidth() - PAD * 2;
 
        // ── TOP HALF: White's captures ───────────────────────────────────────
        drawSectionHeader(g, "WHITE", "TAKES", PAD, 12);
        drawCapturedPieces(g, capturedByWhite, PAD, 38, colW, halfH - 38 - 4);
 
        // ── Divider ──────────────────────────────────────────────────────────
        g.setColor(DIVIDER);
        g.fillRect(0, halfH - 1, getWidth(), 3);
 
        // ── BOTTOM HALF: Black's captures ────────────────────────────────────
        drawSectionHeader(g, "BLACK", "TAKES", PAD, halfH + 12);
        drawCapturedPieces(g, capturedByBlack, PAD, halfH + 38, colW, halfH - 38 - 4);
 
        g.dispose();
    }
 
    // ── Private helpers ───────────────────────────────────────────────────────
 
    private void drawSectionHeader(Graphics2D g, String line1, String line2,
                                   int x, int baseY) {
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(LABEL);
        g.drawString(line1, x, baseY);
 
        g.setColor(SUB);
        g.drawString(line2, x, baseY + 13);
    }
 
    private void drawCapturedPieces(Graphics2D g, List<Piece> pieces,
                                    int startX, int startY,
                                    int availW, int availH) {
        int x = startX;
        int y = startY;
 
        for (Piece p : pieces) {
            // Stop if we run out of vertical space in this half
            if (y + PIECE_SIZE > startY + availH) break;
 
            sprites.draw(g, p, x, y, PIECE_SIZE);
            x += PIECE_SIZE + 2;
 
            // Wrap to next row when we run out of horizontal space
            if (x + PIECE_SIZE > startX + availW) {
                x = startX;
                y += PIECE_SIZE + 2;
            }
        }
    }
}
 























