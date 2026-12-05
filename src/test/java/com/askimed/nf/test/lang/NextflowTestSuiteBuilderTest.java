package com.askimed.nf.test.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class NextflowTestSuiteBuilderTest {

	@Test
	public void allowsParameterWithTheScriptBasename(@TempDir Path directory) throws Throwable {
		Path file = directory.resolve("example.test");
		Files.writeString(file, """
				nextflow_pipeline {
				    name "Example"
				    script "main.nf"
				    test("has a parameter named example") {
				        when {
				            params {
				                example = true
				            }
				        }
				        then {
				            assert workflow.success
				        }
				    }
				}
				""");

		var suite = TestSuiteBuilder.parse(file.toFile());
		assertEquals(1, suite.getTests().size());
		assertEquals(file.toAbsolutePath().toString(), suite.getFilename());
	}

	@Test
	public void testParse() throws Throwable {
		File file = new File("test-data/workflow/libs/hello.nf.test");
		assertEquals(4, TestSuiteBuilder.parse(file).getTests().size());
	}
	
}
