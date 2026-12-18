package edu.course.lab04;

public final class DataSample {

    private final String label;

    public DataSample(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Label cannot be empty");
        }

        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
