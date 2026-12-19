package by.fk8ght.task.vinyl.model.mapper;

import by.fk8ght.task.vinyl.model.dto.CreateVinylDTO;
import by.fk8ght.task.vinyl.model.dto.VinylDTO;
import by.fk8ght.task.vinyl.model.entity.Vinyl;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VinylMapper {
    VinylDTO toDto(Vinyl vinyl);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "listed", constant = "true")
    @Mapping(target = "owner", source = "username")
    Vinyl toEntity(CreateVinylDTO dto, String username);
}
