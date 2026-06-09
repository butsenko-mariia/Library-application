package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.BookSpecification;
import PersistenceLayer.Enums.BookCopyStatus;
import PersistenceLayer.Enums.BookStatus;
import PersistenceLayer.Enums.UserStatus;
import PersistenceLayer.Models.Book;
import PersistenceLayer.Models.User;
import PersistenceLayer.Repositories.AuthorRepository;
import PersistenceLayer.Repositories.BookRepository;
import PersistenceLayer.Repositories.CategoryRepository;
import PersistenceLayer.Repositories.GenreRepository;
import PresentationLayer.DTOs.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepo;
    private final AuthorRepository authorRepo;
    private final GenreRepository genreRepo;
    private final CategoryRepository categoryRepo;

    @Transactional
    public BookDTO createBook(BookRequestDTO request) {
        if (request.getIsbn() != null && bookRepo.existsByIsbn(request.getIsbn())) {
            throw new InvalidDataException("Книга з таким ISBN вже існує!");
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .publishYear(request.getPublishYear())
                .publisher(request.getPublisher())
                .isbn(request.getIsbn())
                .annotation(request.getAnnotation())
                .authors(new HashSet<>(authorRepo.findAllById(request.getAuthorIds())))
                .genres(new HashSet<>(genreRepo.findAllById(request.getGenreIds())))
                .categories(categoryRepo.findAllById(request.getCategoryIds()))
                .imageUrl(request.getImageUrl())
                .status(BookStatus.ACTIVE)
                .build();

        return convertToDTO(bookRepo.save(book));
    }

    public Page<BookDTO> getAllBooks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookRepo.findAll(pageable)
                .map(this::convertToDTO);
    }

    public BookDTO getBookById(UUID id) {
        Book book = bookRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книгу не знайдено"));
        return convertToDTO(book);
    }

    public List<BookDTO> searchBooksByTitle(String title) {
        return bookRepo.findDistinctByTitleContainingIgnoreCaseOrAuthorsFullNameContainingIgnoreCase(title, title)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookDTO updateBook(UUID id, BookRequestDTO request) {
        Book book = bookRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книгу не знайдено"));

        if (!book.getIsbn().equals(request.getIsbn()) && bookRepo.existsByIsbn(request.getIsbn())) {
            throw new InvalidDataException("Цей ISBN вже використовується іншою книгою!");
        }

        book.setTitle(request.getTitle());
        book.setPublishYear(request.getPublishYear());
        book.setPublisher(request.getPublisher());
        book.setIsbn(request.getIsbn());
        book.setAnnotation(request.getAnnotation());
        book.setImageUrl(request.getImageUrl());
        book.setAuthors(new HashSet<>(authorRepo.findAllById(request.getAuthorIds())));
        book.setGenres(new HashSet<>(genreRepo.findAllById(request.getGenreIds())));
        book.setCategories(categoryRepo.findAllById(request.getCategoryIds()));

        return convertToDTO(bookRepo.save(book));
    }

    @Transactional
    public void changeBookStatus(UUID idBook, BookStatus newStatus) {
        Book book = bookRepo.findById(idBook)
                .orElseThrow(() -> new ResourceNotFoundException("Книгу з ID " + idBook + " не знайдено"));
        book.setStatus(newStatus);
        bookRepo.save(book);
    }

    @Transactional
    public void deleteBook(UUID id) {
        Book book = bookRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книгу не знайдено"));
        book.setStatus(BookStatus.ARCHIVED); // М'яке видалення
        bookRepo.save(book);
    }

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setIdBook(book.getIdBook());
        dto.setTitle(book.getTitle());
        dto.setPublishYear(book.getPublishYear());
        dto.setPublisher(book.getPublisher());
        dto.setIsbn(book.getIsbn());
        dto.setAnnotation(book.getAnnotation());
        dto.setStatus(book.getStatus().name());
        dto.setImageUrl(book.getImageUrl());

        if (book.getCopies() != null) {
            int availableCount = (int) book.getCopies().stream()
                    .filter(copy -> copy.getStatus() == BookCopyStatus.AVAILABLE)
                    .count();
            dto.setAvailableCopies(availableCount);
        } else {
            dto.setAvailableCopies(0);
        }

        // Мапимо Авторів (з Author у AuthorDTO)
        if (book.getAuthors() != null) {
            dto.setAuthors(book.getAuthors().stream().map(author -> {
                AuthorDTO aDto = new AuthorDTO();
                aDto.setIdAuthor(author.getIdAuthor());
                aDto.setFullName(author.getFullName());
                aDto.setImageUrl(author.getImageUrl());
                aDto.setAnnotation(author.getAnnotation());
                return aDto;
            }).collect(Collectors.toSet()));
        }

        // Мапимо Жанри (з Genre у GenreDTO)
        if (book.getGenres() != null) {
            dto.setGenres(book.getGenres().stream().map(genre -> {
                GenreDTO gDto = new GenreDTO();
                gDto.setIdGenre(genre.getIdGenre());
                gDto.setName(genre.getName());
                gDto.setImageUrl(genre.getImageUrl());
                gDto.setAnnotation(genre.getAnnotation());
                return gDto;
            }).collect(Collectors.toSet()));
        }

        if (book.getCategories() != null) {
            dto.setCategories(book.getCategories().stream().map(cat -> {
                CategoryDTO cDto = new CategoryDTO();
                cDto.setIdCategory(cat.getIdCategory());
                cDto.setName(cat.getName());
                cDto.setImageUrl(cat.getImageUrl());
                cDto.setAnnotation(cat.getAnnotation());
                return cDto;
            }).collect(Collectors.toSet()));
        }

        return dto;
    }

    public Page<BookDTO> filterBooks(String title, UUID authorId, UUID genreId, UUID categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Specification<Book> spec = Specification.where(BookSpecification.titleContains(title))
                .and(BookSpecification.hasAuthor(authorId))
                .and(BookSpecification.hasGenre(genreId))
                .and(BookSpecification.hasCategory(categoryId));

        return bookRepo.findAll(spec, pageable)
                .map(this::convertToDTO);
    }
}