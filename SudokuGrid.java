import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class SudokuGrid {

    // Grille 9x9
    private int[][] grid = new int[9][9];

    // Constructeur
    public SudokuGrid() {
    }

    // 🔷 Charger depuis un fichier
    public void loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);

        if (!file.exists()) {
            throw new IOException("Fichier introuvable : " + filePath);
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        int row = 0;

        while ((line = reader.readLine()) != null) {
            line = line.trim();

            if (!line.isEmpty()) {

                if (row >= 9) {
                    throw new IOException("Le fichier contient plus de 9 lignes.");
                }

                String[] values = line.split("\\s+");

                if (values.length != 9) {
                    throw new IOException("Ligne " + (row + 1) + " invalide : 9 valeurs attendues.");
                }

                for (int col = 0; col < 9; col++) {
                    try {
                        int value = Integer.parseInt(values[col]);

                        if (value < 0 || value > 9) {
                            throw new IOException("Valeur invalide à la ligne " + (row + 1) + ", colonne " + (col + 1));
                        }

                        grid[row][col] = value;

                    } catch (NumberFormatException e) {
                        throw new IOException("Caractère non valide à la ligne " + (row + 1) + ", colonne " + (col + 1));
                    }
                }

                row++;
            }
        }

        reader.close();

        if (row != 9) {
            throw new IOException("Le fichier doit contenir exactement 9 lignes.");
        }

        validateGrid();
    }

    
    public void loadFromUserInput(Scanner scanner) throws IOException {
        System.out.println("Entrez les 9 lignes (0 = case vide)");

        for (int row = 0; row < 9; row++) {
            boolean valid = false;

            while (!valid) {
                System.out.print("Ligne " + (row + 1) + " : ");
                String input = scanner.nextLine().trim();
                String[] values = input.split("\\s+");

                if (values.length != 9) {
                    System.out.println("Erreur : 9 valeurs nécessaires.");
                    continue;
                }

                try {
                    for (int col = 0; col < 9; col++) {
                        int value = Integer.parseInt(values[col]);

                        if (value < 0 || value > 9) {
                            throw new NumberFormatException();
                        }

                        grid[row][col] = value;
                    }

                    valid = true;

                } catch (NumberFormatException e) {
                    System.out.println("Erreur : entrez uniquement des chiffres entre 0 et 9.");
                }
            }
        }

        validateGrid();
    }

    
    private void validateGrid() throws IOException {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {

                int value = grid[row][col];

                if (value != 0) {
                    grid[row][col] = 0;

                    if (!isPlacementValid(row, col, value)) {
                        grid[row][col] = value;

                        throw new IOException("Erreur : doublon détecté pour " + value +
                                " à la ligne " + (row + 1) +
                                ", colonne " + (col + 1));
                    }

                    grid[row][col] = value;
                }
            }
        }
    }

   
    public boolean isPlacementValid(int row, int col, int value) {

        // Vérifier la ligne
        for (int i = 0; i < 9; i++) {
            if (i != col && grid[row][i] == value) {
                return false;
            }
        }

        for (int i = 0; i < 9; i++) {
            if (i != row && grid[i][col] == value) {
                return false;
            }
        }

        int startRow = row - row % 3;
        int startCol = col - col % 3;

        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                if ((i != row || j != col) && grid[i][j] == value) {
                    return false;
                }
            }
        }

        return true;
    }

    
    public void display() {
        System.out.println("+---+---+---+---+---+---+---+---+---+");

        for (int row = 0; row < 9; row++) {
            System.out.print("|");

            for (int col = 0; col < 9; col++) {
                String value = (grid[row][col] == 0) ? " " : String.valueOf(grid[row][col]);
                System.out.print(" " + value + " ");

                System.out.print("|");
            }

            System.out.println();
            System.out.println("+---+---+---+---+---+---+---+---+---+");
        }
    }

    public int getCell(int row, int col) {
        return grid[row][col];
    }

    public void setCell(int row, int col, int value) {
        grid[row][col] = value;
    }
}