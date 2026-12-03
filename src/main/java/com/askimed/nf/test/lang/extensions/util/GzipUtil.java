package com.askimed.nf.test.lang.extensions.util;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

public class GzipUtil {

	public static List<String> readLines(Path path) throws FileNotFoundException, IOException {
		return readLines(path, -1, -1);
	}

	public static String readLine(Path path, int start) throws FileNotFoundException, IOException {

		GZIPInputStream gzip = null;

		try {
			gzip = new GZIPInputStream(new FileInputStream(path.toFile()));
			BufferedReader br = new BufferedReader(new InputStreamReader(gzip));
			String line = null;
			int lineNumber = 0;
			while ((line = br.readLine()) != null) {
				if (lineNumber == start) {
					br.close();
					return line;
				}
				lineNumber++;
			}

		} finally {
			gzip.close();
		}
		return null;

	}

	public static List<String> readLines(Path path, int start, int end) throws FileNotFoundException, IOException {

		GZIPInputStream gzip = null;

		try {
			gzip = new GZIPInputStream(new FileInputStream(path.toFile()));
			BufferedReader br = new BufferedReader(new InputStreamReader(gzip));
			List<String> lines = new Vector<String>();
			String line = null;
			int lineNumber = 0;
			while ((line = br.readLine()) != null) {
				if (start != -1) {
					if (lineNumber >= start && lineNumber <= end) {
						lines.add(line);
					}
				} else {
					lines.add(line);
				}
				lineNumber++;
			}
			return lines;

		} finally {
			gzip.close();
		}

	}

	public static List<String> grepLines(Path path, String regex) throws IOException {
		Pattern pattern = Pattern.compile(regex);
		List<String> matches = new ArrayList<>();
		try (var input = Files.newInputStream(path);
				var gzip = new GZIPInputStream(input);
				var reader = new BufferedReader(new InputStreamReader(gzip))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (pattern.matcher(line).find()) {
					matches.add(line);
				}
			}
		}
		return matches;
	}

	public static String readText(Path path) throws FileNotFoundException, IOException {

		GZIPInputStream gzip = null;

		try {

			gzip = new GZIPInputStream(new FileInputStream(path.toFile()));
			BufferedReader br = new BufferedReader(new InputStreamReader(gzip));
			String line = null;
			StringBuilder text = new StringBuilder();
			int i = 0;
			while ((line = br.readLine()) != null) {
				if (i > 0) {
					text.append("\n");
				}
				text.append(line);
				i++;
			}
			return text.toString();

		} finally {
			gzip.close();
		}

	}

}
