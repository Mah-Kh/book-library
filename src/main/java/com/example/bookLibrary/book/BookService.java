package com.example.bookLibrary.book;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public void registerBook(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw DuplicateIsbnException.forIsbn(book.getIsbn());
        }
        bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> BookNotFoundException.byId(id));
    }

    @Transactional(readOnly = true)
    public Book getByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> BookNotFoundException.byIsbn(isbn));
    }


    @Transactional
    public void borrowBook(Long id){
        Book book = getById(id);
        book.borrowCopy();
    }

    @Transactional
    public void returnBook(Long id){
        Book book = getById(id);
        book.returnCopy();
    }
}
