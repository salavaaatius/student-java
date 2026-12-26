package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void storesAndReplacesString() {
        Box<String> box = new Box<>("cat");
        assertEquals("cat", box.get());

        // box.set(42);  // Ошибка компиляции, ожидается String.
        box.set("dog");
        assertEquals("dog", box.get());
    }

    @Test
    void storesAndReplacesInteger() {
        Box<Integer> box = new Box<>(10);
        assertEquals(10, box.get());

        box.set(20);
        assertEquals(20, box.get());
    }
}
