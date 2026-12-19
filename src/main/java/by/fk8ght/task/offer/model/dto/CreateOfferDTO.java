package by.fk8ght.task.offer.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateOfferDTO {
    @NotNull
    @Positive
    private Long offeredId;
    @NotNull
    @Positive
    private Long requestedId;
}
