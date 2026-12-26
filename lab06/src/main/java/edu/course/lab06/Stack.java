package edu.course.lab06;

import java.util.ArrayList;
import java.util.Objects;

public final class Stack<T> {

    private final ArrayList<T> elements = new ArrayList<>();

    public void push(T value) {
        elements.add(Objects.requireNonNull(value));
    }

    public T pop() {
        return elements.removeLast();
    }

    public T peek() {
        return elements.getLast();
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }
}
