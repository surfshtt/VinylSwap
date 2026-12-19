package by.fk8ght.task.vinyl.controller.impl;

import by.fk8ght.task.vinyl.controller.VinylApi;
import by.fk8ght.task.vinyl.model.dto.CreateVinylDTO;
import by.fk8ght.task.vinyl.model.dto.VinylDTO;
import by.fk8ght.task.vinyl.model.entity.Genre;
import by.fk8ght.task.vinyl.service.VinylService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RequiredArgsConstructor
@RestController
public class VinylController implements VinylApi {
    private final VinylService vinylService;

    @Override
    public ResponseEntity<Page<VinylDTO>> getCatalog(String search, Genre genre, int page, Principal principal) {
        String username = principal == null ? "" : principal.getName();
        return ResponseEntity.ok(vinylService.getCatalog(username, search, genre, page));
    }

    @Override
    public ResponseEntity<List<VinylDTO>> getCollection(Principal principal) {
        return ResponseEntity.ok(vinylService.getCollection(principal.getName()));
    }

    @Override
    public ResponseEntity<VinylDTO> saveVinyl(CreateVinylDTO dto, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vinylService.save(dto, principal.getName()));
    }

    @Override
    public ResponseEntity<Void> updateListing(long id, boolean listed, Principal principal) {
        vinylService.updateListing(id, listed, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
