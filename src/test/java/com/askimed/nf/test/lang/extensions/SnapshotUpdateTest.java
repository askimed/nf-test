package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.askimed.nf.test.commands.RunTestsCommand;
import com.askimed.nf.test.lang.function.FunctionTest;
import com.askimed.nf.test.lang.function.FunctionTestSuite;

import picocli.CommandLine;

class SnapshotUpdateTest {

    @TempDir
    Path directory;

    @Test
    void selectiveUpdateLeavesOtherSnapshotsUnchanged() throws Exception {
        String filename = directory.resolve("tests.nf.test").toString();
        FunctionTestSuite suite = new FunctionTestSuite();
        suite.setFilename(filename);
        SnapshotFile seeded = new SnapshotFile(filename + ".snap");
        seeded.createSnapshot("versions", "old version");
        seeded.createSnapshot("data", "old data");
        seeded.save();

        FunctionTest test = new FunctionTest(suite);
        test.setUpdateSnapshot(true);
        test.setUpdateSnapshotName("versions");
        assertTrue(new Snapshot("new version", test).match("versions"));
        assertThrows(RuntimeException.class, () -> new Snapshot("different", test).match("data"));
        assertThrows(RuntimeException.class, () -> new Snapshot("new", test).match("missing"));

        SnapshotFile reread = new SnapshotFile(filename + ".snap");
        assertEquals("new version", reread.getSnapshot("versions").getContent());
        assertEquals("old data", reread.getSnapshot("data").getContent());
        assertNull(reread.getSnapshot("missing"));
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
