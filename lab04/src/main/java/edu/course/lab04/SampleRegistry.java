package edu.course.lab04;

import java.util.HashMap;
import java.util.Objects;

public class SampleRegistry {

    private final HashMap<SampleId, DataSample> samples = new HashMap<>();

    public DataSample put(SampleId id, DataSample sample) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(sample);
        return samples.put(id, sample);
    }

    public DataSample get(SampleId id) {
        return samples.get(id);
    }

    public DataSample remove(SampleId id) {
        return samples.remove(id);
    }

    public boolean containsKey(SampleId id) {
        return samples.containsKey(id);
    }

    public int size() {
        return samples.size();
    }
}
