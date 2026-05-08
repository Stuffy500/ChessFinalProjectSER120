import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.Timer;
 
/**
 * StatusPanel.java
 *
 * Slim bar at the bottom of the window showing:
 *   LEFT  → whose turn it is (updates after every move)
 *   RIGHT → feedback messages:
 *             • RED  for illegal move attempts   (PDF requirement)
 *             • GOLD for game-state notices (e.g. check, game over)
 *
 * Messages auto-clear after 2.5 seconds using a Swing Timer.
 */
public class StatusPanel extends JPanel {
 
    private static final Color BG    = new Color(0x0C0C14);
    private static final Color GOLD  = new Color(0xE8C08C);
    private static final Color RED   = new Color(0xFF3860);
    private static final Color GREEN = new Color(0x50FA7B);
 
    private String turnText = "TURN: WHITE";
    private String msgText  = "";
    private Color  msgColor = GOLD;
 
    private final Timer clearTimer = new Timer(2500, e -> {
        msgText = "";
        repaint();
    });
 
    public StatusPanel() {
        setPreferredSize(new Dimension(0, 36));
        setBackground(BG);
        clearTimer.setRepeats(false);
    }
 
 
    /** Resets the status bar to the default "TURN: WHITE" state. */
    public void reset() {
        turnText = "TURN: WHITE";
        msgText  = "";
        clearTimer.stop();
        repaint();
    }
 
    /** Update the left-side "TURN: X" label. */
    public void setTurn(Piece.Color turn) {
        turnText = "TURN: " + turn.name();
        repaint();
    }
 
    /**
     * Show an illegal-move error in RED on the right side.
     * Clears automatically after 2.5 s.
     * (Satisfies the PDF requirement: "a way of telling the player a move is illegal")
     */
    public void showIllegalMove(String msg) {
        msgText  = "✗  " + msg;
        msgColor = RED;
        clearTimer.restart();
        repaint();
    }
 
    /** Show a neutral/positive message in GOLD on the right side. */
    public void showMessage(String msg) {
        msgText  = msg;
        msgColor = GOLD;
        clearTimer.restart();
        repaint();
    }
 
    /** Show a win/game-over message in GREEN (persists — no auto-clear). */
    public void showGameOver(String msg) {
        msgText  = "★  " + msg;
        msgColor = GREEN;
        clearTimer.stop();
        repaint();
    }
 
    
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
 
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
 
        // Left: whose turn
        g.setColor(GOLD);
        g.drawString(turnText, 12, 23);
 
        // Right: feedback message
        if (!msgText.isEmpty()) {
            g.setColor(msgColor);
            FontMetrics fm = g.getFontMetrics();
            int textW = fm.stringWidth(msgText);
            g.drawString(msgText, getWidth() - textW - 12, 23);
        }
 
        g.dispose();
    }
}
 
