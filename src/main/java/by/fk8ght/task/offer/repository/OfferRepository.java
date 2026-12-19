package by.fk8ght.task.offer.repository;

import by.fk8ght.task.offer.model.entity.Offer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    @EntityGraph(attributePaths = {"offered", "requested"})
    @Query("select o from Offer o where o.sender = :username or o.recipient = :username order by o.id desc")
    List<Offer> getOffers(String username);

    @Query("""
            select count(o) > 0 from Offer o where o.status = 'PENDING'
            and o.offered.id in :ids and o.requested.id in :ids
            """)
    boolean existsPendingOffer(List<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select o from Offer o where o.status = 'PENDING'
            and (o.offered.id in :ids or o.requested.id in :ids) order by o.id
            """)
    List<Offer> lockPendingOffers(List<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Offer o where o.id = :id")
    Optional<Offer> lockById(long id);

    @Query("select o.offered.id as offeredId, o.requested.id as requestedId from Offer o where o.id = :id")
    Optional<VinylPair> getPair(long id);

    interface VinylPair {
        long getOfferedId();
        long getRequestedId();
    }
}
