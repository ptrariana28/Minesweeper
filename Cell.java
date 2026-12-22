
package Minesweeper;

/**
 *
 * @author ariana
 */
public class Cell {
    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private int adjacentMines;
    private int row; 
    private int col; 

    public Cell(int row, int col) { // Konstruktor bisa menerima koordinat jika diinginkan
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.adjacentMines = 0;
        this.row = row;
        this.col = col;
    }

    

    // Getters
    public boolean isMine() {
        return isMine;
    }

    public boolean isRevealed() {
        return isRevealed;
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public int getAdjacentMines() {
        return adjacentMines;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // Setters
    public void setMine(boolean mine) {
        isMine = mine;
    }

    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }

    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
    }

    public void setAdjacentMines(int count) {
        adjacentMines = count;
    }

    // Opsional: toString untuk debugging mudah via konsol
    @Override
    public String toString() {
        if (isFlagged) {
            return "F";
        }
        if (!isRevealed) {
            return "."; // Hidden
        }
        if (isMine) {
            return "*"; // Mine
        }
        if (adjacentMines > 0) {
            return String.valueOf(adjacentMines);
        }
        return " "; // Empty revealed cell
    }
}
