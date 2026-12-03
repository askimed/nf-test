package com.askimed.nf.test.nextflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class NextflowCommandTest {

	@Test
	public void testParseOptions() {

		List<String> options = NextflowCommand.parseOptions("--a --b");
		assertEquals(2, options.size());

		options = NextflowCommand.parseOptions("--a \"value with space\" --b");
		assertEquals(3, options.size());
		assertEquals("--a", options.get(0));
		assertEquals("value with space", options.get(1));
		assertEquals("--b", options.get(2));
	}

	@TempDir
	Path directory;

	@Test
	public void testCaptureWorkflowOutputWithoutVerbose() throws Exception {
		Path script = directory.resolve("main.nf");
		Files.writeString(script, "workflow { log.info 'stdout-marker'; System.err.println('stderr-marker') }");
		try {
			for (boolean verbose : List.of(true, false)) {
				Path stdout = directory.resolve("stdout-" + verbose);
				Path stderr = directory.resolve("stderr-" + verbose);
				NextflowCommand.setVerbose(verbose);
				NextflowCommand command = new NextflowCommand();
				command.setScript(script.toString());
				command.setParams(Map.of());
				command.setLaunchDir(directory.toFile());
				command.setOut(stdout.toFile());
				command.setErr(stderr.toFile());

				assertEquals(0, command.execute());
				assertTrue(Files.readString(stdout).contains("stdout-marker"));
				assertTrue(Files.readString(stderr).contains("stderr-marker"));
			}
		} finally {
			NextflowCommand.setVerbose(false);
		}
	}

    @Test
    void getVersion() {
		assertNotEquals("unknown", NextflowCommand.getVersion());
    }
}
