package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Map;

import org.junit.jupiter.api.Test;

import groovy.json.JsonSlurper;

public class SnapshotFileTest {

	@Test
	public void testEmptyStringRemainsLiteral() {
		String json = SnapshotFile.createJsonGenerator().toJson(Map.of("optional", ""));
		Map<?, ?> snapshot = (Map<?, ?>) new JsonSlurper().parseText(json);
		String optional = assertInstanceOf(String.class, snapshot.get("optional"));
		assertEquals("", optional);
	}
}
