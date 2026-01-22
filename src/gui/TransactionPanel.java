package gui;

import model.*;
import exceptions.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TransactionPanel extends JPanel {
    private Library library;
    private LibraryGUI parent;
    
    private JTextField memberIdField, bookIsbnField;
    private JTextArea transactionDisplay;
    
    public TransactionPanel(Library library, LibraryGUI parent) {
        this.library = library;
        this.parent = parent;
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(240, 240, 245));
        
        // Input panel for transactions
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Book Transaction"));
        inputPanel.setBackground(new Color(255, 255, 260));
        
        addTransactionInputField(inputPanel, "Member ID:", memberIdField = new JTextField());
        addTransactionInputField(inputPanel, "Book ISBN:", bookIsbnField = new JTextField());
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(240, 240, 245));
        
        JButton borrowButton = createTransactionStyledButton("Borrow Book", new Color(76, 175, 80));
        JButton returnButton = createTransactionStyledButton("Return Book", new Color(33, 150, 243));
        JButton viewButton = createTransactionStyledButton("View All Transactions", new Color(255, 152, 0));
        
        borrowButton.addActionListener(e -> borrowBook());
        returnButton.addActionListener(e -> returnBook());
        viewButton.addActionListener(e -> viewAllTransactions());
        
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(viewButton);
        
        // Display panel
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Transaction History"));
        displayPanel.setBackground(new Color(255, 255, 260));
        
        transactionDisplay = new JTextArea();
        transactionDisplay.setEditable(false);
        transactionDisplay.setFont(new Font("Monospaced", Font.PLAIN, 11));
        transactionDisplay.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(transactionDisplay);
        displayPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add components
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(displayPanel, BorderLayout.CENTER);
    }
    
    private void borrowBook() {
        String memberId = memberIdField.getText();
        String isbn = bookIsbnField.getText();
        
        if (memberId.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Member ID and Book ISBN", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Transaction transaction = library.borrowBook(memberId, isbn);
            parent.appendOutput("Book borrowed successfully!");
            parent.appendOutput("Transaction ID: " + transaction.getTransactionId());
            parent.appendOutput("Due Date: " + transaction.getDueDate());
            clearFields();
            viewAllTransactions();
        } catch (MemberNotFoundException | BookNotFoundException | BookNotAvailableException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void returnBook() {
        String memberId = memberIdField.getText();
        String isbn = bookIsbnField.getText();
        
        if (memberId.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showInputDialog(this, "Please enter both Member ID and Book ISBN");
            return;
        }
        
        try {
            library.returnBook(memberId, isbn);
            parent.appendOutput("Book returned successfully!");
            clearFields();
            viewAllTransactions();
        } catch (MemberNotFoundException | BookNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewAllTransactions() {
        transactionDisplay.setText("");
        java.util.List<Transaction> transactions = library.getTransactions();
        
        if (transactions.isEmpty()) {
            transactionDisplay.setText("No transactions available.");
            return;
        }
        
        for (Transaction t : transactions) {
            transactionDisplay.append(t + "\n\n");
            transactionDisplay.append("--------------------------------\n\n");
        }
    }
    
    private void clearFields() {
        memberIdField.setText("");
        bookIsbnField.setText("");
    }
    
    private void addTransactionInputField(JPanel panel, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lbl);
        field.setFont(new Font("Arial", Font.PLAIN, 11));
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        panel.add(field);
    }
    
    private JButton createTransactionStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }
}