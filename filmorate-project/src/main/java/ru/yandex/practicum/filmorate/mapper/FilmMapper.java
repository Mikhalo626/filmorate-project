package ru.yandex.practicum.filmorate.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.FilmDto;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.LinkedHashSet;

@Component
public class FilmMapper {

    public Film toEntity(FilmDto dto) {
        if (dto == null) return null;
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

    public FilmDto toDto(Film film) {
        if (film == null) return null;
        FilmDto dto = new FilmDto();
        dto.setId(film.getId());
        dto.setName(film.getName());
        dto.setDescription(film.getDescription());
        dto.setReleaseDate(film.getReleaseDate());
        dto.setDuration(film.getDuration());
        dto.setMpa(film.getMpa());
        dto.setGenres(new LinkedHashSet<>(film.getGenres()));
        return dto;
    }
}
