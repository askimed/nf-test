package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.askimed.nf.test.commands.RunTestsCommand;
import com.askimed.nf.test.core.ITest;
import com.askimed.nf.test.core.TestExecutionEngine;
import com.askimed.nf.test.lang.function.FunctionTest;
import com.askimed.nf.test.lang.function.FunctionTestSuite;

import picocli.CommandLine;

class SnapshotUpdateTest {

    @TempDir
    Path directory;

    @Test
    void selectiveUpdateLeavesOtherSnapshotsUnchanged() throws Throwable {
        String filename = directory.resolve("tests.nf.test").toString();
        FunctionTestSuite suite = new FunctionTestSuite() {
            @Override
            public List<ITest> getTests() {
                return List.of(new FunctionTest(this) {
                    @Override
                    public void execute() throws Exception {
                        assertTrue(new Snapshot("new version", this).match("versions"));
                        assertThrows(RuntimeException.class, () -> new Snapshot("different", this).match("data"));
                        assertThrows(RuntimeException.class, () -> new Snapshot("new", this).match("missing"));
                    }

                    @Override
                    public void cleanup() {
                    }
                });
            }

            @Override
            public void setupTest(ITest test) throws Throwable {
                test.defineDirectories(directory.toFile());
            }
        };
        suite.setFilename(filename);
        SnapshotFile seeded = new SnapshotFile(filename + ".snap");
        seeded.createSnapshot("versions", "old version");
        seeded.createSnapshot("data", "old data");
        seeded.save();

        TestExecutionEngine engine = new TestExecutionEngine();
        engine.setUpdateSnapshotName("versions");
        engine.setTestSuites(List.of(suite));
        assertEquals(0, engine.execute());

        SnapshotFile reread = new SnapshotFile(filename + ".snap");
        assertEquals("new version", reread.getSnapshot("versions").getContent());
        assertEquals("old data", reread.getSnapshot("data").getContent());
        assertNull(reread.getSnapshot("missing"));
    }

    @Test
    void selectiveUpdateRequiresNonBlankName() {
        TestExecutionEngine engine = new TestExecutionEngine();
        assertThrows(IllegalArgumentException.class, () -> engine.setUpdateSnapshotName(null));
        assertThrows(IllegalArgumentException.class, () -> engine.setUpdateSnapshotName(" "));
    }

    @Test
    void broadUpdateFlagAndPositionalsKeepTheirMeaning() {
        CommandLine line = new CommandLine(new RunTestsCommand());
        CommandLine.ParseResult all = line.parseArgs("--update-snapshot", "tests.nf.test");
        assertEquals(true, all.matchedOptionValue("--update-snapshot", false));
        assertNotNull(all.matchedPositional(0));
        CommandLine.ParseResult named = line.parseArgs("--update-snapshot-name", "versions", "tests.nf.test");
        assertEquals("versions", named.matchedOptionValue("--update-snapshot-name", ""));
        assertNotNull(named.matchedPositional(0));

        FunctionTest test = new FunctionTest(new FunctionTestSuite());
        test.setUpdateSnapshot(true);
        assertTrue(test.isUpdateSnapshot("versions"));
        assertTrue(test.isUpdateSnapshot("data"));
    }
}
