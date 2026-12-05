package com.askimed.nf.test.commands;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

import com.askimed.nf.test.commands.generate.FunctionTestGenerator;
import com.askimed.nf.test.commands.generate.ITestGenerator;
import com.askimed.nf.test.commands.generate.PipelineTestGenerator;
import com.askimed.nf.test.commands.generate.ProcessTestGenerator;
import com.askimed.nf.test.commands.generate.WorkflowTestGenerator;
import com.askimed.nf.test.config.Config;
import com.askimed.nf.test.util.AnsiColors;
import com.askimed.nf.test.util.FileUtil;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ScopeType;

@Command(name = "generate")
public class GenerateTestsCommand implements Callable<Integer> {

	public static final String TEST_DIRECTORY = "tests";

	@Option(names = "--output-dir", scope = ScopeType.INHERIT,
			description = "Write generated test files directly to this directory")
	private File outputDir;

	@Command(name = "process")
	public Integer process(@Parameters(description = "source files") List<File> scripts) {

		return generate(scripts, new ProcessTestGenerator());

	}

	@Command(name = "workflow")
	public Integer workflow(@Parameters(description = "source files") List<File> scripts) {

		return generate(scripts, new WorkflowTestGenerator());

	}

	@Command(name = "pipeline")
	public Integer pipeline(@Parameters(description = "source files") List<File> scripts) {

		return generate(scripts, new PipelineTestGenerator());

	}

	@Command(name = "function")
	public Integer function(@Parameters(description = "source files") List<File> scripts) {

		return generate(scripts, new FunctionTestGenerator());

	}

	protected int generate(List<File> scripts, ITestGenerator generator) {

		Config config = null;

		try {

			File configFile = new File(Config.FILENAME);

			if (configFile.exists()) {

				config = Config.parse(configFile);

			} else {
				System.out.println(AnsiColors.red("Error: This pipeline has no nf-test config file."));
				return 2;
			}

		} catch (Exception e) {

			System.out.println(AnsiColors.red("Error: Syntax errors in nf-test config file: " + e));
			return 2;

		}

		try {

			int count = 0;

			if (scripts.isEmpty()) {
				System.out.println(AnsiColors.red("Error: No script files provided."));
				return 1;
			}

			if (outputDir != null) {
				if (outputDir.getPath().isEmpty() || (outputDir.exists() && !outputDir.isDirectory())) {
					System.out.println(AnsiColors.red("Error: --output-dir must name a directory."));
					return 1;
				}
				Set<String> names = new HashSet<>();
				for (File script : scripts) {
					if (!names.add(script.getName())) {
						System.out.println(AnsiColors.red("Error: Multiple input scripts named '" + script.getName()
								+ "'. Run generate with a different --output-dir for each."));
						return 1;
					}
				}
			}

			for (File script : scripts) {
				if (!script.exists()) {
					System.out.println(AnsiColors.red("Error: script '" + script.getAbsolutePath() + "' not found."));
					return 1;
				}

				File target = outputDir == null
						? new File(FileUtil.path(config.getTestsDir(), script.getPath() + ".test"))
						: new File(outputDir, script.getName() + ".test");

				System.out.println();
				count += generator.generate(script, target);

			}

			System.out.println();
			System.out.println(AnsiColors.green("SUCCESS:") + " Generated " + count + " test files.");
			System.out.println();

			return 0;

		} catch (Throwable e) {

			System.out.println(AnsiColors.red("Error: " + e));
			return 1;

		}
	}

	@Override
	public Integer call() throws Exception {
		System.out.println("Error: Subcommand needed: 'workflow' or 'process' ");
		return 1;
	}

}
