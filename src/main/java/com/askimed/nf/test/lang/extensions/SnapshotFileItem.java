package com.askimed.nf.test.lang.extensions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import com.askimed.nf.test.App;
import com.askimed.nf.test.lang.extensions.util.SnapshotDiffUtil;

import com.askimed.nf.test.nextflow.NextflowCommand;
import groovy.json.JsonGenerator;
import groovy.json.JsonOutput;

public class SnapshotFileItem {

	private static JsonGenerator createComparisonGenerator() {
		return SnapshotFile.createJsonGenerator(new JsonGenerator.Options().addConverter(new JsonGenerator.Converter() {
				@Override
				public boolean handles(Class<?> type) {
					return Number.class.isAssignableFrom(type);
				}

				@Override
				public Object convert(Object value, String key) {
					return new BigDecimal(value.toString()).stripTrailingZeros();
				}
		}));
	}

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

		// At the moment it is easier to compare json output (since md5 hash and
		// filenames)

		if (toString().equals(snapshotItem.toString())) {
			return true;
		}

		JsonGenerator comparisonGenerator = createComparisonGenerator();
		if (comparisonGenerator.toJson(content).equals(comparisonGenerator.toJson(snapshotItem.content))) {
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
