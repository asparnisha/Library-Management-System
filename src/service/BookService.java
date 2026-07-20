package service;

import exception.BookNotFoundException;
import model.Book;
import storage.FileManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Business logic for managing Books.
 * Holds the in-memory list of books and keeps the data file in sync.
 */
public class BookService {

    private final List<Book> books;
    private final FileManager fileManager;

    public BookService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.books = new ArrayList<>(fileManager.loadBooks());
    }

    /** Persists the current in-memory list to disk. */
    public void saveBooks() {
        fileManager.saveBooks(books);
    }

    /**
     * Adds a new book after checking for a duplicate Book ID.
     * Throws IllegalArgumentException on duplicate ID (a straightforward
     * validation failure rather than a "not found" style domain exception).
     */
    public void addBook(Book book) {
        for (Book b : books) {
            if (b.getBookId() == book.getBookId()) {
                throw new IllegalArgumentException("A book with ID " + book.getBookId() + " already exists.");
            }
        }
        books.add(book);
        saveBooks();
    }

    public Book getBookById(int bookId) throws BookNotFoundException {
        for (Book b : books) {
            if (b.getBookId() == bookId) {
                return b;
            }
        }
        throw new BookNotFoundException("No book found with ID: " + bookId);
    }

    public void updateBook(Book updatedBook) throws BookNotFoundException {
        Book existing = getBookById(updatedBook.getBookId());
        existing.setIsbn(updatedBook.getIsbn());
        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setCategory(updatedBook.getCategory());
        existing.setPublisher(updatedBook.getPublisher());
        existing.setYear(updatedBook.getYear());
        existing.setTotalCopies(updatedBook.getTotalCopies());
        existing.setAvailableCopies(updatedBook.getAvailableCopies());
        saveBooks();
    }

    public void deleteBook(int bookId) throws BookNotFoundException {
        Book book = getBookById(bookId);
        books.remove(book);
        saveBooks();
    }

    public List<Book> getAllBooks() {
        List<Book> sorted = new ArrayList<>(books);
        Collections.sort(sorted); // uses Book's Comparable (by title)
        return sorted;
    }

    // ---------- Overloaded search methods (demonstrates method overloading) ----------

    /** Search by exact Book ID. */
    public Book searchBooks(int bookId) throws BookNotFoundException {
        return getBookById(bookId);
    }

    /**
     * Search by a text field. `field` is one of: "title", "author", "category".
     * Returns all books whose field contains the query (case-insensitive).
     */
    public List<Book> searchBooks(String query, String field) {
        List<Book> results = new ArrayList<>();
        String q = query.toLowerCase().trim();
        for (Book b : books) {
            String value;
            switch (field.toLowerCase()) {
                case "title":
                    value = b.getTitle();
                    break;
                case "author":
                    value = b.getAuthor();
                    break;
                case "category":
                    value = b.getCategory();
                    break;
                default:
                    value = "";
            }
            if (value.toLowerCase().contains(q)) {
                results.add(b);
            }
        }
        return results;
    }

    /** Increases available copies (used when a book is returned). */
    public void increaseAvailableCopies(int bookId) throws BookNotFoundException {
        Book book = getBookById(bookId);
        book.incrementAvailableCopies();
        saveBooks();
    }

    /** Decreases available copies (used when a book is borrowed). */
    public boolean decreaseAvailableCopies(int bookId) throws BookNotFoundException {
        Book book = getBookById(bookId);
        boolean success = book.decrementAvailableCopies();
        if (success) {
            saveBooks();
        }
        return success;
    }
}
