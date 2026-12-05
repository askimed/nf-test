package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SnapshotFileTest {

	@Test
	public void savesSnapshotWithFinalNewline(@TempDir Path tempDir) throws Exception {
		Path path = tempDir.resolve("sample.snap");
		SnapshotFile file = new SnapshotFile(path.toString());
		file.createSnapshot("example", "content");
		file.save();

		assertTrue(Files.readString(path).endsWith("}\n"));
		assertEquals("content", new SnapshotFile(path.toString()).getSnapshot("example").getContent());
	}
}
