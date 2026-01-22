package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String transactionId;
    private Book book;
    private Member member;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean isReturned;
    private double fineAmount;
    
    public Transaction(String transactionId, Book book, Member member) {
        this.transactionId = transactionId;
        this.book = book;
        this.member = member;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(14); // 2 weeks loan period
        this.isReturned = false;
        this.fineAmount = 0.0;
    }
    
    // Getters and Setters
    public String getTransactionId() { return transactionId; }
    
    public Book getBook() { return book; }
    
    public Member getMember() { return member; }
    
    public LocalDate getBorrowDate() { return borrowDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    
    public LocalDate getReturnDate() { return returnDate; }
    
    public boolean isReturned() { return isReturned; }
    
    public double getFineAmount() { return fineAmount; }
    
    // Business Methods
    public void returnBook() {
        this.returnDate = LocalDate.now();
        this.isReturned = true;
        calculateFine();
    }
    
    private void calculateFine() {
        if (returnDate.isAfter(dueDate)) {
            long daysOverdue = returnDate.toEpochDay() - dueDate.toEpochDay();
            fineAmount = daysOverdue * 0.50; // $0.50 per day fine
        }
    }
    
    public boolean isOverdue() {
        return !isReturned && LocalDate.now().isAfter(dueDate);
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return String.format("Transaction ID: %s\nBook: %s\nMember: %s\nBorrow Date: %s\nDue Date: %s\nReturned: %s\nFine: $%.2f",
                transactionId, book.getTitle(), member.getName(),
                borrowDate.format(formatter), dueDate.format(formatter),
                isReturned ? "Yes" : "No", fineAmount);
    }
}