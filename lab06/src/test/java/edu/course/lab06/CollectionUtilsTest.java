package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CollectionUtilsTest {

    @Test
    void copiesIntegersAsNumbersIntoObjectList() {
        List<Integer> source = List.of(1, 2, 2);
        List<Object> destination = new ArrayList<>();
        destination.add("start");

        CollectionUtils.<Number>copyAll(source, destination);

        assertEquals(List.of("start", 1, 2, 2), destination);
    }

    @Test
    void destinationSetKeepsOnlyUniqueValues() {
        Set<String> destination = new LinkedHashSet<>();

        CollectionUtils.copyAll(List.of("dog", "cat", "dog"), destination);

        assertIterableEquals(List.of("dog", "cat"), destination);
    }

    @Test
    void emptySourceLeavesDestinationUnchanged() {
        List<Number> destination = new ArrayList<>();
        destination.add(10);

        CollectionUtils.copyAll(List.of(), destination);

        assertEquals(List.of(10), destination);
    }
}
