package ru.readinglist.shelf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.shared.exception.EntityNotFoundException;
import ru.readinglist.shared.exception.ServiceUnavailableException;
import ru.readinglist.shelf.client.UserServiceClient;
import ru.readinglist.shelf.dto.CreateShelfRequest;
import ru.readinglist.shelf.dto.ShelfResponse;
import ru.readinglist.shelf.mapper.ShelfMapper;
import ru.readinglist.shelf.repository.ShelfRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShelfService {

    private final ShelfRepository shelfRepository;
    private final ShelfMapper shelfMapper;
    private final UserServiceClient userServiceClient;

    @Transactional
    public ShelfResponse createShelf(CreateShelfRequest request) {

        // Validate user exists via REST call to user-service
        userServiceClient.getUserById(request.userId());

        // Validate parent shelf exists if specified
        if (request.parentId() != null) {
            shelfRepository.findById(request.parentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent shelf", request.parentId()));
        }

        var shelf = shelfMapper.toEntity(request);
        return shelfMapper.toResponse(shelfRepository.save(shelf));
    }

    public ShelfResponse getShelfById(UUID id) {
        return shelfRepository.findById(id)
                .map(shelfMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Shelf", id));
    }

    public List<ShelfResponse> getShelfsByUserId(UUID userId) {
        return shelfRepository.findByUserId(userId).stream()
                .map(shelfMapper::toResponse)
                .toList();
    }
}
