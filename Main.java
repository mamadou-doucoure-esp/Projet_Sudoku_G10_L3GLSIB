import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SudokuGrid grid = new SudokuGrid();

        try (Scanner scanner = new Scanner(System.in)) {

            // Chargement de la grille
            if (args.length > 0) {
                System.out.println("Chargement depuis le fichier : " + args[0]);
                grid.loadFromFile(args[0]);
            } else {
                grid.loadFromUserInput(scanner);
            }

            // Affichage de la grille initiale
            System.out.println("\n=== Grille initiale ===");
            grid.display();

            // Résolution
            SudokuSolver solver = new SudokuSolver();
            System.out.println("\nRésolution en cours...");

            if (solver.solve(grid)) {
                System.out.println("\n=== Grille résolue (" + solver.getIterations() + " itérations) ===");
                grid.display();
            } else {
                System.out.println("\nAucune solution trouvée pour cette grille.");
            }

        } catch (IOException e) {
            System.err.println("\n[ERREUR] " + e.getMessage());
            System.exit(1);
        }
    }
}