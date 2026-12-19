package by.fk8ght.task.offer.model.mapper;

import by.fk8ght.task.offer.model.dto.OfferDTO;
import by.fk8ght.task.offer.model.entity.Offer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OfferMapper {
    OfferDTO toDto(Offer offer);
}
