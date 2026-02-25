package ru.readinglist.shelf.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.readinglist.shared.dto.ShelfDto;
import ru.readinglist.shelf.dto.CreateShelfRequest;
import ru.readinglist.shelf.dto.ShelfResponse;
import ru.readinglist.shelf.entity.Shelf;

@Mapper(componentModel = "spring")
public interface ShelfMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sortOrder", constant = "0")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isPublic", expression = "java(request.isPublic() != null ? request.isPublic() : true)")
    Shelf toEntity(CreateShelfRequest request);

    @Mapping(source = "public", target = "isPublic")
    ShelfResponse toResponse(Shelf shelf);

    @Mapping(source = "public", target = "isPublic")
    ShelfDto toDto(Shelf shelf);
}
