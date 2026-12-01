package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dto.UserMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(UserDto dto) {
        // Проверка обязательных полей
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new BadRequestException("Имя не может быть пустым");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new BadRequestException("Email не может быть пустым");
        }
        // Простая проверка формата email
        if (!dto.getEmail().contains("@")) {
            throw new BadRequestException("Email должен содержать @");
        }
        // Проверка дубликата email
        if (userRepository.existsByEmail(dto.getEmail())) {
            // учтите, что два пользователя не могут иметь одинаковый адрес электронной почты
            throw new ConflictException("Пользователь с email: " + dto.getEmail() + " уже существует");
        }

        User user = UserMapper.toUser(dto);
        return UserMapper.toUserDto(userRepository.save(user));
    }

    @Override
    public UserDto update(Long userId, UserDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь c ID: " + userId + " не найден"));

        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new BadRequestException("Имя не может быть пустым");
            }
            user.setName(dto.getName());
        }

        if (dto.getEmail() != null) {
            if (dto.getEmail().isBlank()) {
                throw new BadRequestException("Email не может быть пустым");
            }
            if (!dto.getEmail().contains("@")) {
                throw new BadRequestException("Email должен содержать @");
            }
            if (userRepository.existsByEmailAndIdNot(dto.getEmail(), userId)) {
                // учтите, что два пользователя не могут иметь одинаковый адрес электронной почты
                throw new ConflictException("Пользователь с email: " + dto.getEmail() + " уже существует");
            }
            user.setEmail(dto.getEmail());
        }

        return UserMapper.toUserDto(userRepository.save(user));
    }

    @Override
    public UserDto getById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь c ID: " + userId + " не найден"));
        return UserMapper.toUserDto(user);
    }

    @Override
    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toUserDto)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь c ID: " + userId + " не найден"));
        userRepository.deleteById(userId);
    }
}