package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {

    private static final List<String> HEADER =
            List.of("id", "label", "source", "featureCount", "status");

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (!isValidHeader(reader.readLine())) {
                errors.add(new ValidationError(1, "header",
                        "Expected header: " + String.join(";", HEADER)));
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

    private boolean isValidHeader(String header) {
        if (header == null) {
            return false;
        }
        if (header.startsWith("\uFEFF")) {
            header = header.substring(1);
        }
        try {
            return HEADER.equals(SampleRowParser.split(header));
        } catch (InvalidFieldException e) {
            return false;
        }
    }

    private DataSample parseSample(String line) {
        List<String> fields = SampleRowParser.split(line);
        if (fields.size() != HEADER.size()) {
            throw new InvalidFieldException("row", "Expected " + HEADER.size() + " fields");
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(fields.get(3));
        } catch (NumberFormatException e) {
            throw new InvalidFieldException("featureCount", "Expected an integer");
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(fields.get(4));
        } catch (IllegalArgumentException e) {
            throw new InvalidFieldException("status", "Unknown status: " + fields.get(4));
        }

        return new DataSample(fields.get(0), fields.get(1), fields.get(2), featureCount, status);
    }
}
