package gui;

import model.*;
import exceptions.*;
import filehandler.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class LibraryGUI extends JFrame {
    private Library library;
    private BookFileHandler bookFileHandler;
    private MemberFileHandler memberFileHandler;
    
    // GUI Components
    private JTabbedPane tabbedPane;
    private JTextArea outputArea;
    
    // Panels
    private BookPanel bookPanel;
    private MemberPanel memberPanel;
    private TransactionPanel transactionPanel;
    
    public LibraryGUI() {
        library = new Library("Central Library");
        bookFileHandler = new BookFileHandler();
        memberFileHandler = new MemberFileHandler();
        
        initializeGUI();
        loadInitialData();
    }
    
    private void initializeGUI() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save Data");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        saveItem.addActionListener(e -> saveData());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        
        // Create main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Create output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(900, 150));
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Create panels
        bookPanel = new BookPanel(library, this);
        memberPanel = new MemberPanel(library, this);
        transactionPanel = new TransactionPanel(library, this);
        
        // Add panels to tabbed pane
        tabbedPane.addTab("Books", bookPanel);
        tabbedPane.addTab("Members", memberPanel);
        tabbedPane.addTab("Transactions", transactionPanel);
        tabbedPane.addTab("Reports", createReportsPanel());
        tabbedPane.addTab("Search", createSearchPanel());
        
        // Add components to main panel
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadInitialData() {
        // Load books from text file
        java.util.List<Book> books = bookFileHandler.loadFromTextFile("data/books.txt");
        for (Book book : books) {
            library.addBook(book);
        }
        
        // Load members from serialized file
        java.util.List<Member> members = memberFileHandler.loadFromFile("data/members.dat");
        for (Member member : members) {
            library.addMember(member);
        }
        
        // Add default librarian if none exists
        if (library.getLibrarians().isEmpty()) {
            Librarian librarian = new Librarian("LIB001", "Admin", "admin@library.com", "1234567890", 50000);
            library.addLibrarian(librarian);
        }
        
        appendOutput("System initialized with " + books.size() + " books and " + members.size() + " members.");
    }
    
    private void saveData() {
        bookFileHandler.saveToTextFile(new ArrayList<>(library.getBooks().values()), "data/books.txt");
        memberFileHandler.saveToFile(new ArrayList<>(library.getMembers().values()), "data/members.dat");
        appendOutput("Data saved successfully!");
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton bookReportBtn = new JButton("Generate Book Report");
        JButton memberReportBtn = new JButton("Generate Member Report");
        JButton transactionReportBtn = new JButton("Generate Transaction Report");
        JButton overdueReportBtn = new JButton("Generate Overdue Report");
        JButton clearOutputBtn = new JButton("Clear Output");
        
        bookReportBtn.addActionListener(e -> generateBookReport());
        memberReportBtn.addActionListener(e -> generateMemberReport());
        transactionReportBtn.addActionListener(e -> generateTransactionReport());
        overdueReportBtn.addActionListener(e -> generateOverdueReport());
        clearOutputBtn.addActionListener(e -> outputArea.setText(""));
        
        panel.add(bookReportBtn);
        panel.add(memberReportBtn);
        panel.add(transactionReportBtn);
        panel.add(overdueReportBtn);
        panel.add(clearOutputBtn);
        
        return panel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel searchLabel = new JLabel("Search:");
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search Books");
        
        JTextArea searchResults = new JTextArea();
        searchResults.setEditable(false);
        JScrollPane resultsScrollPane = new JScrollPane(searchResults);
        
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText();
            if (!keyword.isEmpty()) {
                java.util.List<Book> results = library.searchBooks(keyword);
                searchResults.setText("");
                if (results.isEmpty()) {
                    searchResults.append("No books found matching: " + keyword);
                } else {
                    searchResults.append("Found " + results.size() + " books:\n\n");
                    for (Book book : results) {
                        searchResults.append(book + "\n\n");
                    }
                }
            }
        });
        
        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchButton);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(resultsScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void generateBookReport() {
        StringBuilder report = new StringBuilder();
        Collection<Book> books = library.getBooks().values();
        int totalBooks = 0;
        int availableBooks = 0;
        
        report.append("=== BOOK INVENTORY REPORT ===\n\n");
        for (Book book : books) {
            totalBooks += book.getTotalCopies();
            availableBooks += book.getAvailableCopies();
            report.append(book).append("\n\n");
        }
        
        report.append("SUMMARY:\n");
        report.append("Total Books in Catalog: ").append(books.size()).append("\n");
        report.append("Total Copies: ").append(totalBooks).append("\n");
        report.append("Available Copies: ").append(availableBooks).append("\n");
        report.append("Borrowed Copies: ").append(totalBooks - availableBooks).append("\n");
        
        appendOutput(report.toString());
    }
    
    private void generateMemberReport() {
        StringBuilder report = new StringBuilder();
        Collection<Member> members = library.getMembers().values();
        
        report.append("=== MEMBER REPORT ===\n\n");
        report.append("Total Members: ").append(members.size()).append("\n");
        report.append("Librarians: ").append(library.getLibrarians().size()).append("\n\n");
        
        for (Member member : members) {
            report.append(member).append("\n\n");
        }
        
        appendOutput(report.toString());
    }
    
    private void generateTransactionReport() {
        StringBuilder report = new StringBuilder();
        java.util.List<Transaction> transactions = library.getTransactions();
        int totalTransactions = transactions.size();
        int completedTransactions = 0;
        double totalFines = 0;
        
        report.append("=== TRANSACTION REPORT ===\n\n");
        for (Transaction t : transactions) {
            report.append(t).append("\n\n");
            if (t.isReturned()) {
                completedTransactions++;
                totalFines += t.getFineAmount();
            }
        }
        
        report.append("SUMMARY:\n");
        report.append("Total Transactions: ").append(totalTransactions).append("\n");
        report.append("Completed Transactions: ").append(completedTransactions).append("\n");
        report.append("Pending Transactions: ").append(totalTransactions - completedTransactions).append("\n");
        report.append("Total Fines Collected: $").append(totalFines).append("\n");
        
        appendOutput(report.toString());
    }
    
    private void generateOverdueReport() {
        StringBuilder report = new StringBuilder();
        java.util.List<Transaction> transactions = library.getTransactions();
        boolean foundOverdue = false;
        
        report.append("=== OVERDUE BOOKS REPORT ===\n\n");
        for (Transaction t : transactions) {
            if (t.isOverdue()) {
                foundOverdue = true;
                report.append("Book: ").append(t.getBook().getTitle()).append("\n");
                report.append("Member: ").append(t.getMember().getName()).append("\n");
                report.append("Due Date: ").append(t.getDueDate()).append("\n");
                report.append("Days Overdue: ").append(
                    java.time.LocalDate.now().toEpochDay() - t.getDueDate().toEpochDay()
                ).append("\n\n");
            }
        }
        
        if (!foundOverdue) {
            report.append("No overdue books!\n");
        }
        
        appendOutput(report.toString());
    }
    
    public void appendOutput(String text) {
        outputArea.append(text + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryGUI gui = new LibraryGUI();
            gui.setVisible(true);
        });
    }
}