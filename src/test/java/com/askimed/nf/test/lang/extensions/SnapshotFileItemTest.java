package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class SnapshotFileItemTest {

	@Test
	void comparesNumericValuesWithoutRequiringTheSameNotation() {
		SnapshotFileItem decimal = snapshot(new BigDecimal("0.00010"));
		SnapshotFileItem scientific = snapshot(new BigDecimal("1.0E-4"));

		assertTrue(decimal.equals(scientific));
		assertTrue(scientific.equals(snapshot(1e-4)));
		assertThrows(RuntimeException.class, () -> decimal.equals(snapshot(new BigDecimal("0.00011"))));
		assertThrows(RuntimeException.class, () -> decimal.equals(snapshot("0.00010")));
	}

	private SnapshotFileItem snapshot(Object value) {
		return new SnapshotFileItem(Map.of("rows", List.of(Map.of("value", value))));
	}
}
