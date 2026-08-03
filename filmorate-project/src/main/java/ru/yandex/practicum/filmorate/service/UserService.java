package ru.yandex.practicum.filmorate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.UserDto;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserStorage userStorage;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public UserService(UserStorage userStorage, JdbcTemplate jdbcTemplate) {
        this.userStorage = userStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    public UserDto add(UserDto userDto) {
        if (userDto.getName() == null || userDto.getName().isBlank()) {
            userDto.setName(userDto.getLogin());
        }
        log.info("Добавление нового пользователя: {}", userDto.getLogin());
        User user = toEntity(userDto);
        return toDto(userStorage.add(user));
    }

    public UserDto update(UserDto userDto) {
        if (userDto.getName() == null || userDto.getName().isBlank()) {
            userDto.setName(userDto.getLogin());
        }
        log.info("Обновление пользователя с id={}", userDto.getId());
        User user = toEntity(userDto);
        return toDto(userStorage.update(user));
    }

    public Collection<UserDto> getAll() {
        log.info("Получение списка всех пользователей");
        return userStorage.getAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public UserDto getById(long id) {
        log.info("Получение пользователя по id={}", id);
        return toDto(userStorage.getById(id));
    }

    public void addFriend(long userId, long friendId) {
        userStorage.getById(userId);
        userStorage.getById(friendId);
        String sql = "MERGE INTO friendship KEY(user_id, friend_id) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, userId, friendId, false);
        log.info("Пользователь id={} добавил в друзья id={}", userId, friendId);
    }

    public void removeFriend(long userId, long friendId) {
        userStorage.getById(userId);
        userStorage.getById(friendId);
        String sql = "DELETE FROM friendship WHERE user_id = ? AND friend_id = ?";
        jdbcTemplate.update(sql, userId, friendId);
        log.info("Пользователь id={} удалил из друзей id={}", userId, friendId);
    }

    public Collection<UserDto> getFriends(long userId) {
        userStorage.getById(userId);
        log.info("Запрошен список друзей пользователя id={}", userId);
        String sql = "SELECT friend_id FROM friendship WHERE user_id = ?";
        Collection<Long> friendIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("friend_id"), userId);
        return friendIds.stream()
                .map(userStorage::getById)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Collection<UserDto> getCommonFriends(long userId, long otherId) {
        userStorage.getById(userId);
        userStorage.getById(otherId);
        log.info("Запрошен список общих друзей для id={} и id={}", userId, otherId);
        String sql = "SELECT friend_id FROM friendship WHERE user_id = ? INTERSECT SELECT friend_id FROM friendship WHERE user_id = ?";
        Collection<Long> commonIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("friend_id"), userId, otherId);
        return commonIds.stream()
                .map(userStorage::getById)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private User toEntity(UserDto dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setEmail(dto.getEmail());
        user.setLogin(dto.getLogin());
        user.setName(dto.getName());
        user.setBirthday(dto.getBirthday());
        return user;
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setLogin(user.getLogin());
        dto.setName(user.getName());
        dto.setBirthday(user.getBirthday());
        return dto;
    }
}
