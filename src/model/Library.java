package model;

import java.util.*;

public class Library {
    private String name;
    private Map<String, Book> books; // ISBN -> Book
    private Map<String, Member> members; // Member ID -> Member
    private List<Transaction> transactions;
    private List<Librarian> librarians;
    
    // Composition: Library contains books, members, transactions
    public Library(String name) {
        this.name = name;
        this.books = new HashMap<>();
        this.members = new HashMap<>();
        this.transactions = new ArrayList<>();
        this.librarians = new ArrayList<>();
    }
    
    // Aggregation: Library can add/remove books (books can exist without library)
    public void addBook(Book book) {
        if (books.containsKey(book.getIsbn())) {
            // Update existing book copies
            Book existingBook = books.get(book.getIsbn());
            existingBook.setTotalCopies(existingBook.getTotalCopies() + book.getTotalCopies());
            existingBook.setAvailableCopies(existingBook.getAvailableCopies() + book.getAvailableCopies());
        } else {
            books.put(book.getIsbn(), book);
        }
    }
    
    // Association: Library manages books and members
    public Book findBook(String isbn) throws exceptions.BookNotFoundException {
        Book book = books.get(isbn);
        if (book == null) {
            throw new exceptions.BookNotFoundException("Book with ISBN " + isbn + " not found");
        }
        return book;
    }
    
    public Member findMember(String memberId) throws exceptions.MemberNotFoundException {
        Member member = members.get(memberId);
        if (member == null) {
            throw new exceptions.MemberNotFoundException("Member with ID " + memberId + " not found");
        }
        return member;
    }
    
    // Dependency: Library depends on Transaction class
    public Transaction borrowBook(String memberId, String isbn) 
            throws exceptions.MemberNotFoundException, 
                   exceptions.BookNotFoundException,
                   exceptions.BookNotAvailableException {
        
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        
        if (!member.canBorrowMore()) {
            throw new exceptions.BookNotAvailableException("Member has reached borrow limit");
        }
        
        member.borrowBook(book);
        
        String transactionId = "TXN" + System.currentTimeMillis();
        Transaction transaction = new Transaction(transactionId, book, member);
        transactions.add(transaction);
        
        return transaction;
    }
    
    public void returnBook(String memberId, String isbn) 
            throws exceptions.MemberNotFoundException, 
                   exceptions.BookNotFoundException {
        
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        
        member.returnBook(book);
        
        // Find and update the transaction
        for (Transaction t : transactions) {
            if (t.getBook().getIsbn().equals(isbn) && 
                t.getMember().getMemberId().equals(memberId) && 
                !t.isReturned()) {
                t.returnBook();
                break;
            }
        }
    }
    
    public void addMember(Member member) {
        members.put(member.getMemberId(), member);
    }
    
    public void removeMember(String memberId) throws exceptions.MemberNotFoundException {
        if (!members.containsKey(memberId)) {
            throw new exceptions.MemberNotFoundException("Member not found");
        }
        members.remove(memberId);
    }
    
    public void removeBook(String isbn) throws exceptions.BookNotFoundException {
        if (!books.containsKey(isbn)) {
            throw new exceptions.BookNotFoundException("Book not found");
        }
        books.remove(isbn);
    }
    
    public void addLibrarian(Librarian librarian) {
        librarians.add(librarian);
        members.put(librarian.getMemberId(), librarian);
    }
    
    // Getters
    public String getName() { return name; }
    public Map<String, Book> getBooks() { return books; }
    public Map<String, Member> getMembers() { return members; }
    public List<Transaction> getTransactions() { return transactions; }
    public List<Librarian> getLibrarians() { return librarians; }
    
    public List<Book> searchBooks(String keyword) {
        List<Book> results = new ArrayList<>();
        keyword = keyword.toLowerCase();
        
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase().contains(keyword) ||
                book.getAuthor().toLowerCase().contains(keyword) ||
                book.getIsbn().toLowerCase().contains(keyword) ||
                book.getGenre().toLowerCase().contains(keyword)) {
                results.add(book);
            }
        }
        return results;
    }
    
    public List<Transaction> getMemberTransactions(String memberId) {
        List<Transaction> memberTransactions = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getMember().getMemberId().equals(memberId)) {
                memberTransactions.add(t);
            }
        }
        return memberTransactions;
    }
}