/**
 * ChessRules.java
 * Validates moves by delegating to Piece.isValidMove, which contains
 * the piece-specific logic originally written in models/Piece.java.
 *
 * This replaces the placeholder "every move is legal" stub from the demo.
 */
public class ChessRules {
 
    
    public boolean isLegalMove(Piece[][] board,
                               int fromR, int fromC,
                               int toR,   int toC) {
 
        if (fromR == toR && fromC == toC) return false;
 
        Piece mover = board[fromR][fromC];
        if (mover == null) return false;
 
        Piece target = board[toR][toC];
        if (target != null && target.getColor() == mover.getColor()) return false;
 
        return mover.isValidMove(toR, toC, board);
    }
}


