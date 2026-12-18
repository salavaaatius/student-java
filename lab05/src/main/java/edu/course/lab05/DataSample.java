package edu.course.lab05;

public final class DataSample {

    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source,
                      int featureCount, SampleStatus status) {
        checkText("id", id);
        checkText("label", label);
        checkText("source", source);

        if (featureCount <= 0) {
            throw new InvalidFieldException("featureCount", "Feature count must be positive");
        }
        if (status == null) {
            throw new InvalidFieldException("status", "Status cannot be null");
        }

        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    private static void checkText(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidFieldException(field, "Field cannot be empty");
        }
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public SampleStatus getStatus() {
        return status;
    }
}
