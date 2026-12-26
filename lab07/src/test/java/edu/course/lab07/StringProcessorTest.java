package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StringProcessorTest {

    @Test
    void sortsUppercaseWordsWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = List.copyOf(words);

        List<String> result = StringProcessor.sortedUppercase(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, words);
        assertNotSame(words, result);
    }

    @Test
    void skipsEmptyStringsAndPreservesDuplicates() {
        List<String> words = List.of("", "b", "A", "B", "");

        assertEquals(List.of("A", "B", "B"), StringProcessor.sortedUppercase(words));
    }

    @Test
    void returnsEmptyListWhenNoWordsRemain() {
        assertTrue(StringProcessor.sortedUppercase(List.of("", "")).isEmpty());
    }
}
