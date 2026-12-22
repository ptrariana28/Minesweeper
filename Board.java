package Minesweeper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Tidak perlu import Cell jika Cell.java ada di package Minesweeper

public class Board { // Pastikan nama kelas adalah Board jika nama file Board.java
    private int rows;
    private int cols;
    private int numMinesActual; // Jumlah bom yang sebenarnya akan ditempatkan
    private Cell[][] grid;
    private boolean minesPlaced;

    // Konstruktor yang akan dipanggil dari Minesweeper.java
    public Board(int rows, int cols, int numMinesConfig) {
        this.rows = rows;
        this.cols = cols;
        // Pastikan jumlah bom tidak melebihi jumlah sel yang aman untuk klik pertama
        if (numMinesConfig >= rows * cols) {
            this.numMinesActual = rows * cols - 1; // Sisakan minimal 1 sel aman
            System.err.println("Peringatan: Jumlah bom dikurangi menjadi " + this.numMinesActual +
                               " karena melebihi kapasitas papan.");
        } else {
            this.numMinesActual = numMinesConfig;
        }

        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                this.grid[r][c] = new Cell(r, c);
            }
        }
        this.minesPlaced = false; // Bom belum ditempatkan sampai klik pertama
    }

    // Metode untuk menempatkan bom, dipanggil setelah klik pertama dari Minesweeper.java
    public void placeMines(int firstClickR, int firstClickC, int numMinesToPlace) {
        if (minesPlaced) return;

        // Gunakan numMinesActual yang sudah divalidasi
        if (numMinesToPlace != this.numMinesActual) {
             // Jika ada perbedaan, gunakan yang sudah divalidasi di konstruktor
             System.err.println("Menggunakan numMinesActual: " + this.numMinesActual + " bukan " + numMinesToPlace);
        }

        Random random = new Random();
        int minesCurrentlyPlaced = 0;
        while (minesCurrentlyPlaced < this.numMinesActual) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);

            // Pastikan sel yang dipilih bukan sel klik pertama dan belum ada bom
            if (!(r == firstClickR && c == firstClickC) && !grid[r][c].isMine()) {
                // Area aman 3x3 di sekitar klik pertama (opsional, tapi bagus untuk UX)
                boolean isNearFirstClick = Math.abs(r - firstClickR) <= 1 && Math.abs(c - firstClickC) <= 1;
                if (!isNearFirstClick) { // Hanya tempatkan jika tidak terlalu dekat dengan klik pertama
                    grid[r][c].setMine(true);
                    minesCurrentlyPlaced++;
                } else if ((rows * cols - 9) <= this.numMinesActual) {
                    // Jika jumlah bom sangat banyak sehingga area aman 3x3 tidak mungkin,
                    // maka tempatkan bom di mana saja asal bukan firstClickR, firstClickC
                    if (!(r == firstClickR && c == firstClickC)) {
                         grid[r][c].setMine(true);
                         minesCurrentlyPlaced++;
                    }
                }
            }
        }
        minesPlaced = true;
        calculateAllAdjacentMines(); // Hitung angka setelah bom ditempatkan
    }

    private void calculateAllAdjacentMines() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!grid[r][c].isMine()) {
                    grid[r][c].setAdjacentMines(countAdjacentMines(r, c));
                }
            }
        }
    }

    private int countAdjacentMines(int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {      // Delta baris
            for (int dc = -1; dc <= 1; dc++) {  // Delta kolom
                if (dr == 0 && dc == 0) {
                    continue; // Lewati sel itu sendiri
                }
                int nr = r + dr; // Koordinat tetangga
                int nc = c + dc;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc].isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    // Mengungkap sel, termasuk logika cascade untuk sel kosong
    public List<Cell> revealCell(int r, int c) {
        List<Cell> affectedCells = new ArrayList<>();
        Cell cell = getCell(r,c); // Gunakan getter internal untuk validasi batas

        if (cell == null || cell.isRevealed() || cell.isFlagged()) {
            return affectedCells; // Tidak ada aksi atau sel tidak valid
        }

        cell.setRevealed(true);
        affectedCells.add(cell);

        if (cell.isMine()) {
            return affectedCells; // Logika kalah ditangani di Minesweeper.java
        }

        // Cascade reveal untuk sel kosong (0 bom tetangga)
        if (cell.getAdjacentMines() == 0) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    int nr = r + dr;
                    int nc = c + dc;
                    // Periksa apakah tetangga valid dan belum terungkap/flag
                    Cell neighbor = getCell(nr, nc);
                    if (neighbor != null && !neighbor.isRevealed() && !neighbor.isFlagged()) {
                        // Hanya lakukan rekursi jika neighbor belum ada di affectedCells
                        // untuk menghindari infinite loop pada kasus yang sangat jarang (meskipun
                        // !isRevealed() biasanya sudah cukup).
                        // Cara aman: revealCell mengembalikan list sel yg statusnya *baru* berubah.
                        affectedCells.addAll(revealCell(nr, nc));
                    }
                }
            }
        }
        return affectedCells;
    }

    // Menampilkan semua bom (biasanya saat kalah)
    public void revealAllMines() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c].isMine()) {
                    grid[r][c].setRevealed(true); // Buka semua bom
                }
            }
        }
    }

    // Memasang atau melepas bendera
    public boolean toggleFlag(int r, int c) {
        Cell cell = getCell(r,c);
        if (cell != null && !cell.isRevealed()) { // Tidak bisa flag sel yang sudah terbuka
            cell.setFlagged(!cell.isFlagged());
            return true; // Status bendera berubah
        }
        return false; // Tidak ada perubahan
    }

    // Getter untuk dimensi papan dan sel tertentu
    public int getRows() {
        return this.rows;
    }

    public int getCols() {
        return this.cols;
    }

    public Cell getCell(int r, int c) {
        if (r >= 0 && r < this.rows && c >= 0 && c < this.cols) {
            return grid[r][c];
        }
        return null; // Kembalikan null jika koordinat di luar batas
    }
}