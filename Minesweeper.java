package Minesweeper;

import java.util.List;
import java.util.ArrayList;
import java.util.Random;

public class Minesweeper {


        public enum Difficulty {
        
        EASY(9, 9, 10),
        MEDIUM(9, 9, 17),
        HARD(9, 9, 30);
        

        public final int rows;
        public final int cols;
        public final int mines; 

        Difficulty(int rows, int cols, int mines) {
            this.rows = rows;
            this.cols = cols;
            this.mines = mines;
        }
    }
    
    public GameState getGameState() {
        return this.currentGameState;
    }
    // Enum untuk Status Permainan
    public enum GameState {
        PLAYING,
        WIN,
        LOSE,
        NOT_STARTED
    }

    // Variabel instance untuk game
    private Board board; // Asumsi kelas Board.java sudah ada dan benar
    private GameState currentGameState;
    private Difficulty currentDifficultyConfig; // Menyimpan konfigurasi level saat ini
    private int flagsPlaced;
    private long startTimeMillis;
    public boolean firstClickMade; // Dibuat public agar GameFrame bisa cek (atau buat getter)
    private int revealedSafeCellsCount;
    private int totalSafeCells;

    // Konstruktor
  

    // Implementasi Metode (menggantikan yang stubbed)

    public Minesweeper() {
        this.currentGameState = GameState.NOT_STARTED; // Status awal game
        this.firstClickMade = false;
    }
    
    public void actionStartOrResetGame(Difficulty difficulty) {
        this.currentDifficultyConfig = difficulty; // Simpan konfigurasi yang dipakai
        this.board = new Board(difficulty.rows, difficulty.cols, difficulty.mines);
        this.currentGameState = GameState.PLAYING;
        this.flagsPlaced = 0;
        this.startTimeMillis = 0; // Timer dimulai pada klik pertama
        this.firstClickMade = false;
        this.revealedSafeCellsCount = 0;
        this.totalSafeCells = (difficulty.rows * difficulty.cols) - difficulty.mines;
        // System.out.println("Game started/reset: " + difficulty.name() + ", Mines: " + difficulty.mines);
    }



    public List<Cell> actionCellLeftClick(int r, int c) {
        List<Cell> affectedCells = new ArrayList<>();
        if (currentGameState != GameState.PLAYING || board == null) {
            return affectedCells;
        }

        Cell cell = board.getCell(r, c);
        if (cell == null || cell.isFlagged() || cell.isRevealed()) {
            return affectedCells;
        }

        if (!firstClickMade) {
            // Pastikan board sudah di-instance di actionStartOrResetGame
            board.placeMines(r, c, this.currentDifficultyConfig.mines); // Kirim jumlah bom juga
            startTimeMillis = System.currentTimeMillis();
            firstClickMade = true;
        }

        affectedCells = board.revealCell(r, c); // Asumsi revealCell di Board mengembalikan List<Cell>

        // Hitung ulang sel aman yang terbuka setelah klik
        int currentRevealed = 0;
        for (int rowIdx = 0; rowIdx < board.getRows(); rowIdx++) {
            for (int colIdx = 0; colIdx < board.getCols(); colIdx++) {
                Cell current = board.getCell(rowIdx, colIdx);
                if (current != null && current.isRevealed() && !current.isMine()) {
                    currentRevealed++;
                }
            }
        }
        revealedSafeCellsCount = currentRevealed;

        // Cek kondisi menang atau kalah
        boolean mineHitInAffected = false;
        for(Cell affected : affectedCells) {
            if(affected.isMine() && affected.isRevealed()) {
                mineHitInAffected = true;
                break;
            }
        }

        if (mineHitInAffected) {
            currentGameState = GameState.LOSE;
            board.revealAllMines();
            // Kumpulkan semua sel yang perlu diupdate (termasuk semua bom)
            // Untuk LOSE, affectedCells mungkin hanya sel bom yg diklik, kita perlu semua bom.
            List<Cell> allBombsAndRevealed = new ArrayList<>();
            for(int row=0; row < board.getRows(); row++){
                for(int col=0; col < board.getCols(); col++){
                    Cell cCell = board.getCell(row,col);
                    if(cCell.isMine() || cCell.isRevealed()){ //Tampilkan semua bom dan yg sudah terbuka
                         allBombsAndRevealed.add(cCell);
                    }
                }
            }
            return allBombsAndRevealed;

        } else if (revealedSafeCellsCount == totalSafeCells && totalSafeCells > 0) { // totalSafeCells > 0 untuk pastikan game sudah dimulai
            currentGameState = GameState.WIN;
            // Otomatis flag semua bom yang belum ter-flag (opsional)
            List<Cell> cellsToUpdateForWin = new ArrayList<>();
            for(int row=0; row < board.getRows(); row++){
                for(int col=0; col < board.getCols(); col++){
                    Cell cCell = board.getCell(row,col);
                    if(cCell.isRevealed() && !cCell.isMine()){
                        cellsToUpdateForWin.add(cCell);
                    } else if (cCell.isMine() && !cCell.isFlagged()){
                        cCell.setFlagged(true); // Auto-flag
                        flagsPlaced++;
                        cellsToUpdateForWin.add(cCell);
                    } else if (cCell.isMine() && cCell.isFlagged()){ // Sudah di flag dgn benar
                        cellsToUpdateForWin.add(cCell);
                    }
                }
            }
            return cellsToUpdateForWin;
        }
        return affectedCells;
    }

    public Cell actionCellRightClick(int r, int c) {
        if (currentGameState != GameState.PLAYING || board == null || !firstClickMade) {
            return null; // Tidak bisa flag sebelum klik pertama atau game selesai
        }

        Cell cell = board.getCell(r, c);
        if (cell != null && !cell.isRevealed()) {
            boolean flagStatusChanged = board.toggleFlag(r, c); // Asumsi toggleFlag di Board mengembalikan boolean
            if (flagStatusChanged) {
                if (cell.isFlagged()) {
                    flagsPlaced++;
                } else {
                    flagsPlaced--;
                }
                return cell; // Kembalikan sel yang berubah untuk update GUI
            }
        }
        return null;
    }

    public Cell getCell(int r, int c) {
        if (board == null) {
            return null;
        }
        return board.getCell(r, c);
    }

    public long getElapsedTimeSeconds() { // Mengembalikan long atau int
        if (currentGameState == GameState.PLAYING && firstClickMade) {
            return (System.currentTimeMillis() - startTimeMillis) / 1000;
        } else if (firstClickMade && (currentGameState == GameState.WIN || currentGameState == GameState.LOSE)) {
            // Jika game sudah selesai, kembalikan waktu saat selesai
            return (System.currentTimeMillis() - startTimeMillis) / 1000; // Ini akan terus bertambah jika tidak dihentikan
                                                                         // Sebaiknya simpan finalElapsedTime saat game over.
                                                                         // Untuk GUI timer, GameFrame akan stop timer-nya.
        }
        return 0;
    }

    public int getFlagsRemaining() { // Mengembalikan int
        if (board == null || currentDifficultyConfig == null) return 0;
        return currentDifficultyConfig.mines - flagsPlaced;
    }

    public int getRows() {
        return board != null ? board.getRows() : 0;
    }

    public int getCols() {
        return board != null ? board.getCols() : 0;
    }
    
    
    
}
