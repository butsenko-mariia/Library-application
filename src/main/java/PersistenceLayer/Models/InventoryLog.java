package PersistenceLayer.Models;

import PersistenceLayer.Enums.InventoryOperationType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventory_log")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_inventory_log", updatable = false, nullable = false)
    private UUID idInventoryLog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_copy", nullable = false)
    private BookCopy copy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_employee", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 50)
    private InventoryOperationType operationType;

    @Column(name = "operation_date", nullable = false, updatable = false)
    private LocalDateTime operationDate;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "is_cancelled", nullable = false)
    @Builder.Default
    private Boolean isCancelled = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin_cancelled")
    private Employee adminCancelled;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

}