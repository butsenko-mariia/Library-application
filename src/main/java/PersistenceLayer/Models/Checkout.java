package PersistenceLayer.Models;

import PersistenceLayer.Enums.CheckoutStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "checkouts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Checkout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_checkout", updatable = false, nullable = false)
    private UUID idCheckout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_copy", nullable = false)
    private BookCopy copy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reader", nullable = false)
    private User reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_employee_issued", nullable = false)
    private Employee employeeIssued;

    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

    @Column(name = "expected_return_date", nullable = false)
    private LocalDate expectedReturnDate;

    @Column(name = "actual_return_date")
    private LocalDate actualReturnDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CheckoutStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_employee_received")
    private Employee employeeReceived;

    @Column(name = "is_cancelled", nullable = false)
    private Boolean isCancelled = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin_cancelled")
    private Employee adminCancelled;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;
}