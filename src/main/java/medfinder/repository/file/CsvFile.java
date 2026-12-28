
package medfinder.repository.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes UTF-8 CSV files with a header line.
 *
 * <p>Rows are read by column name, so adding or reordering a column
 * does not break existing code. Fields containing a comma or quote
 * are wrapped in quotes, and quotes inside fields are doubled.
 *
 * <p>Repositories catch IOException and translate it into
 * DataStorageException.
 */
public class CsvFile {

    private static final char SEPARATOR = ',';
    private static final char QUOTE = '"';
    private static final char BYTE_ORDER_MARK = '\uFEFF';

    /**
     * Reads a whole CSV file into rows keyed by header name.
     *
     * <p>Blank lines before the header and between records are ignored.
     * Malformed rows are skipped with a warning.
     *
     * @param path the file to read
     * @return one map per valid data row
     * @throws IOException if the file is missing, empty, or unreadable
     */
    public List<Map<String, String>> read(Path path) throws IOException {

        if (!Files.isRegularFile(path)) {
            throw new IOException("Data file not found: " + path);
        }

        List<Map<String, String>> rows = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            // Find the first nonblank line and use it as the header.
            String headerLine = reader.readLine();

            while (headerLine != null && headerLine.trim().isEmpty()) {
                headerLine = reader.readLine();
            }

            if (headerLine == null) {
                throw new IOException(
                        "Data file is empty (no header line): " + path
                );
            }

            List<String> headers =
                    parseLine(stripByteOrderMark(headerLine));

            if (headers == null || headers.isEmpty()) {
                throw new IOException(
                        "Data file has a bad header line: " + path
                );
            }

            readDataLines(reader, headers, path, rows);
        }

        return rows;
    }

    /**
     * Writes rows safely using a temporary file.
     *
     * @param path the file to create or replace
     * @param headers the column names
     * @param rows the data rows
     * @throws IOException if writing fails
     */
    public void write(
            Path path,
            String[] headers,
            List<Map<String, String>> rows
    ) throws IOException {

        Path target = path.toAbsolutePath();
        Path folder = target.getParent();

        Files.createDirectories(folder);

        Path temp = Files.createTempFile(folder, "medfinder-", ".tmp");

        try {
            writeTemp(temp, headers, rows);
            replace(temp, target);
        } catch (IOException e) {
            Files.deleteIfExists(temp);
            throw e;
        }
    }

    /**
     * Reads and validates all data lines.
     */
    private void readDataLines(
            BufferedReader reader,
            List<String> headers,
            Path path,
            List<Map<String, String>> rows
    ) throws IOException {

        String line;
        int lineNumber = 1;

        while ((line = reader.readLine()) != null) {
            lineNumber++;

            if (line.trim().isEmpty()) {
                continue;
            }

            List<String> fields = parseLine(line);

            if (fields == null || fields.size() != headers.size()) {
                System.err.println(
                        "Warning: skipped malformed row at line "
                                + lineNumber + " of " + path.getFileName()
                );
            } else {
                rows.add(toRow(headers, fields));
            }
        }
    }

    /**
     * Converts CSV fields into a map using header names.
     */
    private Map<String, String> toRow(
            List<String> headers,
            List<String> fields
    ) {

        Map<String, String> row = new HashMap<>();

        for (int i = 0; i < headers.size(); i++) {
            row.put(headers.get(i).trim(), fields.get(i));
        }

        return row;
    }

    /**
     * Removes a UTF-8 byte order mark from the header.
     */
    private String stripByteOrderMark(String line) {

        if (!line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
            return line.substring(1);
        }

        return line;
    }

    /**
     * Splits a CSV line while handling quoted fields.
     *
     * @return the fields, or null if a quote is never closed
     */
    private List<String> parseLine(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean inQuotes = false;
        boolean atFieldStart = true;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (inQuotes) {

                if (c == QUOTE
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == QUOTE) {

                    field.append(QUOTE);
                    i++;

                } else if (c == QUOTE) {

                    inQuotes = false;

                } else {

                    field.append(c);
                }

            } else if (c == QUOTE && atFieldStart) {

                inQuotes = true;
                atFieldStart = false;

            } else if (c == SEPARATOR) {

                fields.add(field.toString());
                field.setLength(0);
                atFieldStart = true;

            } else {

                field.append(c);
                atFieldStart = false;
            }
        }

        if (inQuotes) {
            return null;
        }

        fields.add(field.toString());

        return fields;
    }

    /**
     * Writes the temporary CSV file.
     */
    private void writeTemp(
            Path temp,
            String[] headers,
            List<Map<String, String>> rows
    ) throws IOException {

        try (BufferedWriter writer =
                     Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {

            writer.write(joinHeaders(headers));
            writer.newLine();

            for (Map<String, String> row : rows) {
                writer.write(joinRow(headers, row));
                writer.newLine();
            }
        }
    }

    /**
     * Joins header names into one CSV line.
     */
    private String joinHeaders(String[] headers) {

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < headers.length; i++) {

            if (i > 0) {
                line.append(SEPARATOR);
            }

            line.append(quoteIfNeeded(headers[i]));
        }

        return line.toString();
    }

    /**
     * Joins one row into a CSV line.
     */
    private String joinRow(
            String[] headers,
            Map<String, String> row
    ) {

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < headers.length; i++) {

            if (i > 0) {
                line.append(SEPARATOR);
            }

            String value = row.get(headers[i]);

            line.append(
                    quoteIfNeeded(value == null ? "" : value)
            );
        }

        return line.toString();
    }

    /**
     * Quotes values containing commas or quotation marks.
     */
    private String quoteIfNeeded(String value) {

        String text = value.replace('\r', ' ').replace('\n', ' ');

        if (text.indexOf(SEPARATOR) < 0
                && text.indexOf(QUOTE) < 0) {
            return text;
        }

        return QUOTE + text.replace("\"", "\"\"") + QUOTE;
    }

    /**
     * Replaces the original file with the completed temporary file.
     */
    private void replace(Path temp, Path target) throws IOException {

        try {

            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } catch (AtomicMoveNotSupportedException e) {

            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
