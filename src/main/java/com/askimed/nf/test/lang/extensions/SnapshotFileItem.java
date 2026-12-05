package com.askimed.nf.test.lang.extensions;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.askimed.nf.test.App;
import com.askimed.nf.test.lang.extensions.util.SnapshotDiffUtil;

import com.askimed.nf.test.nextflow.NextflowCommand;
import groovy.json.JsonGenerator;
import groovy.json.JsonOutput;
import groovy.json.JsonSlurper;

public class SnapshotFileItem {

	private Object content;

	private String timestamp;

	private Map<String, Object> meta = new HashMap<>();

	public static DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");

	public SnapshotFileItem(Object content) {
		this(SnapshotFileItem.createTimestamp(), content);
	}

	public SnapshotFileItem(String timestamp, Object content) {
		this.timestamp = timestamp;
		this.content = content;
		this.meta.put(App.NAME, App.VERSION);
		this.meta.put("nextflow", NextflowCommand.getVersion());
	}

	public Object getContent() {
		return content;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public Map<String, Object> getMeta() {
		return meta;
	}

	public void setMeta(Map<String, Object> meta) {
		this.meta = meta;
	}

	@Override
	public boolean equals(Object object) {

		if (!(object instanceof SnapshotFileItem)) {
			return false;
		}

		SnapshotFileItem snapshotItem = (SnapshotFileItem) object;

		// Preserve the snapshot serialization of paths and custom objects.
		String actualJson = toString();
		String expectedJson = snapshotItem.toString();
		if (actualJson.equals(expectedJson)) {
			return true;
		}

		JsonSlurper parser = new JsonSlurper();
		if (Objects.equals(parser.parseText(actualJson), parser.parseText(expectedJson))) {
			return true;
		}
		
		throw new RuntimeException(
				"Different Snapshot:\n" + SnapshotDiffUtil.getDiff(snapshotItem, this));

	}

	public static String createTimestamp() {
		return DateTimeFormatter.ISO_DATE_TIME.format(LocalDateTime.now());
	}

	@Override
	public String toString() {
		JsonGenerator jsonGenerator = SnapshotFile.createJsonGenerator();
		String json = jsonGenerator.toJson(getContent());
		String prettyJson = JsonOutput.prettyPrint(json);
		return prettyJson;
	}


}
