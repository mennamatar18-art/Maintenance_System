package utils;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    public static void saveList(String fileName, List<String> list) {
        File file = new File(fileName);
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String item : list) {
                writer.write(item);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Save error (" + fileName + "): " + e.getMessage());
        }
    }

    public static List<String> loadList(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Load error (" + fileName + "): " + e.getMessage());
        }
        return lines;
    }
}