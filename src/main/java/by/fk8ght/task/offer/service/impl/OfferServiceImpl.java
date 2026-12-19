package by.fk8ght.task.offer.service.impl;

import by.fk8ght.task.exception.BadRequestException;
import by.fk8ght.task.exception.ConflictException;
import by.fk8ght.task.exception.ForbiddenException;
import by.fk8ght.task.exception.NotFoundException;
import by.fk8ght.task.offer.model.dto.CreateOfferDTO;
import by.fk8ght.task.offer.model.dto.OfferDTO;
import by.fk8ght.task.offer.model.entity.Offer;
import by.fk8ght.task.offer.model.entity.OfferStatus;
import by.fk8ght.task.offer.model.mapper.OfferMapper;
import by.fk8ght.task.offer.repository.OfferRepository;
import by.fk8ght.task.offer.service.OfferService;
import by.fk8ght.task.vinyl.model.entity.Vinyl;
import by.fk8ght.task.vinyl.repository.VinylRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {
    private final OfferRepository repository;
    private final VinylRepository vinylRepository;
    private final OfferMapper mapper;

    @Override
    public List<OfferDTO> getOffers(String username) {
        return repository.getOffers(username).stream().map(mapper::toDto).toList();
    }

    @Transactional
    @Override
    public OfferDTO save(CreateOfferDTO dto, String username) {
        if (dto.getOfferedId().equals(dto.getRequestedId())) {
            throw new BadRequestException("Выберите две разные пластинки");
        }
        List<Long> ids = List.of(dto.getOfferedId(), dto.getRequestedId());
        List<Vinyl> vinyls = vinylRepository.lockByIds(ids);
        Vinyl offered = getVinyl(vinyls, dto.getOfferedId());
        Vinyl requested = getVinyl(vinyls, dto.getRequestedId());
        checkOwner(offered.getOwner(), username);
        if (requested.getOwner().equals(username)) {
            throw new BadRequestException("Это ваша пластинка");
        }
        if (!offered.isListed() || !requested.isListed()) {
            throw new ConflictException("Пластинка больше не участвует в обмене");
        }
        if (repository.existsPendingOffer(ids)) {
            throw new ConflictException("Такое предложение уже есть в обменах");
        }

        Offer offer = new Offer();
        offer.setSender(username);
        offer.setRecipient(requested.getOwner());
        offer.setOffered(offered);
        offer.setRequested(requested);
        offer.setStatus(OfferStatus.PENDING);
        offer.setCreatedAt(LocalDateTime.now());
        return mapper.toDto(repository.save(offer));
    }

    @Transactional
    @Override
    public void accept(long id, String username) {
        OfferRepository.VinylPair pair = repository.getPair(id)
                .orElseThrow(() -> new NotFoundException("Предложение не найдено"));
        List<Long> ids = List.of(pair.getOfferedId(), pair.getRequestedId());
        // Сначала блокируем пластинки по id, потом заявки в том же порядке
        vinylRepository.lockByIds(ids);
        List<Offer> pending = repository.lockPendingOffers(ids);
        Offer offer = pending.stream().filter(item -> item.getId() == id).findFirst()
                .orElseThrow(() -> new ConflictException("Предложение уже закрыто"));
        checkOwner(offer.getRecipient(), username);

        transfer(offer.getOffered(), offer.getSender(), offer.getRecipient());
        transfer(offer.getRequested(), offer.getRecipient(), offer.getSender());
        pending.forEach(item -> item.setStatus(OfferStatus.EXPIRED));
        offer.setStatus(OfferStatus.ACCEPTED);
    }

    @Transactional
    @Override
    public void decline(long id, String username) {
        Offer offer = getPendingOffer(id);
        checkOwner(offer.getRecipient(), username);
        offer.setStatus(OfferStatus.DECLINED);
    }

    @Transactional
    @Override
    public void cancel(long id, String username) {
        Offer offer = getPendingOffer(id);
        checkOwner(offer.getSender(), username);
        offer.setStatus(OfferStatus.CANCELLED);
    }

    private Offer getPendingOffer(long id) {
        Offer offer = repository.lockById(id).orElseThrow(() -> new NotFoundException("Предложение не найдено"));
        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new ConflictException("Предложение уже закрыто");
        }
        return offer;
    }

    private Vinyl getVinyl(List<Vinyl> vinyls, long id) {
        return vinyls.stream().filter(vinyl -> vinyl.getId() == id).findFirst()
                .orElseThrow(() -> new NotFoundException("Пластинка не найдена"));
    }

    private void checkOwner(String owner, String username) {
        if (!owner.equals(username)) {
            throw new ForbiddenException("Действие недоступно");
        }
    }

    private void transfer(Vinyl vinyl, String owner, String newOwner) {
        if (!vinyl.isListed() || !vinyl.getOwner().equals(owner)) {
            throw new ConflictException("Пластинка больше недоступна");
        }
        vinyl.setOwner(newOwner);
        vinyl.setListed(false);
    }
}
