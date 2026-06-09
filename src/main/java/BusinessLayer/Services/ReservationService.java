package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.Enums.BookCopyStatus;
import PersistenceLayer.Enums.ReservationStatus;
import PersistenceLayer.Models.Book;
import PersistenceLayer.Models.BookCopy;
import PersistenceLayer.Models.Reservation;
import PersistenceLayer.Models.User;
import PersistenceLayer.Repositories.BookRepository;
import PersistenceLayer.Repositories.ReservationRepository;
import PersistenceLayer.Repositories.UserRepository;
import PresentationLayer.DTOs.ReservationRequestDTO;
import PresentationLayer.DTOs.ReservationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepo;
    private final BookRepository bookRepo;
    private final UserRepository userRepo;

    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request, UUID readerId) {
        Book book = bookRepo.findById(request.getIdBook())
                .orElseThrow(() -> new ResourceNotFoundException("Книгу не знайдено"));

        User reader = userRepo.findById(readerId)
                .orElseThrow(() -> new ResourceNotFoundException("Читача не знайдено"));

        BookCopy availableCopy = book.getCopies().stream()
                .filter(copy -> copy.getStatus() == BookCopyStatus.AVAILABLE)
                .findFirst()
                .orElseThrow(() -> new InvalidDataException("Наразі немає вільних примірників цієї книги. Спробуйте пізніше."));

        availableCopy.setStatus(BookCopyStatus.RESERVED);

        Reservation reservation = Reservation.builder()
                .bookCopy(availableCopy)
                .reader(reader)
                .reservationDate(request.getReservationDate() != null ? request.getReservationDate() : LocalDateTime.now())
                .status(ReservationStatus.RESERVED)
                .build();

        return convertToResponseDTO(reservationRepo.save(reservation));
    }

    public List<ReservationResponseDTO> getAllReservations() {
        return reservationRepo.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationResponseDTO> getReservationsByReader(UUID readerId) {
        return reservationRepo.findByReaderIdReader(readerId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelReservation(UUID id) {
        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Бронювання не знайдено"));

        if (reservation.getStatus() == ReservationStatus.RESERVED) {
            BookCopy copy = reservation.getBookCopy();
            copy.setStatus(BookCopyStatus.AVAILABLE);
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepo.save(reservation);
    }

    private ReservationResponseDTO convertToResponseDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(reservation.getIdReservation());
        dto.setIdBookCopy(reservation.getBookCopy().getIdCopy());
        dto.setBookTitle(reservation.getBookCopy().getBook().getTitle());
        dto.setIdReader(reservation.getReader().getIdReader());
        dto.setReaderFullName(reservation.getReader().getFullName());
        dto.setReservationDate(reservation.getReservationDate());
        dto.setStatus(reservation.getStatus().name());
        return dto;
    }
}