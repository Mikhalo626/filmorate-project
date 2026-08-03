package ru.yandex.practicum.filmorate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.UserDto;
import ru.yandex.practicum.filmorate.mapper.UserMapper;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserStorage userStorage;
    private final JdbcTemplate jdbcTemplate;
    private final UserMapper userMapper;

    @Autowired
    public UserService(UserStorage userStorage, JdbcTemplate jdbcTemplate, UserMapper userMapper) {
        this.userStorage = userStorage;
        this.jdbcTemplate = jdbcTemplate;
        this.userMapper = userMapper;
    }

    public UserDto add(UserDto userDto) {
        if (userDto.getName() == null || userDto.getName().isBlank()) {
            userDto.setName(userDto.getLogin());
        }
        log.info("Добавление нового пользователя: {}", userDto.getLogin());
        User user = userMapper.toEntity(userDto);
        return userMapper.toDto(userStorage.add(user));
    }

    public UserDto update(UserDto userDto) {
        if (userDto.getName() == null || userDto.getName().isBlank()) {
            userDto.setName(userDto.getLogin());
        }
        log.info("Обновление пользователя с id={}", userDto.getId());
        User user = userMapper.toEntity(userDto);
        return userMapper.toDto(userStorage.update(user));
    }

    public Collection<UserDto> getAll() {
        log.info("Получение списка всех пользователей");
        return userStorage.getAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    public UserDto getById(long id) {
        log.info("Получение пользователя по id={}", id);
        return userMapper.toDto(userStorage.getById(id));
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
                .map(userMapper::toDto)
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
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }
}
