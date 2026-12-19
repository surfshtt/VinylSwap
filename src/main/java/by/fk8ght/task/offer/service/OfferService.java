package by.fk8ght.task.offer.service;

import by.fk8ght.task.offer.model.dto.CreateOfferDTO;
import by.fk8ght.task.offer.model.dto.OfferDTO;

import java.util.List;

public interface OfferService {
    List<OfferDTO> getOffers(String username);
    OfferDTO save(CreateOfferDTO dto, String username);
    void accept(long id, String username);
    void decline(long id, String username);
    void cancel(long id, String username);
}
