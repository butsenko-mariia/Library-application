package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.Enums.BookCopyStatus;
import PersistenceLayer.Enums.CheckoutStatus;
import PersistenceLayer.Enums.ReservationStatus;
import PersistenceLayer.Models.*;
import PersistenceLayer.Repositories.*;
import PresentationLayer.DTOs.CheckoutRequestDTO;
import PresentationLayer.DTOs.CheckoutResponseDTO;
import PresentationLayer.DTOs.ReturnRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CheckoutRepository checkoutRepo;
    private final BookCopyRepository bookCopyRepo;
    private final UserRepository userRepo;
    private final EmployeeRepository employeeRepo;
    private final ReservationRepository reservationRepo;

    @Transactional
    public CheckoutResponseDTO issueBook(CheckoutRequestDTO request) {
        User reader = userRepo.findById(request.getIdReader())
                .orElseThrow(() -> new ResourceNotFoundException("Читача не знайдено"));

        Employee employee = employeeRepo.findById(request.getIdEmployeeIssued())
                .orElseThrow(() -> new ResourceNotFoundException("Працівника бібліотеки не знайдено"));

        BookCopy copy = bookCopyRepo.findById(request.getIdBookCopy())
                .orElseThrow(() -> new ResourceNotFoundException("Примірник книги не знайдено"));

        List<Checkout> readerCheckouts = checkoutRepo.findByReaderIdReader(reader.getIdReader());
        boolean hasOverdueBooks = readerCheckouts.stream()
                .anyMatch(c -> c.getStatus() == CheckoutStatus.ACTIVE && c.getExpectedReturnDate().isBefore(LocalDate.now()));

        if (hasOverdueBooks) {
            throw new InvalidDataException("Видача заборонена: читач має протерміновані книги! Спочатку поверніть борги або сплатіть штраф.");
        }

        if (copy.getStatus() == BookCopyStatus.RESERVED) {
            Reservation activeReservation = reservationRepo.findByBookCopyIdCopyAndStatus(copy.getIdCopy(), ReservationStatus.RESERVED)
                    .orElseThrow(() -> new InvalidDataException("Системна помилка: примірник заброньований, але запис не знайдено"));

            if (!activeReservation.getReader().getIdReader().equals(reader.getIdReader())) {
                throw new InvalidDataException("Відмова: Цей примірник заброньований ІНШИМ читачем!");
            }

            activeReservation.setStatus(ReservationStatus.ISSUED);
            reservationRepo.save(activeReservation);

        } else if (copy.getStatus() != BookCopyStatus.AVAILABLE) {
            throw new InvalidDataException("Цей примірник книги зараз недоступний для видачі!");
        }

        copy.setStatus(BookCopyStatus.LOANED);
        bookCopyRepo.save(copy);

        Checkout checkout = Checkout.builder()
                .copy(copy)
                .reader(reader)
                .employeeIssued(employee)
                .issueDate(LocalDateTime.now())
                .expectedReturnDate(LocalDate.now().plusDays(request.getLoanDays()))
                .status(CheckoutStatus.ACTIVE)
                .isCancelled(false)
                .build();

        return convertToResponseDTO(checkoutRepo.save(checkout));
    }

    @Transactional
    public CheckoutResponseDTO returnBook(UUID checkoutId, ReturnRequestDTO request) {
        Checkout checkout = checkoutRepo.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Запис про видачу не знайдено"));

        if (checkout.getStatus() == CheckoutStatus.RETURNED) {
            throw new InvalidDataException("Ця книга вже була повернена раніше!");
        }

        Employee employee = employeeRepo.findById(request.getIdEmployeeReceived())
                .orElseThrow(() -> new ResourceNotFoundException("Працівника, який приймає книгу, не знайдено"));

        BookCopy copy = checkout.getCopy();
        copy.setStatus(BookCopyStatus.AVAILABLE);
        bookCopyRepo.save(copy);

        checkout.setActualReturnDate(LocalDate.now());
        checkout.setEmployeeReceived(employee);
        checkout.setStatus(CheckoutStatus.RETURNED);

        return convertToResponseDTO(checkoutRepo.save(checkout));
    }


    public List<CheckoutResponseDTO> getAllCheckouts() {
        return checkoutRepo.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<CheckoutResponseDTO> getReaderCheckouts(UUID readerId) {
        return checkoutRepo.findByReaderIdReader(readerId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CheckoutResponseDTO cancelCheckout(UUID checkoutId, UUID adminId, String reason) {
        Checkout checkout = checkoutRepo.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Запис про видачу не знайдено"));

        if (checkout.getIsCancelled() != null && checkout.getIsCancelled()) {
            throw new InvalidDataException("Ця видача вже була скасована раніше!");
        }

        Employee admin = employeeRepo.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Адміністратора не знайдено"));


        if (checkout.getStatus() == CheckoutStatus.ACTIVE || checkout.getStatus() == CheckoutStatus.OVERDUE) {
            BookCopy copy = checkout.getCopy();
            copy.setStatus(BookCopyStatus.AVAILABLE);
            bookCopyRepo.save(copy);
        }

        checkout.setIsCancelled(true);
        checkout.setStatus(CheckoutStatus.DELETED);
        checkout.setAdminCancelled(admin);
        checkout.setCancelReason(reason);

        return convertToResponseDTO(checkoutRepo.save(checkout));
    }

    private CheckoutResponseDTO convertToResponseDTO(Checkout checkout) {
        CheckoutResponseDTO dto = new CheckoutResponseDTO();
        dto.setIdCheckout(checkout.getIdCheckout());
        dto.setBookTitle(checkout.getCopy().getBook().getTitle());
        dto.setBookCopyId(checkout.getCopy().getIdCopy());
        dto.setIssueDate(checkout.getIssueDate());
        dto.setExpectedReturnDate(checkout.getExpectedReturnDate());
        dto.setStatus(checkout.getStatus().name());

        dto.setIsCancelled(checkout.getIsCancelled());
        dto.setCancelReason(checkout.getCancelReason());
        if (checkout.getAdminCancelled() != null) {
            dto.setAdminCancelledName(checkout.getAdminCancelled().getFullName());
        }
        return dto;
    }
}