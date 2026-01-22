package filehandler;

import model.Book;
import java.util.*;
import java.io.*;

public class BookFileHandler implements FileHandler<Book> {
    
    @Override
    public void saveToFile(List<Book> books, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(books);
            System.out.println("Books saved successfully to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving books: " + e.getMessage());
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public List<Book> loadFromFile(String filename) {
        List<Book> books = new ArrayList<>();
        File file = new File(filename);
        
        if (!file.exists()) {
            System.out.println("File not found: " + filename + ". Creating new file.");
            return books;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            books = (List<Book>) ois.readObject();
            System.out.println("Books loaded successfully from " + filename);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading books: " + e.getMessage());
        }
        
        return books;
    }
    
    // Text-based file handling (alternative)
    public void saveToTextFile(List<Book> books, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Book book : books) {
                writer.println(String.format("%s,%s,%s,%s,%d,%d,%d",
                    book.getIsbn(), book.getTitle(), book.getAuthor(),
                    book.getGenre(), book.getYear(), 
                    book.getTotalCopies(), book.getAvailableCopies()));
            }
            System.out.println("Books saved to text file: " + filename);
        } catch (IOException e) {
            System.err.println("Error saving to text file: " + e.getMessage());
        }
    }
    
    public List<Book> loadFromTextFile(String filename) {
        List<Book> books = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    Book book = new Book(
                        parts[0], parts[1], parts[2], 
                        parts[3], Integer.parseInt(parts[4]), 
                        Integer.parseInt(parts[5])
                    );
                    book.setAvailableCopies(Integer.parseInt(parts[6]));
                    books.add(book);
                }
            }
            System.out.println("Books loaded from text file: " + filename);
        } catch (IOException e) {
            System.err.println("Error loading from text file: " + e.getMessage());
        }
        
        return books;
    }
}