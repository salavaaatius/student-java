package edu.course.lab07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void rejectsMissingTextFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", "camera", 8, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "  ", "camera", 8, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "", 8, SampleStatus.NEW));
    }

    @Test
    void rejectsNonPositiveFeatureCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 0, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", -1, SampleStatus.NEW));
    }

    @Test
    void rejectsMissingStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera", 8, null));
    }
}
