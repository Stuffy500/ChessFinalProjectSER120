public class Piece {
 
    // ── Enums ────────────────────────────────────────────────────────────────
    public enum Color { WHITE, BLACK }
 
    public enum Type  { PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING }
 
    // ── Fields ───────────────────────────────────────────────────────────────
    private final Type  type;
    private final Color color;
    private int     row, col;
    private boolean hasMoved;
 
    // ── Constructors ─────────────────────────────────────────────────────────
    public Piece(Type type, Color color) {
        this.type     = type;
        this.color    = color;
        this.hasMoved = false;
    }
 
    public Piece(Type type, Color color, int row, int col) {
        this(type, color);
        this.row = row;
        this.col = col;
    }
 
    // ── Accessors ─────────────────────────────────────────────────────────────
    public Type    getType()    { return type;     }
    public Color   getColor()   { return color;    }
    public int     getRow()     { return row;      }
    public int     getCol()     { return col;      }
    public boolean hasMoved()   { return hasMoved; }
 
    /** Called after every legal move to update position and flag as moved. */
    public void setPosition(int row, int col) {
        this.row     = row;
        this.col     = col;
        this.hasMoved = true;
    }
 
    // ── Move Validation ───────────────────────────────────────────────────────
 
    /**
     * Returns true if moving this piece to (toRow, toCol) is geometrically legal
     * given the current board state.  Does NOT check for leaving own king in check.
     *
     * @param toRow  destination row  (0 = top, 7 = bottom)
     * @param toCol  destination col  (0 = left, 7 = right)
     * @param board  current 8×8 board state
     */
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        if (toRow == this.row && toCol == this.col) return false;
 
        int rowDiff = Math.abs(toRow - this.row);
        int colDiff = Math.abs(toCol - this.col);
 
        switch (type) {
            case PAWN:   return isValidPawnMove(toRow, toCol, board);
            case ROOK:   return isValidRookMove(toRow, toCol, board);
            case KNIGHT: return (rowDiff == 2 && colDiff == 1)
                             || (rowDiff == 1 && colDiff == 2);
            case BISHOP: return isValidBishopMove(toRow, toCol, board);
            case QUEEN:  return isValidRookMove(toRow, toCol, board)
                             || isValidBishopMove(toRow, toCol, board);
            case KING:   return rowDiff <= 1 && colDiff <= 1;
            default:     return false;
        }
    }
 
    // ── Private move helpers ──────────────────────────────────────────────────
 
    private boolean isValidPawnMove(int toRow, int toCol, Piece[][] board) {
        // White pieces sit at rows 6-7 and move UP → decreasing row index (-1)
        // Black pieces sit at rows 0-1 and move DOWN → increasing row index (+1)
        int dir = (color == Color.WHITE) ? -1 : 1;
 
        // One step forward (must be empty)
        if (toCol == this.col && toRow == this.row + dir) {
            return board[toRow][toCol] == null;
        }
 
        // Two steps forward from starting square (both squares must be empty)
        if (!hasMoved && toCol == this.col && toRow == this.row + (2 * dir)) {
            return board[this.row + dir][toCol] == null
                && board[toRow][toCol] == null;
        }
 
        // Diagonal capture (exactly one file over, must have enemy piece)
        if (Math.abs(toCol - this.col) == 1 && toRow == this.row + dir) {
            Piece target = board[toRow][toCol];
            return target != null && target.getColor() != this.color;
        }
 
        return false;
    }
 
    private boolean isValidRookMove(int toRow, int toCol, Piece[][] board) {
        // Must stay on the same rank or file
        if (toRow != this.row && toCol != this.col) return false;
        return isPathClear(toRow, toCol, board);
    }
 
    private boolean isValidBishopMove(int toRow, int toCol, Piece[][] board) {
        // Must move the same number of ranks and files
        if (Math.abs(toRow - this.row) != Math.abs(toCol - this.col)) return false;
        return isPathClear(toRow, toCol, board);
    }
 
    /** Returns true if every square between (row,col) and (toRow,toCol) is empty. */
    private boolean isPathClear(int toRow, int toCol, Piece[][] board) {
        int rs = Integer.compare(toRow, this.row);
        int cs = Integer.compare(toCol, this.col);
        int r  = this.row + rs;
        int c  = this.col + cs;
        while (r != toRow || c != toCol) {
            if (board[r][c] != null) return false;
            r += rs;
            c += cs;
        }
        return true;
    }
 
   
    @Override
    public String toString() {
        return color + " " + type + " at (" + row + "," + col + ")";
    }
}
