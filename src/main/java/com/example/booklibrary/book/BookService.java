package com.example.booklibrary.book;
import com.example.booklibrary.book.dto.BookResponse;
import com.example.booklibrary.book.dto.BookUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book registerBook(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw DuplicateIsbnException.forIsbn(book.getIsbn());
        }
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(Long id, BookUpdateRequest request) {

        Book book = getBookById(id);

        if (!book.getIsbn().equals(request.isbn())
                && bookRepository.existsByIsbn(request.isbn())) {

            throw DuplicateIsbnException.forIsbn(request.isbn());
        }

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setPublishYear(request.publishYear());

        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {

        List<Book> allBooks = bookRepository.findAll();

        return allBooks.stream().map(book -> BookResponse.from(book)).toList();
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> BookNotFoundException.byId(id));
    }

    @Transactional(readOnly = true)
    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> BookNotFoundException.byIsbn(isbn));
    }


    @Transactional
    public void borrowBook(Long id){
        Book book = getBookById(id);
        book.borrowCopy();
    }

    @Transactional
    public void returnBook(Long id){
        Book book = getBookById(id);
        book.returnCopy();
    }

    @Transactional
    public Book deleteBook(Long id) {
        Book book = getBookById(id);
        book.archive();
        return book;
    }
}
