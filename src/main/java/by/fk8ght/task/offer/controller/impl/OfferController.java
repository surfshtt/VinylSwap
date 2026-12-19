package by.fk8ght.task.offer.controller.impl;

import by.fk8ght.task.offer.controller.OfferApi;
import by.fk8ght.task.offer.model.dto.CreateOfferDTO;
import by.fk8ght.task.offer.model.dto.OfferDTO;
import by.fk8ght.task.offer.service.OfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class OfferController implements OfferApi {
    private final OfferService offerService;

    @Override
    public ResponseEntity<List<OfferDTO>> getOffers(Principal principal) {
        return ResponseEntity.ok(offerService.getOffers(principal.getName()));
    }

    @Override
    public ResponseEntity<OfferDTO> saveOffer(CreateOfferDTO dto, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.save(dto, principal.getName()));
    }

    @Override
    public ResponseEntity<Void> accept(long id, Principal principal) {
        offerService.accept(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> decline(long id, Principal principal) {
        offerService.decline(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> cancel(long id, Principal principal) {
        offerService.cancel(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
