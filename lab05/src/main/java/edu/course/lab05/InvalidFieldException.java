package edu.course.lab05;

final class InvalidFieldException extends IllegalArgumentException {

    private final String field;

    InvalidFieldException(String field, String message) {
        super(message);
        this.field = field;
    }

    String getField() {
        return field;
    }
}
