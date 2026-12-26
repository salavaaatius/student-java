package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataSample cat =
            new DataSample("S-03", " Cat ", "camera-2", 16, SampleStatus.READY);
    private final DataSample dog =
            new DataSample("S-01", "DOG", "camera-1", 8, SampleStatus.NEW);
    private final DataSample bird =
            new DataSample("S-02", "bird", "camera-2", 16, SampleStatus.READY);

    @Test
    void emptyInputProducesEmptyResults() {
        List<DataSample> samples = List.of();

        assertTrue(DataAnalytics.filterByStatus(samples, SampleStatus.NEW).isEmpty());
        assertTrue(DataAnalytics.sortedNormalizedLabels(samples).isEmpty());
        assertTrue(DataAnalytics.countBySource(samples).isEmpty());
        assertTrue(DataAnalytics.maxByFeatureCount(samples).isEmpty());
        assertTrue(DataAnalytics.sortByFeatureCountAndId(samples).isEmpty());
        assertTrue(DataAnalytics.averageFeatureCountBySource(samples).isEmpty());
    }

    @Test
    void handlesSingleSample() {
        List<DataSample> samples = List.of(cat);

        assertEquals(samples, DataAnalytics.filterByStatus(samples, SampleStatus.READY));
        assertEquals(List.of("cat"), DataAnalytics.sortedNormalizedLabels(samples));
        assertEquals(Map.of("camera-2", 1L), DataAnalytics.countBySource(samples));
        assertEquals(Optional.of(cat), DataAnalytics.maxByFeatureCount(samples));
        assertEquals(samples, DataAnalytics.sortByFeatureCountAndId(samples));
        assertEquals(Map.of("camera-2", 16.0), DataAnalytics.averageFeatureCountBySource(samples));
    }

    @Test
    void filtersByStatusInInputOrder() {
        List<DataSample> samples = List.of(cat, dog, bird);

        assertEquals(List.of(cat, bird),
                DataAnalytics.filterByStatus(samples, SampleStatus.READY));
        assertEquals(List.of(dog),
                DataAnalytics.filterByStatus(samples, SampleStatus.NEW));
    }

    @Test
    void returnsEmptyListWhenStatusIsAbsent() {
        List<DataSample> result = DataAnalytics.filterByStatus(
                List.of(cat, dog, bird), SampleStatus.LABELED);

        assertTrue(result.isEmpty());
    }

    @Test
    void normalizesBeforeSortingAndKeepsRepeatedLabels() {
        DataSample anotherCat = new DataSample(
                "S-04", "CAT", "camera-1", 4, SampleStatus.LABELED);

        List<String> labels = DataAnalytics.sortedNormalizedLabels(
                List.of(dog, cat, anotherCat, bird));

        assertEquals(List.of("bird", "cat", "cat", "dog"), labels);
        assertEquals(" Cat ", cat.getLabel());
    }

    @Test
    void countsSamplesInOrderOfFirstSourceAppearance() {
        Map<String, Long> counts = DataAnalytics.countBySource(List.of(cat, dog, bird));

        assertEquals(Map.of("camera-2", 2L, "camera-1", 1L), counts);
        assertEquals(List.of("camera-2", "camera-1"), List.copyOf(counts.keySet()));
    }

    @Test
    void findsSampleWithMostFeatures() {
        assertEquals(Optional.of(bird), DataAnalytics.maxByFeatureCount(List.of(bird, dog)));
    }

    @Test
    void breaksMaximumTieByIdRegardlessOfInputOrder() {
        assertEquals(Optional.of(cat), DataAnalytics.maxByFeatureCount(List.of(bird, cat)));
        assertEquals(Optional.of(cat), DataAnalytics.maxByFeatureCount(List.of(cat, bird)));
    }

    @Test
    void sortsByFeatureCountThenId() {
        DataSample largest = new DataSample(
                "S-00", "fish", "camera-1", 32, SampleStatus.LABELED);

        List<DataSample> result = DataAnalytics.sortByFeatureCountAndId(
                List.of(largest, cat, dog, bird));

        assertEquals(List.of(dog, bird, cat, largest), result);
    }

    @Test
    void averagesFeatureCountsSeparatelyForEachSource() {
        DataSample fish = new DataSample(
                "S-04", "fish", "camera-2", 5, SampleStatus.LABELED);

        Map<String, Double> averages = DataAnalytics.averageFeatureCountBySource(
                List.of(cat, dog, fish));

        assertEquals(Map.of("camera-2", 10.5, "camera-1", 8.0), averages);
        assertEquals(List.of("camera-2", "camera-1"), List.copyOf(averages.keySet()));
    }

    @Test
    void analyticsLeaveMutableInputUnchanged() {
        List<DataSample> samples = new ArrayList<>(List.of(cat, dog, bird));
        List<DataSample> original = List.copyOf(samples);

        DataAnalytics.filterByStatus(samples, SampleStatus.READY);
        DataAnalytics.sortedNormalizedLabels(samples);
        DataAnalytics.countBySource(samples);
        DataAnalytics.maxByFeatureCount(samples);
        DataAnalytics.averageFeatureCountBySource(samples);
        List<DataSample> sorted = DataAnalytics.sortByFeatureCountAndId(samples);

        assertNotSame(samples, sorted);
        assertEquals(original, samples);
    }
}
