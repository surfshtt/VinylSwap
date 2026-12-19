package by.fk8ght.task.vinyl.controller;

import by.fk8ght.task.vinyl.model.dto.CreateVinylDTO;
import by.fk8ght.task.vinyl.model.dto.VinylDTO;
import by.fk8ght.task.vinyl.model.entity.Genre;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RequestMapping("api/vinyl")
public interface VinylApi {
    @GetMapping
    ResponseEntity<Page<VinylDTO>> getCatalog(@RequestParam(defaultValue = "") String search,
                                              @RequestParam(required = false) Genre genre,
                                              @RequestParam(defaultValue = "0") int page, Principal principal);

    @GetMapping("/mine")
    @SecurityRequirement(name = "jwt")
    ResponseEntity<List<VinylDTO>> getCollection(Principal principal);

    @PostMapping
    @SecurityRequirement(name = "jwt")
    ResponseEntity<VinylDTO> saveVinyl(@Valid @RequestBody CreateVinylDTO dto, Principal principal);

    @PatchMapping("/{id}")
    @SecurityRequirement(name = "jwt")
    ResponseEntity<Void> updateListing(@PathVariable long id, @RequestParam boolean listed, Principal principal);
}
