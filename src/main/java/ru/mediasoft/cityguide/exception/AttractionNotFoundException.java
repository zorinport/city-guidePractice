package ru.mediasoft.cityguide.exception;

public class AttractionNotFoundException extends RuntimeException {

    public AttractionNotFoundException(Long id) {
        super("Достопримечательность с id=%d не найдена".formatted(id));
    }
}
