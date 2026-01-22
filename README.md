# Library Management System

A comprehensive Java-based Library Management System implementing OOP concepts with both CLI and GUI interfaces.

## Features
- Book Management (Add, Remove, Search)
- Member Management (Regular Members and Librarians)
- Transaction Management (Borrow/Return books)
- File Handling (Save/Load data)
- Exception Handling
- Reports Generation
- Search Functionality

## OOP Concepts Implemented
1. **Encapsulation**: All classes with private fields and public getters/setters
2. **Inheritance**: Librarian extends Member
3. **Polymorphism**: Member can be Regular Member or Librarian
4. **Abstraction**: FileHandler interface
5. **Relationships**:
   - Composition: Library contains Books, Members, Transactions
   - Aggregation: Books can exist independently
   - Association: Library manages Books and Members
   - Dependency: Library depends on Transaction class

## How to Run
1. Compile all Java files:javac -d . src/**/*.java
2. Run the main class:java Main
3. Choose interface (CLI or GUI)

## Data Files
- books.txt: Stores book data in text format
- members.dat: Stores member data in binary format