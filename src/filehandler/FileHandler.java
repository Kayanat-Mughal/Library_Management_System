package filehandler;

import java.util.List;

public interface FileHandler<T> {
    void saveToFile(List<T> items, String filename);
    List<T> loadFromFile(String filename);
}