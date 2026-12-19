package by.fk8ght.task.vinyl.service.impl;

import by.fk8ght.task.exception.BadRequestException;
import by.fk8ght.task.exception.ForbiddenException;
import by.fk8ght.task.exception.NotFoundException;
import by.fk8ght.task.offer.model.entity.OfferStatus;
import by.fk8ght.task.offer.repository.OfferRepository;
import by.fk8ght.task.vinyl.model.dto.CreateVinylDTO;
import by.fk8ght.task.vinyl.model.dto.VinylDTO;
import by.fk8ght.task.vinyl.model.entity.Genre;
import by.fk8ght.task.vinyl.model.entity.Vinyl;
import by.fk8ght.task.vinyl.model.mapper.VinylMapper;
import by.fk8ght.task.vinyl.repository.VinylRepository;
import by.fk8ght.task.vinyl.service.VinylService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;
import java.util.Locale;

@RequiredArgsConstructor
@Service
public class VinylServiceImpl implements VinylService {
    private final VinylRepository repository;
    private final OfferRepository offerRepository;
    private final VinylMapper mapper;

    @Override
    public Page<VinylDTO> getCatalog(String username, String search, Genre genre, int page) {
        if (page < 0 || search.length() > 200) {
            throw new BadRequestException("Проверьте параметры поиска");
        }
        PageRequest pageable = PageRequest.of(page, 12, Sort.Direction.DESC, "id");
        return repository.getCatalog(username, search.strip().toLowerCase(Locale.ROOT), genre, pageable).map(mapper::toDto);
    }

    @Override
    public List<VinylDTO> getCollection(String username) {
        return repository.findAllByOwnerOrderByIdDesc(username).stream().map(mapper::toDto).toList();
    }

    @Transactional
    @Override
    public VinylDTO save(CreateVinylDTO dto, String username) {
        if (dto.getReleaseYear() > Year.now().getValue()) {
            throw new BadRequestException("Год выпуска не может быть в будущем");
        }
        Vinyl vinyl = mapper.toEntity(dto, username);
        vinyl.setArtist(dto.getArtist().strip());
        vinyl.setTitle(dto.getTitle().strip());
        return mapper.toDto(repository.save(vinyl));
    }

    @Transactional
    @Override
    public void updateListing(long id, boolean listed, String username) {
        Vinyl vinyl = repository.lockByIds(List.of(id)).stream().findFirst()
                .orElseThrow(() -> new NotFoundException("Пластинка не найдена"));
        if (!vinyl.getOwner().equals(username)) {
            throw new ForbiddenException("Это чужая пластинка");
        }
        vinyl.setListed(listed);
        if (!listed) {
            offerRepository.lockPendingOffers(List.of(id)).forEach(offer -> offer.setStatus(OfferStatus.EXPIRED));
        }
    }
}
