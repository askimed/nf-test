package com.askimed.nf.test.nextflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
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

    @Test
    void getVersion() {
		assertNotEquals("unknown", NextflowCommand.getVersion());
    }

	@Test
	public void testMergeExternalParams(@TempDir Path launchDir) throws Exception {
		Files.writeString(launchDir.resolve("special values.yml"), "label: from-file\nkeep: from-yaml\n");
		Files.writeString(launchDir.resolve("external.json"), "{\"label\":\"from-file\",\"keep\":\"from-json\"}");

		NextflowCommand command = new NextflowCommand();
		command.setLaunchDir(launchDir.toFile());
		command.setParams(Map.of("label", "override"));
		List<String> yamlOptions = NextflowCommand.parseOptions("-params-file \"special values.yml\" --extra");
		assertEquals(Map.of("label", "override", "keep", "from-yaml"), command.mergeParamsFile(yamlOptions));
		assertEquals(List.of("--extra"), yamlOptions);

		List<String> jsonOptions = NextflowCommand.parseOptions("-params-file=external.json");
		assertEquals(Map.of("label", "override", "keep", "from-json"), command.mergeParamsFile(jsonOptions));
		assertEquals(List.of(), jsonOptions);
	}

	@Test
	public void testInvalidExternalParams(@TempDir Path launchDir) throws Exception {
		Files.writeString(launchDir.resolve("not-a-map.yml"), "- value");
		NextflowCommand command = new NextflowCommand();
		command.setLaunchDir(launchDir.toFile());
		assertThrows(IOException.class,
			() -> command.mergeParamsFile(NextflowCommand.parseOptions("-params-file")));
		assertThrows(IOException.class,
			() -> command.mergeParamsFile(NextflowCommand.parseOptions("-params-file=not-a-map.yml")));
		assertThrows(IOException.class,
			() -> command.mergeParamsFile(NextflowCommand.parseOptions("-params-file=a.yml -params-file=b.yml")));
	}
}
