package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {

    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    private LoadResult loadLines(String... lines) throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return loader.load(file);
    }

    private void checkError(ValidationError error, int lineNumber, String field) {
        assertEquals(lineNumber, error.getLineNumber());
        assertEquals(field, error.getField());
        assertFalse(error.getMessage().isBlank());
    }

    @Test
    void readsValidSample() throws IOException {
        LoadResult result = loadLines(HEADER, "S-101;cat;camera-1;128;READY");

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());
        DataSample sample = result.getSamples().get(0);
        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void readsUtf8TextWithByteOrderMark() throws IOException {
        LoadResult result = loadLines("\uFEFF" + HEADER, "S-1;кошка;камера-2;8;LABELED");

        assertTrue(result.getErrors().isEmpty());
        DataSample sample = result.getSamples().get(0);
        assertEquals("кошка", sample.getLabel());
        assertEquals("камера-2", sample.getSource());
        assertEquals(SampleStatus.LABELED, sample.getStatus());
    }

    @Test
    void reportsEmptyTextFields() throws IOException {
        LoadResult result = loadLines(HEADER,
                ";cat;camera;5;NEW",
                "S-2;   ;camera;5;NEW",
                "S-3;cat;;5;NEW");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(3, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "id");
        checkError(result.getErrors().get(1), 3, "label");
        checkError(result.getErrors().get(2), 4, "source");
    }

    @Test
    void rejectsInvalidAndOverflowingNumbers() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;bad;READY",
                "S-2;cat;camera;2147483648;NEW",
                "S-3;cat;camera;;READY");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(3, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "featureCount");
        checkError(result.getErrors().get(1), 3, "featureCount");
        checkError(result.getErrors().get(2), 4, "featureCount");
    }

    @Test
    void rejectsNonPositiveFeatureCount() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;0;NEW",
                "S-2;dog;camera;-1;READY");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "featureCount");
        checkError(result.getErrors().get(1), 3, "featureCount");
    }

    @Test
    void reportsUnknownOrEmptyStatus() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;2;UNKNOWN",
                "S-2;dog;camera;8;");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "status");
        checkError(result.getErrors().get(1), 3, "status");
    }

    @Test
    void rejectsTooFewOrTooManyColumns() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;8",
                "S-2;dog;camera;8;READY;extra");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "row");
        checkError(result.getErrors().get(1), 3, "row");
    }

    @Test
    void keepsValidSamplesAndCountsBlankLines() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;1;NEW",
                "",
                "S-2;bird;camera;bad;READY",
                "  ",
                "S-3;fish;camera;2;UNKNOWN",
                "S-4;dog;camera;4;READY");

        assertEquals(2, result.getSamples().size());
        assertEquals("S-1", result.getSamples().get(0).getId());
        assertEquals(SampleStatus.NEW, result.getSamples().get(0).getStatus());
        assertEquals("S-4", result.getSamples().get(1).getId());
        assertEquals(2, result.getErrors().size());
        checkError(result.getErrors().get(0), 4, "featureCount");
        checkError(result.getErrors().get(1), 6, "status");
    }

    @Test
    void stopsOnWrongHeader() throws IOException {
        LoadResult result = loadLines(
                "id;source;label;featureCount;status",
                "S-1;cat;camera;8;NEW");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        checkError(result.getErrors().get(0), 1, "header");
    }

    @Test
    void reportsMissingHeaderInEmptyFile() throws IOException {
        LoadResult result = loadLines();

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        checkError(result.getErrors().get(0), 1, "header");
    }

    @Test
    void acceptsHeaderWithoutRecords() throws IOException {
        LoadResult result = loadLines(HEADER);

        assertTrue(result.getSamples().isEmpty());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void readsSemicolonsAndEscapedQuotesInsideFields() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;\"кот; серый\";\"камера \"\"А\"\"\";8;READY");

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());
        DataSample sample = result.getSamples().get(0);
        assertEquals("кот; серый", sample.getLabel());
        assertEquals("камера \"А\"", sample.getSource());
    }

    @Test
    void acceptsQuotedHeaderAndValues() throws IOException {
        LoadResult result = loadLines(
                "\"id\";\"label\";\"source\";\"featureCount\";\"status\"",
                "\"S-1\";\"cat\";\"camera\";\"32\";\"NEW\"");

        assertTrue(result.getErrors().isEmpty());
        DataSample sample = result.getSamples().get(0);
        assertEquals("S-1", sample.getId());
        assertEquals(32, sample.getFeatureCount());
        assertEquals(SampleStatus.NEW, sample.getStatus());
    }

    @Test
    void rejectsEmptyQuotedField() throws IOException {
        LoadResult result = loadLines(HEADER, "S-1;\"\";camera;2;READY");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "label");
    }

    @Test
    void malformedQuotesDoNotAffectTheNextRecord() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;\"cat;camera;1;NEW",
                "S-2;ca\"t;camera;2;NEW",
                "S-3;\"cat\"x;camera;3;NEW",
                "S-4;dog;camera;4;READY");

        assertEquals(1, result.getSamples().size());
        assertEquals("S-4", result.getSamples().get(0).getId());
        assertEquals(3, result.getErrors().size());
        checkError(result.getErrors().get(0), 2, "row");
        checkError(result.getErrors().get(1), 3, "row");
        checkError(result.getErrors().get(2), 4, "row");
    }

    @Test
    void reportsUnclosedQuoteInHeader() throws IOException {
        LoadResult result = loadLines("\"id;label;source;featureCount;status");

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        checkError(result.getErrors().get(0), 1, "header");
    }

    @Test
    void resultListsCannotBeModified() throws IOException {
        LoadResult result = loadLines(HEADER,
                "S-1;cat;camera;1;NEW",
                "S-2;dog;camera;bad;READY");

        assertThrows(UnsupportedOperationException.class, () -> result.getSamples().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.getErrors().clear());
    }

    @Test
    void directoryCannotBeReadAsSampleFile() {
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(tempDir));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void preservesCauseWhenFileIsMissing() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(missing));

        assertInstanceOf(IOException.class, error.getCause());
        assertTrue(error.getMessage().contains(missing.toString()));
    }

    @Test
    void reportsInvalidUtf8AsSourceError() throws IOException {
        Path file = tempDir.resolve("invalid.txt");
        Files.write(file, new byte[]{(byte) 0xFF});

        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(file));

        assertInstanceOf(IOException.class, error.getCause());
    }
}
