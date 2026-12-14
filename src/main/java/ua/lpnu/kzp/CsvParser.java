package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;

/**
 * State-machine CSV parser supporting commas, escaped quotes, and multiline quoted fields.
 */
public final class CsvParser {

    private CsvParser() {
    }

    /**
     * Parses a single logical CSV record.
     *
     * @param line CSV record text
     * @return unmodifiable list of field values
     * @throws DataStorageException if the input does not contain exactly one CSV record or is malformed
     */
    public static List<String> parse(String line) throws DataStorageException {
        List<List<String>> records = parseDocument(line);
        if (records.size() != 1) {
            throw new DataStorageException("Очікується один CSV-рядок, отримано: " + records.size());
        }
        return records.get(0);
    }

    /**
     * Parses an entire CSV document into logical records, preserving commas and line breaks inside quotes.
     *
     * @param text full UTF-8 CSV document content
     * @return unmodifiable list of logical records
     * @throws DataStorageException if quotes are unclosed or unexpected characters follow closing quotes
     */
    public static List<List<String>> parseDocument(String text) throws DataStorageException {
        if (text == null) {
            throw new DataStorageException("CSV-документ не може бути null");
        }
        if (text.isEmpty()) {
            return List.of();
        }

        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;

        for (int index = 0; index < text.length(); index++) {
            char symbol = text.charAt(index);

            if (symbol == '"' && !quoteClosed && !quoted && current.length() == 0) {
                quoted = true;
            } else if (symbol == '"'
                    && quoted
                    && index + 1 < text.length()
                    && text.charAt(index + 1) == '"') {
                current.append('"');
                index++;
            } else if (symbol == '"' && quoted) {
                quoted = false;
                quoteClosed = true;
            } else if (symbol == ',' && !quoted) {
                fields.add(current.toString());
                current.setLength(0);
                quoteClosed = false;
            } else if ((symbol == '\r' || symbol == '\n') && !quoted) {
                fields.add(current.toString());
                records.add(List.copyOf(fields));
                fields = new ArrayList<>();
                current.setLength(0);
                quoteClosed = false;
                if (symbol == '\r'
                        && index + 1 < text.length()
                        && text.charAt(index + 1) == '\n') {
                    index++;
                }
            } else {
                if (quoteClosed) {
                    throw new DataStorageException("Символ після закритих CSV-лапок");
                }
                current.append(symbol);
            }
        }

        if (quoted) {
            throw new DataStorageException("Незакриті CSV-лапки");
        }
        if (!fields.isEmpty() || current.length() > 0) {
            fields.add(current.toString());
            records.add(List.copyOf(fields));
        }
        return List.copyOf(records);
    }
}