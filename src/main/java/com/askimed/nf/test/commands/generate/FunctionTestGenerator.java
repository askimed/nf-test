package com.askimed.nf.test.commands.generate;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.codehaus.groovy.ast.ASTNode;
import org.codehaus.groovy.ast.ClassNode;
import org.codehaus.groovy.ast.MethodNode;
import org.codehaus.groovy.ast.builder.AstBuilder;
import org.codehaus.groovy.control.CompilePhase;

import com.askimed.nf.test.nextflow.NextflowScript;
import com.askimed.nf.test.util.AnsiColors;
import com.askimed.nf.test.util.FileUtil;

import groovy.lang.Writable;
import groovy.text.SimpleTemplateEngine;

public class FunctionTestGenerator implements ITestGenerator {

	public static final String TEMPLATE = "FunctionTestTemplate.nf.test";

	public int generate(File source, File target) throws Exception {

		System.out.println("Load source file '" + source.getAbsolutePath() + "'");

		boolean librarySource = source.getName().endsWith(".groovy")
				&& source.toPath().toAbsolutePath().normalize().startsWith(Path.of("lib").toAbsolutePath());
		List<String> functions;
		if (librarySource) {
			functions = getLibraryFunctions(source);
		} else {
			NextflowScript script = new NextflowScript(source);
			script.load();
			functions = script.getFunctions();
		}

		if (functions.isEmpty()) {
			System.out.println(AnsiColors.yellow("Skipped. No function definition found."));
			return 0;
		}
		System.out.println("Found " + functions.size() + " functions: " + functions);

		if (target.exists()) {
			System.out.println(
					AnsiColors.yellow("Skipped. Test file '" + target.getAbsolutePath() + "' already exists."));
			return 0;
		}

		Map<Object, Object> binding = new HashMap<Object, Object>();
		binding.put("name", source.getName());
		binding.put("script", librarySource ? null : source.getPath());
		binding.put("functions", functions);

		URL templateUrl = FunctionTestGenerator.class.getResource(TEMPLATE);
		SimpleTemplateEngine engine = new SimpleTemplateEngine();
		Writable template = engine.createTemplate(templateUrl).make(binding);

		File parent = target.getParentFile();
		FileUtil.createDirectory(parent);

		FileUtil.write(target, template);

		System.out.println(AnsiColors.green("Wrote function test file '" + target.getAbsolutePath() + ""));

		return 1;

	}

	private List<String> getLibraryFunctions(File source) throws IOException {
		Set<String> functions = new LinkedHashSet<>();
		List<ASTNode> nodes = new AstBuilder().buildFromString(CompilePhase.CONVERSION, false,
				FileUtil.readFileAsString(source));
		for (ASTNode node : nodes) {
			if (!(node instanceof ClassNode type) || type.isScript()) {
				continue;
			}
			for (MethodNode method : type.getMethods()) {
				if (method.isPublic() && method.isStatic() && method.getDeclaringClass() == type) {
					functions.add(type.getName() + "." + method.getName());
				}
			}
		}
		return List.copyOf(functions);
	}

}
