package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class SampleIdTest {

    @Test
    void equalIdsHaveSameHashCode() {
        SampleId first = new SampleId("images", 7);
        SampleId second = new SampleId(new String("images"), 7);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void bothDatasetNameAndNumberAffectEquality() {
        SampleId id = new SampleId("images", 7);

        assertNotEquals(id, new SampleId("audio", 7));
        assertNotEquals(id, new SampleId("images", 8));
    }

    @Test
    void idDoesNotEqualNullOrAnotherType() {
        SampleId id = new SampleId("images", 7);

        assertFalse(id.equals(null));
        assertFalse(id.equals("images"));
    }

    @Test
    void rejectsMissingDatasetName() {
        assertThrows(IllegalArgumentException.class,
                () -> new SampleId(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new SampleId(" ", 1));
    }

    @Test
    void changingKeyCanBreakLookup() {
        HashMap<MutableKey, String> labels = new HashMap<>();
        MutableKey key = new MutableKey(1);
        labels.put(key, "cat");
        assertEquals("cat", labels.get(key));

        key.number = 2;
        assertNull(labels.get(key));
        assertEquals(1, labels.size());

        key.number = 1;
        assertEquals("cat", labels.get(key));
    }

    private static final class MutableKey {

        private int number;

        MutableKey(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof MutableKey && number == ((MutableKey) other).number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }
}
