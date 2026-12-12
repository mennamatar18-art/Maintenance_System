
package utils;

import models.RequestHistoryEntry;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class RequestHistoryFileManager {

    private static final String FILE_PATH =
            "data/request_history.txt";

    public void saveEntry(RequestHistoryEntry entry)
            throws IOException {

        Path path = Paths.get(FILE_PATH);

        Files.createDirectories(path.getParent());

        String line =
                encode(entry.getRequestCode()) + "|" +
                encode(entry.getAction()) + "|" +
                encode(entry.getOldStatus()) + "|" +
                encode(entry.getNewStatus()) + "|" +
                encode(entry.getDetails()) + "|" +
                entry.getDateTime().toString();

        Files.write(
                path,
                (line + System.lineSeparator())
                        .getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    public List<RequestHistoryEntry> loadAllHistory()
            throws IOException {

        List<RequestHistoryEntry> history = new ArrayList<>();

        Path path = Paths.get(FILE_PATH);

        if (!Files.exists(path)) {
            return history;
        }

        List<String> lines = Files.readAllLines(
                path,
                StandardCharsets.UTF_8
        );

        for (String line : lines) {

            if (line.trim().isEmpty()) {
                continue;
            }

            try {
                String[] parts = line.split("\\|", -1);

                if (parts.length != 6) {
                    continue;
                }

                RequestHistoryEntry entry =
                        new RequestHistoryEntry(
                                decode(parts[0]),
                                decode(parts[1]),
                                decode(parts[2]),
                                decode(parts[3]),
                                decode(parts[4]),
                                LocalDateTime.parse(parts[5])
                        );

                history.add(entry);

            } catch (Exception ex) {
                System.err.println(
                        "Could not read history record: " + line
                );
            }
        }

        return history;
    }

    public List<RequestHistoryEntry> loadHistoryByRequest(
            String requestCode) throws IOException {

        List<RequestHistoryEntry> result = new ArrayList<>();

        for (RequestHistoryEntry entry : loadAllHistory()) {

            if (entry.getRequestCode().equals(requestCode)) {
                result.add(entry);
            }
        }

        return result;
    }

    private String encode(String value) {

        if (value == null) {
            value = "";
        }

        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {

        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }
}
