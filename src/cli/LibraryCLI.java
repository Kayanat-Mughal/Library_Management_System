package cli;

import model.*;
import exceptions.*;
import filehandler.*;
import java.util.*;

public class LibraryCLI {
    private Library library;
    private Scanner scanner;
    private BookFileHandler bookFileHandler;
    private MemberFileHandler memberFileHandler;
    
    public LibraryCLI() {
        library = new Library("Central Library");
        scanner = new Scanner(System.in);
        bookFileHandler = new BookFileHandler();
        memberFileHandler = new MemberFileHandler();
        loadInitialData();
    }
    
    private void loadInitialData() {
        // Load books
        List<Book> books = bookFileHandler.loadFromTextFile("data/books.txt");
        for (Book book : books) {
            library.addBook(book);
        }
        
        // Load members
        List<Member> members = memberFileHandler.loadFromFile("data/members.dat");
        for (Member member : members) {
            library.addMember(member);
        }
        
        // Add a default librarian
        if (library.getLibrarians().isEmpty()) {
            Librarian librarian = new Librarian("LIB001", "Admin", "admin@library.com", "1234567890", 50000);
            library.addLibrarian(librarian);
        }
    }
    
    private void saveData() {
        bookFileHandler.saveToTextFile(new ArrayList<>(library.getBooks().values()), "data/books.txt");
        memberFileHandler.saveToFile(new ArrayList<>(library.getMembers().values()), "data/members.dat");
    }
    
