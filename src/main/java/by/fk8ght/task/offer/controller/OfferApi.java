package by.fk8ght.task.offer.controller;

import by.fk8ght.task.offer.model.dto.CreateOfferDTO;
import by.fk8ght.task.offer.model.dto.OfferDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RequestMapping("api/offer")
@SecurityRequirement(name = "jwt")
public interface OfferApi {
    @GetMapping
    ResponseEntity<List<OfferDTO>> getOffers(Principal principal);

    @PostMapping
    ResponseEntity<OfferDTO> saveOffer(@Valid @RequestBody CreateOfferDTO dto, Principal principal);

    @PatchMapping("/{id}/accept")
    ResponseEntity<Void> accept(@PathVariable long id, Principal principal);

    @PatchMapping("/{id}/decline")
    ResponseEntity<Void> decline(@PathVariable long id, Principal principal);

    @PatchMapping("/{id}/cancel")
    ResponseEntity<Void> cancel(@PathVariable long id, Principal principal);
}
