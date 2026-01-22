package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private List<Book> borrowedBooks;
    private int maxBorrowLimit;
    
    // Constructor
    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowedBooks = new ArrayList<>();
        this.maxBorrowLimit = 5; // Default limit
    }
    
    // Getters and Setters
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public List<Book> getBorrowedBooks() { return borrowedBooks; }
    
    public int getMaxBorrowLimit() { return maxBorrowLimit; }
    public void setMaxBorrowLimit(int maxBorrowLimit) { 
        this.maxBorrowLimit = maxBorrowLimit; 
    }
    
    // Business Methods
    public void borrowBook(Book book) throws exceptions.BookNotAvailableException {
        if (borrowedBooks.size() >= maxBorrowLimit) {
            throw new exceptions.BookNotAvailableException("Borrow limit reached!");
        }
        book.borrowBook();
        borrowedBooks.add(book);
    }
    
    public void returnBook(Book book) {
        if (borrowedBooks.remove(book)) {
            book.returnBook();
        }
    }
    
    public int getCurrentBorrowedCount() {
        return borrowedBooks.size();
    }
    
    public boolean canBorrowMore() {
        return borrowedBooks.size() < maxBorrowLimit;
    }
    
    @Override
    public String toString() {
        return String.format("ID: %s, Name: %s, Email: %s, Phone: %s, Borrowed: %d/%d",
                memberId, name, email, phone, borrowedBooks.size(), maxBorrowLimit);
    }
}