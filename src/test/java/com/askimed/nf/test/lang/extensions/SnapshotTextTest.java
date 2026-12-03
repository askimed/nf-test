package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import groovy.json.JsonSlurper;

public class SnapshotTextTest {

	@TempDir
	Path directory;

	@Test
	public void testRelativeTextAndExplicitFile() throws Exception {
		Path present = Files.writeString(directory.resolve("main.nf"), "local file");
		String relative = Path.of("").toAbsolutePath().relativize(present).toString();
		var generator = SnapshotFile.createJsonGenerator();
		var parser = new JsonSlurper();

		assertEquals(List.of(relative, relative + ".missing"),
				parser.parseText(generator.toJson(List.of(relative, relative + ".missing"))));
		assertTrue(generator.toJson(present).contains("main.nf:md5,"));
		assertTrue(generator.toJson(present.toString()).contains("main.nf:md5,"));
		assertEquals(generator.toJson(present), generator.toJson(Path.of(relative)));
		assertThrows(RuntimeException.class, () -> generator.toJson(directory.resolve("missing.txt")));
	}
}
