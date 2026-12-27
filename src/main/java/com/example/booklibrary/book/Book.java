
package com.example.booklibrary.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(unique = true, nullable = false)
    private String isbn;

    private Integer publishYear;

    @Column(nullable = false)
    private Integer totalCopies;

    @Column(nullable = false)
    private Integer availableCopies;

    @Column(nullable = false)
    private Integer borrowedCopies;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookStatus bookStatus;

    // JPA constructor
    protected Book() {
    }

    // Business constructor
    public Book(
            String title,
            String author,
            String isbn,
            Integer publishYear,
            Integer totalCopies
    ) {
        if (totalCopies == null || totalCopies < 0) {
            throw new IllegalArgumentException(
                    "Total copies cannot be null or negative."
            );
        }

        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishYear = publishYear;

        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.borrowedCopies = 0;

        updateBookStatus();
    }

    // Domain methods

    public void borrowCopy() {

        if (this.bookStatus == BookStatus.ARCHIVED) {
            throw new IllegalStateException(
                    "Archived books cannot be borrowed."
            );
        }

        if (this.availableCopies <= 0) {
            throw new IllegalStateException(
                    "No available copies left."
            );
        }

        this.availableCopies--;
        this.borrowedCopies++;

        updateBookStatus();
    }

    public void returnCopy() {

        if (this.borrowedCopies <= 0) {
            throw new IllegalStateException(
                    "No borrowed copies to return."
            );
        }

        this.availableCopies++;
        this.borrowedCopies--;

        updateBookStatus();
    }

    public void archive() {

        if (this.borrowedCopies > 0) {
            throw new IllegalStateException(
                    "Books with borrowed copies cannot be archived."
            );
        }

        this.bookStatus = BookStatus.ARCHIVED;
    }

    // Internal status management

    private void updateBookStatus() {

        if (this.bookStatus == BookStatus.ARCHIVED) {
            return;
        }

        this.bookStatus = this.availableCopies > 0
                ? BookStatus.AVAILABLE
                : BookStatus.OUT_OF_STOCK;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getPublishYear() {
        return publishYear;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }

    public Integer getBorrowedCopies() {
        return borrowedCopies;
    }

    public BookStatus getBookStatus() {
        return bookStatus;
    }

    // Setters for editable book information

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }
}
