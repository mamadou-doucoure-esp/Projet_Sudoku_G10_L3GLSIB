import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class SudokuGrid {
    private int[][] grid; // Grille 9x9 du Sudoku

    // Constructeur : initialise une grille vide (remplie de zéros)
    public SudokuGrid() {
        grid = new int[9][9];
    }

    /**
     * Charge la grille depuis un fichier texte.
     * Le fichier doit contenir exactement 9 lignes de 9 chiffres (séparés par des espaces).
     * @param filename Nom du fichier à charger
     * @throws IOException En cas d'erreur de lecture ou de format incorrect
     */
    public void loadFromFile(String filename) throws IOException {
        File file = new File(filename);

        // Vérification de l'existence du fichier
        if (!file.exists()) {
            throw new IOException("Fichier introuvable : " + filename);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int row = 0;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // ignorer les lignes vides

                if (row >= 9) {
                    throw new IOException("Format invalide : le fichier contient plus de 9 lignes.");
                }

                String[] values = line.split("\\s+");

                if (values.length != 9) {
                    throw new IOException(
                        "Format invalide à la ligne " + (row + 1) +
                        " : " + values.length + " valeurs trouvées, 9 attendues."
                    );
                }

                for (int col = 0; col < 9; col++) {
                    // Correction : NumberFormatException catchée ici
                    try {
                        int num = Integer.parseInt(values[col]);
                        if (num < 0 || num > 9) {
                            throw new IOException(
                                "Valeur invalide '" + values[col] +
                                "' en ligne " + (row + 1) + ", colonne " + (col + 1) +
                                ". Doit être entre 0 et 9."
                            );
                        }
                        grid[row][col] = num;
                    } catch (NumberFormatException e) {
                        throw new IOException(
                            "Caractère non numérique '" + values[col] +
                            "' en ligne " + (row + 1) + ", colonne " + (col + 1)
                        );
                    }
                }
                row++;
            }

            if (row != 9) {
                throw new IOException(
                    "Format invalide : " + row + " lignes trouvées, 9 attendues."
                );
            }
        }

        // Validation de la cohérence de la grille initiale
        validateGrid();
    }

    /**
     * Permet à l'utilisateur de saisir la grille manuellement avec validation des entrées.
     * @param scanner Scanner pour la saisie utilisateur
     */
    public void loadFromUserInput(Scanner scanner) throws IOException {
        System.out.println("Entrez les 9 lignes de la grille (valeurs séparées par des espaces, 0 = case vide) :");

        for (int row = 0; row < 9; row++) {
            boolean validInput = false;
            while (!validInput) {
                System.out.print("Ligne " + (row + 1) + " : ");
                String line = scanner.nextLine().trim();
                String[] values = line.split("\\s+");

                if (values.length != 9) {
                    System.out.println("Erreur : Chaque ligne doit contenir exactement 9 chiffres.");
                    continue;
                }

                try {
                    for (int col = 0; col < 9; col++) {
                        int num = Integer.parseInt(values[col]);
                        if (num < 0 || num > 9) {
                            throw new NumberFormatException();
                        }
                        grid[row][col] = num;
                    }
                    validInput = true;
                } catch (NumberFormatException e) {
                    System.out.println("Erreur : Veuillez entrer uniquement des chiffres entre 0 et 9.");
                }
            }
        }

        // Validation de la cohérence de la grille initiale
        validateGrid();
    }

    /**
     * Vérifie qu'il n'y a pas de doublons dans les cases déjà remplies.
     * @throws IOException si la grille est incohérente
     */
    private void validateGrid() throws IOException {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int val = grid[row][col];
                if (val != 0) {
                    // On retire temporairement la valeur pour tester
                    grid[row][col] = 0;
                    if (!isPlacementValid(row, col, val)) {
                        grid[row][col] = val; // on remet avant de lancer l'erreur
                        throw new IOException(
                            "Grille invalide : doublon détecté pour la valeur " + val +
                            " en ligne " + (row + 1) + ", colonne " + (col + 1)
                        );
                    }
                    grid[row][col] = val; // on remet
                }
            }
        }
    }

    /**
     * Vérifie si placer 'num' en (row, col) respecte les règles du Sudoku.
     * Utilisé à la fois par validateGrid() et SudokuSolver.
     */
    public boolean isPlacementValid(int row, int col, int num) {
        // Vérification ligne
        for (int c = 0; c < 9; c++) {
            if (grid[row][c] == num) return false;
        }
        // Vérification colonne
        for (int r = 0; r < 9; r++) {
            if (grid[r][col] == num) return false;
        }
        // Vérification sous-grille 3x3
        int startRow = row - row % 3;
        int startCol = col - col % 3;
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (grid[r][c] == num) return false;
            }
        }
        return true;
    }

    /**
     * Affiche la grille avec des caractères de dessin de boîte (box-drawing characters).
     * Cases vides affichées comme des espaces (0 masqué).
     */
    public void display() {
        // Ligne du haut
        System.out.println("╔═══╤═══╤═══╦═══╤═══╤═══╦═══╤═══╤═══╗");

        for (int row = 0; row < 9; row++) {
            StringBuilder sb = new StringBuilder();
            sb.append("║");
            for (int col = 0; col < 9; col++) {
                // Affiche espace si case vide, sinon le chiffre
                String val = (grid[row][col] == 0) ? " " : String.valueOf(grid[row][col]);
                sb.append(" ").append(val).append(" ");

                if ((col + 1) % 3 == 0) {
                    sb.append("║"); // séparateur épais entre les blocs
                } else {
                    sb.append("│"); // séparateur fin entre les cellules
                }
            }
            System.out.println(sb.toString());

            // Séparateurs après chaque ligne (sauf la dernière)
            if (row < 8) {
                if ((row + 1) % 3 == 0) {
                    // Séparateur épais entre les blocs 3x3
                    System.out.println("╠═══╪═══╪═══╬═══╪═══╪═══╬═══╪═══╪═══╣");
                } else {
                    // Séparateur fin entre les lignes
                    System.out.println("╟───┼───┼───╫───┼───┼───╫───┼───┼───╢");
                }
            }
        }

        // Ligne du bas
        System.out.println("╚═══╧═══╧═══╩═══╧═══╧═══╩═══╧═══╧═══╝");
    }

    // Getters et Setters
    public int getCell(int row, int col) {
        return grid[row][col];
    }

    public void setCell(int row, int col, int value) {
        grid[row][col] = value;
    }
}