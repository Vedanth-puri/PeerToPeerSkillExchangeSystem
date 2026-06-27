package storage;

import util.Constants;

import java.io.*;
import java.util.ArrayList;

/**
 * Low-level file utility class.
 * Provides generic methods to read all lines from a file
 * and to write a list of lines back to a file.
 *
 * All higher-level file handlers (UserFileHandler, etc.) delegate
 * their actual disk reads/writes to this class.
 */
public class FileManager {

    /**
     * Reads all lines from a text file and returns them as an ArrayList.
     * If the file does not exist yet, it is created automatically (empty).
     * Blank lines are skipped.
     *
     * @param filePath Path to the text file (e.g. "data/users.txt")
     * @return ArrayList of non-blank lines from the file
     */
    public static ArrayList<String> readLines(String filePath) {
        ArrayList<String> lines = new ArrayList<>();

        // Ensure the data folder and file exist before reading
        ensureFileExists(filePath);

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {       // Skip blank lines
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("[FileManager] Error reading file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }

        return lines;
    }

    /**
     * Writes a list of strings to a text file, one string per line.
     * This OVERWRITES the entire file — the previous content is replaced.
     * This is intentional: we always save the full current state.
     *
     * @param filePath Path to the text file
     * @param lines    The list of strings to write (each becomes one line)
     */
    public static void writeLines(String filePath, ArrayList<String> lines) {

        // Ensure the data folder exists before writing
        ensureFileExists(filePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[FileManager] Error writing file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }
    }

    /**
     * Appends a single line to a text file without erasing existing content.
     * Useful for adding one new record without rewriting the entire file.
     *
     * Note: Most handlers use writeLines() (full overwrite) for simplicity.
     * This method is provided for future use or optimizations.
     *
     * @param filePath Path to the text file
     * @param line     The single line to append
     */
    public static void appendLine(String filePath, String line) {
        ensureFileExists(filePath);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[FileManager] Error appending to file: " + filePath);
            System.err.println("  Reason: " + e.getMessage());
        }
    }

    /**
     * Checks whether a file at the given path already exists.
     *
     * @param filePath Path to check
     * @return true if the file exists, false otherwise
     */
    public static boolean fileExists(String filePath) {
        return new File(filePath).exists();
    }

    /**
     * Creates the file and any missing parent directories if they don't exist.
     * Called automatically before every read or write operation.
     *
     * @param filePath Path to the file that must exist
     */
    private static void ensureFileExists(String filePath) {
        File file = new File(filePath);

        // Create parent folders (e.g. "data/") if they don't exist
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // Create the file itself if it doesn't exist
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.err.println("[FileManager] Could not create file: " + filePath);
                System.err.println("  Reason: " + e.getMessage());
            }
        }
    }

    // ─── Private Constructor ──────────────────────────────────────────────────

    private FileManager() {
        // Not instantiable — all methods are static
    }
}
