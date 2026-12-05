package com.askimed.nf.test.lang.extensions;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.askimed.nf.test.lang.pipeline.PipelineTest;
import com.askimed.nf.test.lang.pipeline.PipelineTestSuite;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScopedSnapshotTest {
    @TempDir
    Path directory;

    private PipelineTestSuite suite() {
        PipelineTestSuite suite = new PipelineTestSuite();
        suite.setFilename(directory.resolve("fixture.nf.test").toString());
        return suite;
    }

    private Snapshot snapshot(PipelineTestSuite suite, String testName, String value) {
        PipelineTest test = new PipelineTest(suite);
        test.name(testName);
        return new Snapshot(value, test);
    }

    @Test
    void reusesIdsAcrossTestsAndDetectsDuplicatesAndMismatches() throws IOException {
        PipelineTestSuite firstRun = suite();
        assertTrue(snapshot(firstRun, "first", "one").matchScoped("reads"));
        assertTrue(snapshot(firstRun, "second", "two").matchScoped("reads"));
        assertTrue(snapshot(firstRun, "second", "legacy").match("reads"));
        RuntimeException duplicate = assertThrows(RuntimeException.class,
                () -> snapshot(firstRun, "first", "one").matchScoped("reads"));
        assertTrue(duplicate.getMessage().contains("already exists"));

        PipelineTestSuite nextRun = suite();
        assertTrue(snapshot(nextRun, "first", "one").matchScoped("reads"));
        RuntimeException mismatch = assertThrows(RuntimeException.class,
                () -> snapshot(nextRun, "second", "different").matchScoped("reads"));
        assertTrue(mismatch.getMessage().contains("Different Snapshot"));
    }

    @Test
    void rejectsBlankScopedIds() {
        Snapshot snapshot = snapshot(suite(), "test", "value");
        assertThrows(IllegalArgumentException.class, () -> snapshot.matchScoped(null));
        assertThrows(IllegalArgumentException.class, () -> snapshot.matchScoped(" "));
    }
}
