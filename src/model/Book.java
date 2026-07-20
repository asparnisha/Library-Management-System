package model;

import java.util.Objects;

/**
 * Represents a single Book in the library catalog.
 *
 * Demonstrates:
 *  - Encapsulation (private fields + public getters/setters)
 *  - Constructor overloading
 *  - Comparable (natural ordering by title) for sorting with Collections.sort()
 */
public class Book implements Comparable<Book> {

    private int bookId;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private String publisher;
    private int year;
    private int totalCopies;
    private int availableCopies;
    private String status; // "AVAILABLE" or "UNAVAILABLE"

    /**
     * Full constructor - used when loading a complete record from file
     * or when the admin supplies every field.
     */
    public Book(int bookId, String isbn, String title, String author, String category,
                String publisher, int year, int totalCopies, int availableCopies, String status) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publisher = publisher;
        this.year = year;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.status = status;
    }

    /**
     * Overloaded constructor - used when adding a brand-new book where
     * every copy is available and status is derived automatically.
     * (Demonstrates method/constructor overloading.)
     */
    public Book(int bookId, String isbn, String title, String author, String category,
                String publisher, int year, int totalCopies) {
        this(bookId, isbn, title, author, category, publisher, year,
                totalCopies, totalCopies, totalCopies > 0 ? "AVAILABLE" : "UNAVAILABLE");
    }

    // ----------------- Getters and Setters -----------------

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
        // Keep status in sync with copy count automatically
        this.status = availableCopies > 0 ? "AVAILABLE" : "UNAVAILABLE";
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Reduces available copies by 1 when a book is borrowed.
     * Returns false if no copies are available.
     */
    public boolean decrementAvailableCopies() {
        if (availableCopies <= 0) {
            return false;
        }
        setAvailableCopies(availableCopies - 1);
        return true;
    }

    /**
     * Increases available copies by 1 when a book is returned.
     */
    public void incrementAvailableCopies() {
        if (availableCopies < totalCopies) {
            setAvailableCopies(availableCopies + 1);
        }
    }

    /**
     * Converts this Book into a single delimited line for file storage.
     * Fields are separated by "|" and must not themselves contain "|".
     */
    public String toFileString() {
        return bookId + "|" + isbn + "|" + title + "|" + author + "|" + category + "|"
                + publisher + "|" + year + "|" + totalCopies + "|" + availableCopies + "|" + status;
    }

    /**
     * Rebuilds a Book object from a delimited file line produced by toFileString().
     */
    public static Book fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new Book(
                Integer.parseInt(p[0].trim()),
                p[1].trim(),
                p[2].trim(),
                p[3].trim(),
                p[4].trim(),
                p[5].trim(),
                Integer.parseInt(p[6].trim()),
                Integer.parseInt(p[7].trim()),
                Integer.parseInt(p[8].trim()),
                p[9].trim()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %-5d | ISBN: %-13s | %-30s | Author: %-18s | Category: %-12s | %d | Copies: %d/%d | %s",
                bookId, isbn, title, author, category, year, availableCopies, totalCopies, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return bookId == book.bookId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookId);
    }

    /**
     * Natural ordering: alphabetically by title. Enables Collections.sort(books).
     */
    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}
