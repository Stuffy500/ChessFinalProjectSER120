import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
 
/**
 * ChessDemo.java
 *
 * Launches the chess GUI.  Layout:
 *   CENTER  → ChessBoardPanel  (8×8 board, coordinate labels, legal-move hints)
 *   EAST    → CapturedPiecesPanel  (sidebar showing each side's captures)
 *   SOUTH   → StatusPanel  (whose turn + illegal-move / game-over messages)
 *
 * A "NEW GAME" button lives in the SOUTH panel alongside the status bar so
 * the player can reset at any time without restarting the program.
 *
 * All PDF requirements addressed here:
 *   ✔  GUI chess game built on top of Project 2 Piece logic
 *   ✔  Sidebar for captured pieces (one panel, split top/bottom by side)
 *   ✔  Illegal-move feedback in red on the status bar
 *   ✔  New Game reset button
 */
public class ChessDemo {
 
    // Palette shared with the other panels
    private static final Color BG_COLOR  = new Color(0x0C0C14);
    private static final Color BTN_BG    = new Color(0x8B5A2B);
    private static final Color BTN_FG    = new Color(0xF5E6C8);
 
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
 
            JFrame frame = new JFrame("SER 120 Chess — Final Project");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setLayout(new BorderLayout());
 
            // ── Build panels ──────────────────────────────────────────────────
            StatusPanel         sp    = new StatusPanel();
            CapturedPiecesPanel cp    = new CapturedPiecesPanel();
            ChessBoardPanel     board = new ChessBoardPanel(sp, cp);
 
            // ── South bar: status label + New Game button ─────────────────────
            JPanel southBar = new JPanel(new BorderLayout());
            southBar.setBackground(BG_COLOR);
            southBar.setPreferredSize(new Dimension(0, 36));
 
            JButton newGame = new JButton("NEW GAME");
            newGame.setFont(new Font("Monospaced", Font.BOLD, 11));
            newGame.setBackground(BTN_BG);
            newGame.setForeground(BTN_FG);
            newGame.setFocusPainted(false);
            newGame.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            newGame.addActionListener(e -> {
                board.resetGame();
                cp.reset();
                sp.reset();
            });
 
            southBar.add(sp,      BorderLayout.CENTER);
            southBar.add(newGame, BorderLayout.EAST);
 
            // ── Assemble frame ────────────────────────────────────────────────
            frame.add(board,    BorderLayout.CENTER);
            frame.add(cp,       BorderLayout.EAST);
            frame.add(southBar, BorderLayout.SOUTH);
 
            frame.pack();
            frame.setLocationRelativeTo(null);   // centre on screen
            frame.setVisible(true);
        });
    }
}