    public void start() {
        System.out.println("=== Welcome to Library Management System ===");
        
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            try {
                switch (choice) {
                    case 1 -> manageBooks();
                    case 2 -> manageMembers();
                    case 3 -> manageTransactions();
                    case 4 -> searchBooks();
                    case 5 -> generateReports();
                    case 6 -> {
                        saveData();
                        System.out.println("Data saved. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void displayMainMenu() {
        System.out.println("\n===== MAIN MENU =====");
        System.out.println("1. Manage Books");
        System.out.println("2. Manage Members");
        System.out.println("3. Manage Transactions");
        System.out.println("4. Search Books");
        System.out.println("5. Reports");
        System.out.println("6. Exit");
        System.out.println("=====================");
    }
    
    private void manageBooks() {
        System.out.println("\n===== BOOK MANAGEMENT =====");
        System.out.println("1. Add Book");
        System.out.println("2. Remove Book");
        System.out.println("3. View All Books");
        System.out.println("4. View Book Details");
        System.out.println("5. Back to Main Menu");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1 -> addBook();
            case 2 -> removeBook();
            case 3 -> viewAllBooks();
            case 4 -> viewBookDetails();
            case 5 -> { return; }
            default -> System.out.println("Invalid choice");
        }
    }
    
    private void addBook() {
        System.out.println("\n--- Add New Book ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();
        System.out.print("Enter Genre: ");
        String genre = scanner.nextLine();
        int year = getIntInput("Enter Year: ");
        int copies = getIntInput("Enter Number of Copies: ");
        
        try {
            Book book = new Book(isbn, title, author, genre, year, copies);
            library.addBook(book);
            System.out.println("Book added successfully!");
        } catch (Exception e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }
    
    private void removeBook() {
        System.out.print("\nEnter ISBN of book to remove: ");
        String isbn = scanner.nextLine();
        
        try {
            library.removeBook(isbn);
            System.out.println("Book removed successfully!");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void viewAllBooks() {
        System.out.println("\n--- All Books ---");
        Collection<Book> books = library.getBooks().values();
        
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        
        int i = 1;
        for (Book book : books) {
            System.out.println(i++ + ". " + book);
        }
    }
    
    private void viewBookDetails() {
        System.out.print("\nEnter ISBN: ");
        String isbn = scanner.nextLine();
        
        try {
            Book book = library.findBook(isbn);
            System.out.println("\nBook Details:");
            System.out.println("ISBN: " + book.getIsbn());
            System.out.println("Title: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Genre: " + book.getGenre());
            System.out.println("Year: " + book.getYear());
            System.out.println("Copies: " + book.getAvailableCopies() + "/" + book.getTotalCopies());
            System.out.println("Available: " + (book.isAvailable() ? "Yes" : "No"));
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void manageMembers() {
        System.out.println("\n===== MEMBER MANAGEMENT =====");
        System.out.println("1. Add Member");
        System.out.println("2. Remove Member");
        System.out.println("3. View All Members");
        System.out.println("4. View Member Details");
        System.out.println("5. Back to Main Menu");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1 -> addMember();
            case 2 -> removeMember();
            case 3 -> viewAllMembers();
            case 4 -> viewMemberDetails();
            case 5 -> { return; }
            default -> System.out.println("Invalid choice");
        }
    }
    
    private void addMember() {
        System.out.println("\n--- Add New Member ---");
        System.out.println("1. Regular Member");
        System.out.println("2. Librarian");
        
        int type = getIntInput("Enter type: ");
        System.out.print("Enter ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();
        
        try {
            if (type == 1) {
                Member member = new Member(id, name, email, phone);
                library.addMember(member);
                System.out.println("Member added successfully!");
            } else if (type == 2) {
                double salary = getDoubleInput("Enter Salary: ");
                Librarian librarian = new Librarian(id, name, email, phone, salary);
                library.addLibrarian(librarian);
                System.out.println("Librarian added successfully!");
            } else {
                System.out.println("Invalid member type");
            }
        } catch (Exception e) {
            System.out.println("Error adding member: " + e.getMessage());
        }
    }
    
    private void removeMember() {
        System.out.print("\nEnter Member ID to remove: ");
        String memberId = scanner.nextLine();
        
        try {
            library.removeMember(memberId);
            System.out.println("Member removed successfully!");
        } catch (MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void viewAllMembers() {
        System.out.println("\n--- All Members ---");
        Collection<Member> members = library.getMembers().values();
        
        if (members.isEmpty()) {
            System.out.println("No members available.");
            return;
        }
        
        int i = 1;
        for (Member member : members) {
            System.out.println(i++ + ". " + member);
        }
    }
    
    private void viewMemberDetails() {
        System.out.print("\nEnter Member ID: ");
        String memberId = scanner.nextLine();
        
        try {
            Member member = library.findMember(memberId);
            System.out.println("\nMember Details:");
            System.out.println("ID: " + member.getMemberId());
            System.out.println("Name: " + member.getName());
            System.out.println("Email: " + member.getEmail());
            System.out.println("Phone: " + member.getPhone());
            System.out.println("Borrowed Books: " + member.getCurrentBorrowedCount() + "/" + member.getMaxBorrowLimit());
            
            if (!member.getBorrowedBooks().isEmpty()) {
                System.out.println("\nCurrently Borrowed Books:");
                for (Book book : member.getBorrowedBooks()) {
                    System.out.println("  - " + book.getTitle());
                }
            }
            
            if (member instanceof Librarian librarian) {
                System.out.println("Role: Librarian");
                System.out.println("Salary: $" + librarian.getSalary());
            }
        } catch (MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void manageTransactions() {
        System.out.println("\n===== TRANSACTION MANAGEMENT =====");
        System.out.println("1. Borrow Book");
        System.out.println("2. Return Book");
        System.out.println("3. View All Transactions");
        System.out.println("4. View Member Transactions");
        System.out.println("5. Back to Main Menu");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1 -> borrowBook();
            case 2 -> returnBook();
            case 3 -> viewAllTransactions();
            case 4 -> viewMemberTransactions();
            case 5 -> { return; }
            default -> System.out.println("Invalid choice");
        }
    }
    
    private void borrowBook() {
        System.out.println("\n--- Borrow Book ---");
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Book ISBN: ");
        String isbn = scanner.nextLine();
        
        try {
            Transaction transaction = library.borrowBook(memberId, isbn);
            System.out.println("Book borrowed successfully!");
            System.out.println("Transaction ID: " + transaction.getTransactionId());
            System.out.println("Due Date: " + transaction.getDueDate());
        } catch (MemberNotFoundException | BookNotFoundException | BookNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void returnBook() {
        System.out.println("\n--- Return Book ---");
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Book ISBN: ");
        String isbn = scanner.nextLine();
        
        try {
            library.returnBook(memberId, isbn);
            System.out.println("Book returned successfully!");
        } catch (MemberNotFoundException | BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void viewAllTransactions() {
        System.out.println("\n--- All Transactions ---");
        List<Transaction> transactions = library.getTransactions();
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }
        
        for (Transaction t : transactions) {
            System.out.println("--------------------------------");
            System.out.println(t);
        }
    }
    
    private void viewMemberTransactions() {
        System.out.print("\nEnter Member ID: ");
        String memberId = scanner.nextLine();
        
        List<Transaction> transactions = library.getMemberTransactions(memberId);
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions for this member.");
            return;
        }
        
        System.out.println("\n--- Transactions for Member ID: " + memberId + " ---");
        for (Transaction t : transactions) {
            System.out.println("--------------------------------");
            System.out.println(t);
        }
    }
    
    private void searchBooks() {
        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine();
        
        List<Book> results = library.searchBooks(keyword);
        
        if (results.isEmpty()) {
            System.out.println("No books found matching: " + keyword);
            return;
        }
        
        System.out.println("\n--- Search Results ---");
        for (Book book : results) {
            System.out.println(book);
        }
    }
    
    private void generateReports() {
        System.out.println("\n===== REPORTS =====");
        System.out.println("1. Book Inventory Report");
        System.out.println("2. Member Report");
        System.out.println("3. Transaction Report");
        System.out.println("4. Overdue Books Report");
        
        int choice = getIntInput("Enter choice: ");
        
        switch (choice) {
            case 1 -> generateBookReport();
            case 2 -> generateMemberReport();
            case 3 -> generateTransactionReport();
            case 4 -> generateOverdueReport();
            default -> System.out.println("Invalid choice");
        }
    }
    
    private void generateBookReport() {
        System.out.println("\n--- Book Inventory Report ---");
        Collection<Book> books = library.getBooks().values();
        int totalBooks = 0;
        int availableBooks = 0;
        
        for (Book book : books) {
            totalBooks += book.getTotalCopies();
            availableBooks += book.getAvailableCopies();
            System.out.println(book);
        }
        
        System.out.println("\nSummary:");
        System.out.println("Total Books in Catalog: " + books.size());
        System.out.println("Total Copies: " + totalBooks);
        System.out.println("Available Copies: " + availableBooks);
        System.out.println("Borrowed Copies: " + (totalBooks - availableBooks));
    }
    
    private void generateMemberReport() {
        System.out.println("\n--- Member Report ---");
        Collection<Member> members = library.getMembers().values();
        
        System.out.println("Total Members: " + members.size());
        System.out.println("Librarians: " + library.getLibrarians().size());
        
        for (Member member : members) {
            System.out.println("--------------------------------");
            System.out.println(member);
        }
    }
    
    private void generateTransactionReport() {
        System.out.println("\n--- Transaction Report ---");
        List<Transaction> transactions = library.getTransactions();
        int totalTransactions = transactions.size();
        int completedTransactions = 0;
        double totalFines = 0;
        
        for (Transaction t : transactions) {
            if (t.isReturned()) {
                completedTransactions++;
                totalFines += t.getFineAmount();
            }
        }
        
        System.out.println("Total Transactions: " + totalTransactions);
        System.out.println("Completed Transactions: " + completedTransactions);
        System.out.println("Pending Transactions: " + (totalTransactions - completedTransactions));
        System.out.println("Total Fines Collected: $" + totalFines);
    }
    
    private void generateOverdueReport() {
        System.out.println("\n--- Overdue Books Report ---");
        List<Transaction> transactions = library.getTransactions();
        boolean foundOverdue = false;
        
        for (Transaction t : transactions) {
            if (t.isOverdue()) {
                foundOverdue = true;
                System.out.println("--------------------------------");
                System.out.println("Book: " + t.getBook().getTitle());
                System.out.println("Member: " + t.getMember().getName());
                System.out.println("Due Date: " + t.getDueDate());
                System.out.println("Days Overdue: " + 
                    (java.time.LocalDate.now().toEpochDay() - t.getDueDate().toEpochDay()));
            }
        }
        
        if (!foundOverdue) {
            System.out.println("No overdue books!");
        }
    }
    
    // Helper methods
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    
    private double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}