package gui;

import model.*;
import exceptions.*;
import javax.swing.*;
import java.util.Collection;
import java.awt.*;
import java.awt.event.*;

public class BookPanel extends JPanel {
    private Library library;
    private LibraryGUI parent;
    
    private JTextField isbnField, titleField, authorField, genreField, yearField, copiesField;
    private JTextArea bookDisplay;
    
    public BookPanel(Library library, LibraryGUI parent) {
        this.library = library;
        this.parent = parent;
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(240, 240, 245));
        
        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 12, 12));
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Add New Book"));
        inputPanel.setBackground(new Color(255, 255, 260));
        
        addInputField(inputPanel, "ISBN:", isbnField = new JTextField());
        addInputField(inputPanel, "Title:", titleField = new JTextField());
        addInputField(inputPanel, "Author:", authorField = new JTextField());
        addInputField(inputPanel, "Genre:", genreField = new JTextField());
        addInputField(inputPanel, "Year:", yearField = new JTextField());
        addInputField(inputPanel, "Copies:", copiesField = new JTextField());
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(240, 240, 245));
        
        JButton addButton = createStyledButton("Add Book", new Color(76, 175, 80));
        JButton viewButton = createStyledButton("View All Books", new Color(33, 150, 243));
        JButton removeButton = createStyledButton("Remove Book by ISBN", new Color(244, 67, 54));
        
        addButton.addActionListener(e -> addBook());
        removeButton.addActionListener(e -> removeBook());
        viewButton.addActionListener(e -> viewAllBooks());
        
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(removeButton);
        
        // Display panel
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Book List"));
        displayPanel.setBackground(new Color(255, 255, 260));
        
        bookDisplay = new JTextArea();
        bookDisplay.setEditable(false);
        bookDisplay.setFont(new Font("Monospaced", Font.PLAIN, 11));
        bookDisplay.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(bookDisplay);
        displayPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add components to main panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(displayPanel, BorderLayout.CENTER);
    }
    
    private void addBook() {
        try {
            String isbn = isbnField.getText();
            String title = titleField.getText();
            String author = authorField.getText();
            String genre = genreField.getText();
            int year = Integer.parseInt(yearField.getText());
            int copies = Integer.parseInt(copiesField.getText());
            
            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Book book = new Book(isbn, title, author, genre, year, copies);
            library.addBook(book);
            parent.appendOutput("Book added: " + title);
            clearFields();
            viewAllBooks();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for year and copies", 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeBook() {
        String isbn = JOptionPane.showInputDialog(this, "Enter ISBN to remove:");
        if (isbn != null && !isbn.isEmpty()) {
            try {
                library.removeBook(isbn);
                parent.appendOutput("Book removed: " + isbn);
                viewAllBooks();
            } catch (BookNotFoundException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewAllBooks() {
        bookDisplay.setText("");
        Collection<Book> books = library.getBooks().values();
        
        if (books.isEmpty()) {
            bookDisplay.setText("No books available.");
            return;
        }
        
        int i = 1;
        for (Book book : books) {
            bookDisplay.append(i++ + ". " + book + "\n\n");
        }
    }
    
    private void clearFields() {
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
        genreField.setText("");
        yearField.setText("");
        copiesField.setText("");
    }
    
    private void addInputField(JPanel panel, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lbl);
        field.setFont(new Font("Arial", Font.PLAIN, 11));
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        panel.add(field);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }
}