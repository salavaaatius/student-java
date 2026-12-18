package edu.course.lab04;

import java.util.Objects;

public class ChainedHashTable {

    private final Entry[] buckets = new Entry[16];
    private int size;

    public DataSample put(SampleId id, DataSample sample) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(sample);

        int index = indexFor(id);
        Entry entry = buckets[index];
        while (entry != null) {
            if (entry.id.equals(id)) {
                DataSample previous = entry.sample;
                entry.sample = sample;
                return previous;
            }
            entry = entry.next;
        }

        buckets[index] = new Entry(id, sample, buckets[index]);
        size++;
        return null;
    }

    public DataSample get(SampleId id) {
        Entry entry = buckets[indexFor(id)];
        while (entry != null) {
            if (entry.id.equals(id)) {
                return entry.sample;
            }
            entry = entry.next;
        }
        return null;
    }

    public DataSample remove(SampleId id) {
        int index = indexFor(id);
        Entry previous = null;
        Entry entry = buckets[index];
        while (entry != null) {
            if (entry.id.equals(id)) {
                if (previous == null) {
                    buckets[index] = entry.next;
                } else {
                    previous.next = entry.next;
                }
                size--;
                return entry.sample;
            }
            previous = entry;
            entry = entry.next;
        }
        return null;
    }

    public boolean containsKey(SampleId id) {
        return get(id) != null;
    }

    public int size() {
        return size;
    }

    private int indexFor(SampleId id) {
        return Math.floorMod(id.hashCode(), buckets.length);
    }

    private static final class Entry {

        private final SampleId id;
        private DataSample sample;
        private Entry next;

        Entry(SampleId id, DataSample sample, Entry next) {
            this.id = id;
            this.sample = sample;
            this.next = next;
        }
    }
}
