package model;

public class Librarian extends Member {
    private String employeeId;
    private double salary;
    
    public Librarian(String employeeId, String name, String email, String phone, double salary) {
        super(employeeId, name, email, phone);
        this.employeeId = employeeId;
        this.salary = salary;
        setMaxBorrowLimit(10); // Librarians can borrow more books
    }
    
    // Getters and Setters
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    
    // Special librarian methods
    public void addBookToLibrary(Library library, Book book) {
        library.addBook(book);
    }
    
    public void removeBookFromLibrary(Library library, String isbn) 
            throws exceptions.BookNotFoundException {
        library.removeBook(isbn);
    }
    
    @Override
    public String toString() {
        return String.format("Librarian - ID: %s, Name: %s, Salary: $%.2f", 
                employeeId, getName(), salary);
    }
}