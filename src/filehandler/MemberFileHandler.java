package filehandler;

import model.Member;
import model.Librarian;
import java.util.*;
import java.io.*;

public class MemberFileHandler implements FileHandler<Member> {
    
    @Override
    public void saveToFile(List<Member> members, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(members);
            System.out.println("Members saved successfully to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving members: " + e.getMessage());
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public List<Member> loadFromFile(String filename) {
        List<Member> members = new ArrayList<>();
        File file = new File(filename);
        
        if (!file.exists()) {
            System.out.println("File not found: " + filename + ". Creating new file.");
            return members;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            members = (List<Member>) ois.readObject();
            System.out.println("Members loaded successfully from " + filename);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading members: " + e.getMessage());
        }
        
        return members;
    }
}