package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {

    private static final String HEADER = "id;label;source;featureCount;status";

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (!HEADER.equals(header) && !("\uFEFF" + HEADER).equals(header)) {
                errors.add(new ValidationError(1, "header", "Expected header: " + HEADER));
                return new LoadResult(samples, errors);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    samples.add(parseSample(line));
                } catch (InvalidFieldException e) {
                    errors.add(new ValidationError(lineNumber, e.getField(), e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        return new LoadResult(samples, errors);
    }

    private DataSample parseSample(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new InvalidFieldException("row", "Expected 5 fields");
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(fields[3]);
        } catch (NumberFormatException e) {
            throw new InvalidFieldException("featureCount", "Expected an integer");
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(fields[4]);
        } catch (IllegalArgumentException e) {
            throw new InvalidFieldException("status", "Unknown status: " + fields[4]);
        }

        return new DataSample(fields[0], fields[1], fields[2], featureCount, status);
    }
}
