package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.Enums.BookCopyStatus;
import PersistenceLayer.Enums.InventoryOperationType;
import PersistenceLayer.Models.BookCopy;
import PersistenceLayer.Models.Employee;
import PersistenceLayer.Models.InventoryLog;
import PersistenceLayer.Repositories.BookCopyRepository;
import PersistenceLayer.Repositories.EmployeeRepository;
import PersistenceLayer.Repositories.InventoryLogRepository;
import PresentationLayer.DTOs.EmployeeDTO;
import PresentationLayer.DTOs.InventoryLogDTO;
import PresentationLayer.DTOs.InventoryLogRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryLogService {

    private final InventoryLogRepository inventoryLogRepo;
    private final BookCopyRepository bookCopyRepo;
    private final EmployeeRepository employeeRepo;

    @Transactional
    public InventoryLogDTO createLog(InventoryLogRequestDTO request) {
        BookCopy copy = bookCopyRepo.findById(request.getIdCopy())
                .orElseThrow(() -> new ResourceNotFoundException("Примірник книги не знайдено"));

        Employee employee = employeeRepo.findById(request.getIdEmployee())
                .orElseThrow(() -> new ResourceNotFoundException("Працівника не знайдено"));

        switch (request.getOperationType()) {
            case RECEIPT -> copy.setStatus(BookCopyStatus.AVAILABLE);
            case WRITE_OFF -> copy.setStatus(BookCopyStatus.WRITTEN_OFF);
            case LOST -> copy.setStatus(BookCopyStatus.LOST);
            case RESTORATION -> copy.setStatus(BookCopyStatus.IN_REPAIR);
        }
        bookCopyRepo.save(copy);

        InventoryLog log = InventoryLog.builder()
                .copy(copy)
                .employee(employee)
                .operationType(request.getOperationType())
                .operationDate(LocalDateTime.now())
                .comment(request.getComment())
                .isCancelled(false)
                .build();

        return convertToDTO(inventoryLogRepo.save(log));
    }

    @Transactional(readOnly = true)
    public List<InventoryLogDTO> getAllLogs() {
        return inventoryLogRepo.findAllWithRelations().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryLogDTO> getLogsByCopy(UUID idCopy) {
        return inventoryLogRepo.findByCopyIdCopy(idCopy).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryLogDTO cancelLog(UUID logId, UUID adminId, String reason) {
        InventoryLog log = inventoryLogRepo.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("Запис інвентаризації не знайдено"));

        if (log.getIsCancelled() != null && log.getIsCancelled()) {
            throw new InvalidDataException("Цей запис вже був скасований раніше!");
        }

        Employee admin = employeeRepo.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Адміністратора не знайдено"));

        log.setIsCancelled(true);
        log.setAdminCancelled(admin);
        log.setCancelReason(reason);

        BookCopy copy = log.getCopy();
        InventoryOperationType opType = log.getOperationType();

        if (opType == InventoryOperationType.WRITE_OFF ||
                opType == InventoryOperationType.LOST ||
                opType == InventoryOperationType.RESTORATION) {

            copy.setStatus(BookCopyStatus.AVAILABLE);

        } else if (opType == InventoryOperationType.RECEIPT) {
            copy.setStatus(BookCopyStatus.ARCHIVED);
        }

        return convertToDTO(inventoryLogRepo.save(log));
    }

    private InventoryLogDTO convertToDTO(InventoryLog log) {
        InventoryLogDTO dto = new InventoryLogDTO();
        dto.setIdInventoryLog(log.getIdInventoryLog());
        dto.setInventoryNumber(log.getCopy().getInventoryNumber());
        dto.setOperationType(log.getOperationType());
        dto.setOperationDate(log.getOperationDate());
        dto.setComment(log.getComment());
         dto.setIsCancelled(log.getIsCancelled());
         dto.setCancelReason(log.getCancelReason());

        if (log.getEmployee() != null) {
            EmployeeDTO empDto = new EmployeeDTO();
            empDto.setIdEmployee(log.getEmployee().getIdEmployee());
            empDto.setFullName(log.getEmployee().getFullName());
            empDto.setEmailLogin(log.getEmployee().getEmailLogin());
            empDto.setRole(log.getEmployee().getRole());
            empDto.setStatus(log.getEmployee().getStatus().name());
            dto.setEmployee(empDto);
        }

        return dto;
    }
}