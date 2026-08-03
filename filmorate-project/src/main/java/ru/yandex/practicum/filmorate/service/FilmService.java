package ru.yandex.practicum.filmorate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.FilmDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class FilmService {
    private static final Logger log = LoggerFactory.getLogger(FilmService.class);
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public FilmService(FilmStorage filmStorage, UserStorage userStorage, JdbcTemplate jdbcTemplate) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    public FilmDto add(FilmDto filmDto) {
        log.info("Добавление нового фильма: {}", filmDto.getName());
        Film film = toEntity(filmDto);
        return toDto(filmStorage.add(film));
    }

    public FilmDto update(FilmDto filmDto) {
        log.info("Обновление фильма с id={}", filmDto.getId());
        Film film = toEntity(filmDto);
        return toDto(filmStorage.update(film));
    }

    public Collection<FilmDto> getAll() {
        log.info("Получение списка всех фильмов");
        return filmStorage.getAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public FilmDto getById(long id) {
        log.info("Получение фильма по id={}", id);
        return toDto(filmStorage.getById(id));
    }

    public void addLike(long filmId, long userId) {
        filmStorage.getById(filmId);
        userStorage.getById(userId);
        String sql = "MERGE INTO likes KEY(film_id, user_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, filmId, userId);
        log.info("Пользователь id={} поставил лайк фильму id={}", userId, filmId);
    }

    public void removeLike(long filmId, long userId) {
        filmStorage.getById(filmId);
        userStorage.getById(userId);
        String sql = "DELETE FROM likes WHERE film_id = ? AND user_id = ?";
        jdbcTemplate.update(sql, filmId, userId);
        log.info("Пользователь id={} удалил лайк у фильма id={}", userId, filmId);
    }

    public Collection<FilmDto> getPopularFilms(int count) {
        log.info("Запрошено топ-{} популярных фильмов из БД", count);
        String sql = "SELECT f.*, m.name AS mpa_name FROM films f " +
                "LEFT JOIN mpa_ratings m ON f.mpa_id = m.mpa_id " +
                "LEFT JOIN likes l ON f.film_id = l.film_id " +
                "GROUP BY f.film_id, m.name " +
                "ORDER BY COUNT(l.user_id) DESC LIMIT ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> filmStorage.getById(rs.getLong("film_id")), count).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Collection<Genre> getAllGenres() {
        log.info("Запрошен список всех жанров");
        String sql = "SELECT * FROM genres ORDER BY genre_id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Genre(rs.getInt("genre_id"), rs.getString("name")));
    }

    public Genre getGenreById(int id) {
        log.info("Запрошен жанр с id={}", id);
        String sql = "SELECT * FROM genres WHERE genre_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Genre(rs.getInt("genre_id"), rs.getString("name")), id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Жанр с id=" + id + " не найден."));
    }

    public Collection<Mpa> getAllMpa() {
        log.info("Запрошен список всех рейтингов MPA");
        String sql = "SELECT * FROM mpa_ratings ORDER BY mpa_id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Mpa(rs.getInt("mpa_id"), rs.getString("name")));
    }

    public Mpa getMpaById(int id) {
        log.info("Запрошен рейтинг MPA с id={}", id);
        String sql = "SELECT * FROM mpa_ratings WHERE mpa_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Mpa(rs.getInt("mpa_id"), rs.getString("name")), id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Рейтинг MPA с id=" + id + " не найден."));
    }

    private Film toEntity(FilmDto dto) {
        Film film = new Film();
        film.setId(dto.getId());
        film.setName(dto.getName());
        film.setDescription(dto.getDescription());
        film.setReleaseDate(dto.getReleaseDate());
        film.setDuration(dto.getDuration());
        film.setMpa(dto.getMpa());
        if (dto.getGenres() != null) {
            film.getGenres().addAll(dto.getGenres());
        }
        return film;
    }

    private FilmDto toDto(Film film) {
        FilmDto dto = new FilmDto();
        dto.setId(film.getId());
        dto.setName(film.getName());
        dto.setDescription(film.getDescription());
        dto.setReleaseDate(film.getReleaseDate());
        dto.setDuration(film.getDuration());
        dto.setMpa(film.getMpa());
        dto.setGenres(new java.util.LinkedHashSet<>(film.getGenres()));
        return dto;
    }
}
