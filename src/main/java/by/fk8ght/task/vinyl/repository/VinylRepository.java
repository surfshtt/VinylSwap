package by.fk8ght.task.vinyl.repository;

import by.fk8ght.task.vinyl.model.entity.Genre;
import by.fk8ght.task.vinyl.model.entity.Vinyl;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VinylRepository extends JpaRepository<Vinyl, Long> {
    @Query("""
            select v from Vinyl v
            where v.listed = true and v.owner <> :username
              and (:genre is null or v.genre = :genre)
              and locate(lower(:search), lower(concat(v.artist, ' ', v.title))) > 0
            """)
    Page<Vinyl> getCatalog(String username, String search, Genre genre, Pageable pageable);

    List<Vinyl> findAllByOwnerOrderByIdDesc(String owner);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vinyl v where v.id in :ids order by v.id")
    List<Vinyl> lockByIds(List<Long> ids);
}
