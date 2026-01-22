import cli.LibraryCLI;
import gui.LibraryGUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Library Management System ===");
        System.out.println("Choose interface:");
        System.out.println("1. Command Line Interface (CLI)");
        System.out.println("2. Graphical User Interface (GUI)");
        System.out.print("Enter choice (1 or 2): ");
        
        try {
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            int choice = scanner.nextInt();
            
            if (choice == 1) {
                // Run CLI version
                LibraryCLI cli = new LibraryCLI();
                cli.start();
            } else if (choice == 2) {
                // Run GUI version
                SwingUtilities.invokeLater(() -> {
                    LibraryGUI gui = new LibraryGUI();
                    gui.setVisible(true);
                });
            } else {
                System.out.println("Invalid choice. Running CLI by default.");
                LibraryCLI cli = new LibraryCLI();
                cli.start();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("Starting CLI version...");
            LibraryCLI cli = new LibraryCLI();
            cli.start();
        }
    }
}