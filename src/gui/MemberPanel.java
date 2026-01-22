package gui;

import model.*;
import exceptions.*;
import javax.swing.*;
import java.util.Collection;
import java.awt.*;
import java.awt.event.*;

public class MemberPanel extends JPanel {
    private Library library;
    private LibraryGUI parent;
    
    private JTextField idField, nameField, emailField, phoneField;
    private JRadioButton regularMemberBtn, librarianBtn;
    private JTextField salaryField;
    private JTextArea memberDisplay;
    
    public MemberPanel(Library library, LibraryGUI parent) {
        this.library = library;
        this.parent = parent;
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(240, 240, 245));
        
        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(7, 2, 12, 12));
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Add New Member"));
        inputPanel.setBackground(new Color(255, 255, 260));
        
        addMemberInputField(inputPanel, "Member ID:", idField = new JTextField());
        addMemberInputField(inputPanel, "Name:", nameField = new JTextField());
        addMemberInputField(inputPanel, "Email:", emailField = new JTextField());
        addMemberInputField(inputPanel, "Phone:", phoneField = new JTextField());
        
        inputPanel.add(new JLabel("Member Type:"));
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        regularMemberBtn = new JRadioButton("Regular Member", true);
        librarianBtn = new JRadioButton("Librarian");
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(regularMemberBtn);
        typeGroup.add(librarianBtn);
        typePanel.add(regularMemberBtn);
        typePanel.add(librarianBtn);
        typePanel.setBackground(new Color(255, 255, 260));
        inputPanel.add(typePanel);
        
        addMemberInputField(inputPanel, "Salary (for Librarian):", salaryField = new JTextField());
        salaryField.setEnabled(false);
        
        // Enable salary field only for librarian
        librarianBtn.addActionListener(e -> salaryField.setEnabled(true));
        regularMemberBtn.addActionListener(e -> salaryField.setEnabled(false));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(240, 240, 245));
        
        JButton addButton = createMemberStyledButton("Add Member", new Color(76, 175, 80));
        JButton viewButton = createMemberStyledButton("View All Members", new Color(33, 150, 243));
        JButton removeButton = createMemberStyledButton("Remove Member by ID", new Color(244, 67, 54));
        
        addButton.addActionListener(e -> addMember());
        removeButton.addActionListener(e -> removeMember());
        viewButton.addActionListener(e -> viewAllMembers());
        
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(removeButton);
        
        // Display panel
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 2), "Member List"));
        displayPanel.setBackground(new Color(255, 255, 260));
        
        memberDisplay = new JTextArea();
        memberDisplay.setEditable(false);
        memberDisplay.setFont(new Font("Monospaced", Font.PLAIN, 11));
        memberDisplay.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(memberDisplay);
        displayPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add components
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(displayPanel, BorderLayout.CENTER);
    }
    
    private void addMember() {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            
            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (regularMemberBtn.isSelected()) {
                Member member = new Member(id, name, email, phone);
                library.addMember(member);
                parent.appendOutput("Member added: " + name);
            } else if (librarianBtn.isSelected()) {
                double salary = Double.parseDouble(salaryField.getText());
                Librarian librarian = new Librarian(id, name, email, phone, salary);
                library.addLibrarian(librarian);
                parent.appendOutput("Librarian added: " + name);
            }
            
            clearFields();
            viewAllMembers();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid salary", 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeMember() {
        String memberId = JOptionPane.showInputDialog(this, "Enter Member ID to remove:");
        if (memberId != null && !memberId.isEmpty()) {
            try {
                library.removeMember(memberId);
                parent.appendOutput("Member removed: " + memberId);
                viewAllMembers();
            } catch (MemberNotFoundException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewAllMembers() {
        memberDisplay.setText("");
        Collection<Member> members = library.getMembers().values();
        
        if (members.isEmpty()) {
            memberDisplay.setText("No members available.");
            return;
        }
        
        int i = 1;
        for (Member member : members) {
            memberDisplay.append(i++ + ". " + member + "\n\n");
        }
    }
    
    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        salaryField.setText("");
        regularMemberBtn.setSelected(true);
        salaryField.setEnabled(false);
    }
    
    private void addMemberInputField(JPanel panel, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lbl);
        field.setFont(new Font("Arial", Font.PLAIN, 11));
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        panel.add(field);
    }
    
    private JButton createMemberStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }
}