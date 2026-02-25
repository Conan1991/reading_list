package ru.readinglist.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.shared.dto.UserDto;
import ru.readinglist.shared.exception.DuplicateEntityException;
import ru.readinglist.shared.exception.EntityNotFoundException;
import ru.readinglist.user.dto.CreateUserRequest;
import ru.readinglist.user.dto.UserResponse;
import ru.readinglist.user.entity.User;
import ru.readinglist.user.mapper.UserMapper;
import ru.readinglist.user.repository.UserRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Collect all duplicate violations at once using Stream API
        List<String> violations = Stream.of(
                userRepository.existsByUsername(request.username()) ? "Username '%s' already taken".formatted(request.username()) : null,
                userRepository.existsByEmail(request.email()) ? "Email '%s' already registered".formatted(request.email()) : null
        ).filter(java.util.Objects::nonNull).toList();

        if (!violations.isEmpty()) {
            throw new DuplicateEntityException(String.join("; ", violations));
        }

        User user = userMapper.toEntity(request);
        user.setPasswordHash(request.password());

        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse getUserById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public UserDto getUserDtoById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
