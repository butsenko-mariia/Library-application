package PresentationLayer.DTOs;

import lombok.Data;

@Data
public class CancelCheckoutRequestDTO {
    private String cancelReason;
}