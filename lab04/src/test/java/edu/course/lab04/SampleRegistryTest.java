package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {

    @Test
    void findsSampleByEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId first = new SampleId("images", 1);
        SampleId second = new SampleId("images", 1);
        DataSample sample = new DataSample("cat");

        assertNull(registry.put(first, sample));
        assertTrue(registry.containsKey(second));
        assertSame(sample, registry.get(second));
        assertEquals(1, registry.size());
    }

    @Test
    void replacesSampleWithoutIncreasingSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("images", 1);
        DataSample original = new DataSample("cat");
        registry.put(id, original);

        DataSample previous = registry.put(
                new SampleId("images", 1), new DataSample("dog"));

        assertSame(original, previous);
        assertEquals("dog", registry.get(id).getLabel());
        assertEquals(1, registry.size());
    }

    @Test
    void keepsDifferentSamplesWhenHashesCollide() {
        SampleRegistry registry = new SampleRegistry();
        SampleId first = new SampleId("Aa", 1);
        SampleId second = new SampleId("BB", 1);
        assertNotEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        registry.put(first, new DataSample("cat"));
        registry.put(second, new DataSample("dog"));

        assertEquals(2, registry.size());
        assertEquals("cat", registry.get(first).getLabel());
        assertEquals("dog", registry.get(second).getLabel());
    }

    @Test
    void removesSampleByEqualKeyOnlyOnce() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("images", 1);
        DataSample sample = new DataSample("cat");
        registry.put(id, sample);

        assertSame(sample, registry.remove(new SampleId("images", 1)));
        assertFalse(registry.containsKey(id));
        assertNull(registry.get(id));
        assertNull(registry.remove(id));
        assertEquals(0, registry.size());
    }

    @Test
    void rejectsMissingKeyOrSample() {
        SampleRegistry registry = new SampleRegistry();

        assertThrows(NullPointerException.class,
                () -> registry.put(null, new DataSample("cat")));
        assertThrows(NullPointerException.class,
                () -> registry.put(new SampleId("images", 1), null));
        assertEquals(0, registry.size());
    }

    @Test
    void rejectsMissingLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(" "));
    }
}
