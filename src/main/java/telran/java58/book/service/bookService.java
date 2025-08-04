package telran.java58.book.service;

import telran.java58.book.dto.AuthorDto;
import telran.java58.book.dto.BookDto;

public interface bookService {
    void addBook(BookDto book);

    BookDto getBook(String isbn);

    BookDto deleteBook(String isbn);

    BookDto updateBook(String isbn, String title);

    Iterable<BookDto> findBooksByAuthor(String authorName);

    Iterable<BookDto> findBooksByPublisher(String publisherName);

    Iterable<AuthorDto> findBookAuthors(String isbn);

    Iterable<String> findPublishersByAuthor(String authorName);

    AuthorDto removeAuthor(String authorName);
}
