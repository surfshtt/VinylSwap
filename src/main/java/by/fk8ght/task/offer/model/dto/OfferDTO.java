package by.fk8ght.task.offer.model.dto;

import by.fk8ght.task.offer.model.entity.OfferStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OfferDTO {
    private long id;
    private AlbumDTO offered;
    private AlbumDTO requested;
    private String sender;
    private String recipient;
    private OfferStatus status;
    private LocalDateTime createdAt;
}
