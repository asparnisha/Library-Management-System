package storage;

import model.Book;
import model.BorrowRecord;
import model.Member;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all persistent (text-file based) storage for the application.
 * Every list is stored as one record per line, fields separated by "|".
 *
 * This class demonstrates Java File I/O (BufferedReader/BufferedWriter)
 * and exception handling around file operations.
 */
public class FileManager {

    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + File.separator + "books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + File.separator + "members.txt";
    private static final String BORROW_FILE = DATA_DIR + File.separator + "borrow_records.txt";

    public FileManager() {
        // Make sure the data directory and files exist before anything tries to read them.
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        createFileIfMissing(BOOKS_FILE);
        createFileIfMissing(MEMBERS_FILE);
        createFileIfMissing(BORROW_FILE);
    }

    private void createFileIfMissing(String path) {
        File file = new File(path);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Warning: could not create file " + path + " -> " + e.getMessage());
            }
        }
    }

    // ----------------------------- Books -----------------------------

    public List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOKS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    books.add(Book.fromFileString(line));
                } catch (Exception e) {
                    System.out.println("Skipping corrupted book record: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading books file: " + e.getMessage());
        }
        return books;
    }

    public void saveBooks(List<Book> books) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : books) {
                writer.write(b.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving books file: " + e.getMessage());
        }
    }

    // ----------------------------- Members -----------------------------

    public List<Member> loadMembers() {
        List<Member> members = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(MEMBERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    members.add(Member.fromFileString(line));
                } catch (Exception e) {
                    System.out.println("Skipping corrupted member record: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading members file: " + e.getMessage());
        }
        return members;
    }

    public void saveMembers(List<Member> members) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERS_FILE))) {
            for (Member m : members) {
                writer.write(m.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving members file: " + e.getMessage());
        }
    }

    // ----------------------------- Borrow Records -----------------------------

    public List<BorrowRecord> loadBorrowRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(BORROW_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    records.add(BorrowRecord.fromFileString(line));
                } catch (Exception e) {
                    System.out.println("Skipping corrupted borrow record: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading borrow records file: " + e.getMessage());
        }
        return records;
    }

    public void saveBorrowRecords(List<BorrowRecord> records) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BORROW_FILE))) {
            for (BorrowRecord r : records) {
                writer.write(r.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving borrow records file: " + e.getMessage());
        }
    }

    /**
     * True the very first time the app runs (books file is empty),
     * used by Main to decide whether to seed sample data.
     */
    public boolean isFirstRun() {
        File file = new File(BOOKS_FILE);
        return file.length() == 0;
    }
}
