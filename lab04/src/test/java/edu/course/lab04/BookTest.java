package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void findsBookBySameIsbnEvenWhenTitlesDiffer() {
        Book first = new Book("9780134685991", "Effective Java");
        Book second = new Book("9780134685991", "Effective Java, 3rd Edition");
        HashMap<Book, Integer> copies = new HashMap<>();
        copies.put(first, 3);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(3, copies.get(second));
    }

    @Test
    void booksWithDifferentIsbnsAreNotEqual() {
        Book first = new Book("9780134685991", "Effective Java");
        Book second = new Book("9780321356680", "Effective Java");

        assertNotEquals(first, second);
    }

    @Test
    void bookDoesNotEqualNullOrAnotherType() {
        Book book = new Book("9780134685991", "Effective Java");

        assertFalse(book.equals(null));
        assertFalse(book.equals(book.getIsbn()));
    }

    @Test
    void rejectsMissingIsbnOrTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book(" ", "Effective Java"));
        assertThrows(IllegalArgumentException.class,
                () -> new Book("9780134685991", null));
    }
}
