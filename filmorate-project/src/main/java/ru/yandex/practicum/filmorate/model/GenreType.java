package ru.yandex.practicum.filmorate.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

@Getter
@RequiredArgsConstructor
public enum GenreType {
    COMEDY(1, "Комедия"),
    DRAMA(2, "Драма"),
    CARTOON(3, "Мультфильм"),
    THRILLER(4, "Триллер"),
    DOCUMENTARY(5, "Документальный"),
    ACTION(6, "Боевик");

    private final int id;
    private final String name;

    public static GenreType fromId(int id) {
        for (GenreType type : values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new NotFoundException("Жанр с id=" + id + " не существует.");
    }
}
