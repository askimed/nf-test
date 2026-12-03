package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;

public class PathExtensionTest {

	@TempDir
	Path directory;

	@Test
	public void testGrepLinesGzip() throws Exception {
		Path compressed = directory.resolve("samples.txt.gz");
		try (var output = new GZIPOutputStream(Files.newOutputStream(compressed))) {
			output.write("header\nlabel=sample_12\nskip\nlabel=sample_5\n".getBytes(StandardCharsets.UTF_8));
		}
		Binding binding = new Binding();
		binding.setVariable("compressed", compressed);
		GroovyShell shell = new GroovyShell(binding);
		assertEquals(List.of("label=sample_12", "label=sample_5"),
				shell.evaluate("compressed.grepLinesGzip('sample_[0-9]+')"));
		assertEquals(List.of(), shell.evaluate("compressed.grepLinesGzip('missing')"));
		assertEquals(List.of("header", "label=sample_12"),
				shell.evaluate("compressed.grepLinesGzip(0, 1)"));
	}
}
