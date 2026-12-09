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
import org.codehaus.groovy.runtime.GStringImpl;

public class SnapshotTextTest {

	@TempDir
	Path directory;

	@Test
	public void testRelativeTextAndExplicitFile() throws Exception {
		Path present = Files.writeString(directory.resolve("main.nf"), "local file");
		String relative = "pom.xml";
		var computedName = new GStringImpl(new Object[]{"pom"}, new String[]{"", ".xml"});
		var generator = SnapshotFile.createJsonGenerator();
		var parser = new JsonSlurper();

		assertEquals(List.of(".", relative, relative + ".missing", relative),
				parser.parseText(generator.toJson(List.of(".", relative, relative + ".missing", computedName))));
		assertTrue(generator.toJson(present).contains("main.nf:md5,"));
		assertTrue(generator.toJson(present.toString()).contains("main.nf:md5,"));
		assertEquals(generator.toJson(present), generator.toJson(present.toFile()));
		assertTrue(generator.toJson(Path.of(relative)).contains("pom.xml:md5,"));
		assertThrows(RuntimeException.class, () -> generator.toJson(directory.resolve("missing.txt")));
	}
}
