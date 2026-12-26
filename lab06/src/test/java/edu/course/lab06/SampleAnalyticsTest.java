package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private final DataSample cat =
            new DataSample("S-101", "cat", "camera-2", 128, SampleStatus.READY);
    private final DataSample dog =
            new DataSample("S-102", "dog", "camera-1", 64, SampleStatus.NEW);
    private final DataSample bird =
            new DataSample("S-103", "bird", "camera-2", 64, SampleStatus.READY);

    @Test
    void countsOnlyStatusesPresentInList() {
        Map<SampleStatus, Integer> counts =
                SampleAnalytics.countByStatus(List.of(cat, dog, bird));

        assertEquals(Map.of(SampleStatus.READY, 2, SampleStatus.NEW, 1), counts);
        assertIterableEquals(List.of(SampleStatus.NEW, SampleStatus.READY), counts.keySet());
    }

    @Test
    void keepsSourcesInOrderOfFirstAppearance() {
        Set<String> sources = SampleAnalytics.uniqueSources(List.of(cat, dog, bird));

        assertIterableEquals(List.of("camera-2", "camera-1"), sources);
    }

    @Test
    void sortsCopyByFeatureCountAndBreaksTiesById() {
        List<DataSample> samples = new ArrayList<>(List.of(cat, bird, dog));
        List<DataSample> original = List.copyOf(samples);

        List<DataSample> sorted = SampleAnalytics.sortByFeatureCountAndId(samples);

        assertEquals(List.of(dog, bird, cat), sorted);
        assertNotSame(samples, sorted);
        assertEquals(original, samples);
    }

    @Test
    void handlesEmptyList() {
        List<DataSample> samples = List.of();

        assertTrue(SampleAnalytics.countByStatus(samples).isEmpty());
        assertTrue(SampleAnalytics.uniqueSources(samples).isEmpty());
        assertTrue(SampleAnalytics.sortByFeatureCountAndId(samples).isEmpty());
    }
}
