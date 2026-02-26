package ru.readinglist.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.readinglist.catalog.dto.BookResponse;
import ru.readinglist.catalog.dto.CreateBookRequest;
import ru.readinglist.catalog.entity.Book;

@Mapper(componentModel = "spring")
public interface BookMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    Book toEntity(CreateBookRequest request);

    @Mapping(target = "approvalStatus", expression = "java(book.getApprovalStatus().name())")
    BookResponse toResponse(Book book);
}
