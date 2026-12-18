package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;

final class SampleRowParser {

    private SampleRowParser() {
    }

    static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (inQuotes) {
                if (current != '"') {
                    field.append(current);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = false;
                    quoteClosed = true;
                }
            } else if (current == ';') {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (quoteClosed) {
                throw new InvalidFieldException("row", "Unexpected text after closing quote");
            } else if (current == '"') {
                if (field.length() != 0) {
                    throw new InvalidFieldException("row", "Unexpected quote inside a field");
                }
                inQuotes = true;
            } else {
                field.append(current);
            }
        }

        if (inQuotes) {
            throw new InvalidFieldException("row", "Missing closing quote");
        }
        fields.add(field.toString());
        return fields;
    }
}
