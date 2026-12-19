package edu.course.lab04;

public final class SampleId {

    private final String datasetName;
    private final int number;

    public SampleId(String datasetName, int number) {
        if (datasetName == null || datasetName.isBlank()) {
            throw new IllegalArgumentException("Dataset name cannot be empty");
        }

        this.datasetName = datasetName;
        this.number = number;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public int getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SampleId)) {
            return false;
        }

        SampleId id = (SampleId) other;
        return number == id.number && datasetName.equals(id.datasetName);
    }

    @Override
    public int hashCode() {
        return 31 * datasetName.hashCode() + number;
    }
}
