public class SudokuSolver {
    private int iterations = 0; // Compteur d'appels récursifs

    /**
     * Résout la grille par backtracking.
     * @param grid La grille à résoudre (modifiée en place)
     * @return true si une solution a été trouvée, false sinon
     */
    public boolean solve(SudokuGrid grid) {
        int[] emptyCell = findEmptyCell(grid);

        // Plus aucune case vide → grille complète, solution trouvée
        if (emptyCell == null) return true;

        int row = emptyCell[0];
        int col = emptyCell[1];

        // On essaie chaque chiffre de 1 à 9
        for (int num = 1; num <= 9; num++) {
            if (grid.isPlacementValid(row, col, num)) {
                grid.setCell(row, col, num); // on place le chiffre
                iterations++;

                if (solve(grid)) return true; // solution trouvée en profondeur

                // Sinon, backtracking : on efface et on essaie le suivant
                grid.setCell(row, col, 0);
            }
        }

        // Aucun chiffre ne fonctionne → on remonte
        return false;
    }

    /**
     * Trouve la prochaine case vide (valeur 0) dans la grille.
     * @return tableau [row, col] ou null si aucune case vide
     */
    private int[] findEmptyCell(SudokuGrid grid) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid.getCell(row, col) == 0) {
                    return new int[]{row, col};
                }
            }
        }
        return null;
    }

    /**
     * Retourne le nombre d'itérations effectuées pendant la résolution.
     */
    public int getIterations() {
        return iterations;
    }
}