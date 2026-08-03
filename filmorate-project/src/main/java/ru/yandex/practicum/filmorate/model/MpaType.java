package ru.yandex.practicum.filmorate.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

@Getter
@RequiredArgsConstructor
public enum MpaType {
    G(1, "G"),
    PG(2, "PG"),
    PG_13(3, "PG-13"),
    R(4, "R"),
    NC_17(5, "NC-17");

    private final int id;
    private final String name;

    public static MpaType fromId(int id) {
        for (MpaType type : values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new NotFoundException("Рейтинг MPA с id=" + id + " не существует.");
    }
}
