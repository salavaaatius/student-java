package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainedHashTableTest {

    @Test
    void replacesOnlyMatchingKeyInChain() {
        ChainedHashTable table = new ChainedHashTable();
        SampleId first = new SampleId("Aa", 1);
        SampleId second = new SampleId("BB", 1);
        assertEquals(first.hashCode(), second.hashCode());

        DataSample original = new DataSample("cat");
        assertNull(table.put(first, original));
        table.put(second, new DataSample("dog"));
        DataSample previous = table.put(new SampleId("Aa", 1), new DataSample("bird"));

        assertSame(original, previous);
        assertEquals("bird", table.get(first).getLabel());
        assertEquals("dog", table.get(second).getLabel());
        assertEquals(2, table.size());
    }

    @Test
    void removingMiddleAndHeadKeepsRestOfChain() {
        ChainedHashTable table = new ChainedHashTable();
        SampleId first = new SampleId("AaAa", 1);
        SampleId second = new SampleId("AaBB", 1);
        SampleId third = new SampleId("BBBB", 1);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.hashCode(), third.hashCode());

        table.put(first, new DataSample("cat"));
        table.put(second, new DataSample("dog"));
        table.put(third, new DataSample("bird"));

        assertEquals("dog", table.remove(new SampleId("AaBB", 1)).getLabel());
        assertNull(table.remove(second));
        assertFalse(table.containsKey(second));
        assertEquals(2, table.size());

        assertEquals("bird", table.remove(third).getLabel());
        assertTrue(table.containsKey(first));
        assertEquals("cat", table.remove(first).getLabel());
        assertNull(table.get(first));
        assertEquals(0, table.size());
    }

    @Test
    void handlesNegativeHashCode() {
        ChainedHashTable table = new ChainedHashTable();
        SampleId id = new SampleId("train", 1);
        assertTrue(id.hashCode() < 0);

        DataSample sample = new DataSample("cat");
        table.put(id, sample);

        assertSame(sample, table.get(id));
        assertSame(sample, table.remove(id));
    }

    @Test
    void rejectsMissingKeyOrSample() {
        ChainedHashTable table = new ChainedHashTable();

        assertThrows(NullPointerException.class,
                () -> table.put(null, new DataSample("cat")));
        assertThrows(NullPointerException.class,
                () -> table.put(new SampleId("images", 1), null));
        assertEquals(0, table.size());
    }
}
