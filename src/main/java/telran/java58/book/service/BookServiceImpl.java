package telran.java58.book.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import telran.java58.book.dao.AuthorRepository;
import telran.java58.book.dao.BookRepository;
import telran.java58.book.dao.PublisherRepository;
import telran.java58.book.dto.AuthorDto;
import telran.java58.book.dto.BookDto;
import telran.java58.book.dto.exceptions.EntityExistsException;
import telran.java58.book.dto.exceptions.NotFoundException;
import telran.java58.book.model.Author;
import telran.java58.book.model.Book;
import telran.java58.book.model.Publisher;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements bookService {
    private final ModelMapper modelMapper;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    @Override
    @Transactional
    public void addBook(BookDto bookDto) {
        if (bookRepository.existsById(bookDto.getIsbn())) {
            throw new EntityExistsException();
        }
        Publisher publisher = publisherRepository.findById(bookDto.getPublisher())
                .orElseGet(() -> publisherRepository.save(new Publisher(bookDto.getPublisher())));
        Set<Author> authors = bookDto.getAuthors().stream()
                .map(a -> authorRepository.findById(a.getAuthorName())
                        .orElseGet(() -> authorRepository.save(new Author(a.getAuthorName(), a.getBirthDate()))))
                .collect(Collectors.toSet());
        Book book = new Book(bookDto.getIsbn(), bookDto.getTitle(), authors, publisher);
        bookRepository.save(book);
    }

    @Override
    public BookDto getBook(String isbn) {
        Book book = bookRepository.findById(isbn).orElseThrow(NotFoundException::new);
        return modelMapper.map(book, BookDto.class);
    }

    @Override
    @Transactional
    public BookDto deleteBook(String isbn) {
        Book book = bookRepository.findById(isbn).orElseThrow(NotFoundException::new);
        bookRepository.delete(book);
        return modelMapper.map(book, BookDto.class);
    }

    @Override
    @Transactional
    public BookDto updateBook(String isbn, String title) {
        Book book = bookRepository.findById(isbn).orElseThrow(NotFoundException::new);
        if (title != null) {
            book.setTitle(title);
        }
        return modelMapper.map(book, BookDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public Iterable<BookDto> findBooksByAuthor(String authorName) {
        return bookRepository.findBookByAuthorsAuthorName(authorName)
                .map(b -> modelMapper.map(b, BookDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Iterable<BookDto> findBooksByPublisher(String publisherName) {
        return bookRepository.findBookByPublisherPublisherName(publisherName)
                .map(b -> modelMapper.map(b, BookDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Iterable<AuthorDto> findBookAuthors(String isbn) {
        Book book = bookRepository.findById(isbn).orElseThrow(NotFoundException::new);
        return book.getAuthors().stream()
                .map(a -> modelMapper.map(a, AuthorDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Iterable<String> findPublishersByAuthor(String authorName) {
        Iterable<BookDto> books = findBooksByAuthor(authorName);
        Set<String> publishers = new HashSet<>();
        books.forEach(b -> publishers.add(b.getPublisher()));
        return publishers;
    }

    @Override
    @Transactional
    public AuthorDto removeAuthor(String authorName) {
        Author author = authorRepository.findById(authorName).orElseThrow(NotFoundException::new);
//        author.getBooks().forEach(book -> book.getAuthors().remove(author));
//        author.getBooks().clear();
        authorRepository.deleteById(authorName);
        bookRepository.removeAuthorByAuthorsAuthorName(authorName); //TODO CHECK HOW NOT TO DELETE THE ENTIRE BOOK
        return modelMapper.map(author, AuthorDto.class);
    }
}
