package by.fk8ght.task.vinyl.service;

import by.fk8ght.task.vinyl.model.dto.CreateVinylDTO;
import by.fk8ght.task.vinyl.model.dto.VinylDTO;
import by.fk8ght.task.vinyl.model.entity.Genre;
import org.springframework.data.domain.Page;

import java.util.List;

public interface VinylService {
    Page<VinylDTO> getCatalog(String username, String search, Genre genre, int page);
    List<VinylDTO> getCollection(String username);
    VinylDTO save(CreateVinylDTO dto, String username);
    void updateListing(long id, boolean listed, String username);
}
