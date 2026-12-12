package utils;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.*;

public class FileManager {

    private static File resolveFile(String fileName) {
        Path current = Paths.get("").toAbsolutePath().normalize();
        Path projectRoot = current;

        while (projectRoot != null) {
            if (Files.isDirectory(projectRoot.resolve("src"))) {
                break;
            }
            projectRoot = projectRoot.getParent();
        }

        if (projectRoot == null) {
            projectRoot = current;
        }

        return projectRoot.resolve(fileName).normalize().toFile();
    }

    public static void saveList(String fileName, List<String> list) {
        File file = resolveFile(fileName);
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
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
        File file = resolveFile(fileName);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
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
