package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.askimed.nf.test.lang.function.FunctionTest;
import com.askimed.nf.test.lang.function.FunctionTestSuite;

public class SnapshotTest {

	@TempDir
	Path directory;

	private FunctionTestSuite newSuite() {
		FunctionTestSuite suite = new FunctionTestSuite();
		suite.setFilename(directory.resolve("shared.nf.test").toString());
		return suite;
	}

	@Test
	public void testSharedSnapshotAcrossTests() throws Exception {
		FunctionTestSuite suite = newSuite();
		FunctionTest first = new FunctionTest(suite);
		FunctionTest second = new FunctionTest(suite);

		assertTrue(new Snapshot("same content", first).match("!shared"));
		assertTrue(new Snapshot("same content", second).match("!shared"));

		FunctionTest test = new FunctionTest(newSuite());
		test.setCIMode(true);
		assertTrue(new Snapshot("same content", test).match("!shared"));
		RuntimeException mismatch = assertThrows(RuntimeException.class,
				() -> new Snapshot("different content", test).match("!shared"));
		assertTrue(mismatch.getMessage().startsWith("Different Snapshot:"));
	}

	@Test
	public void testSharedSnapshotUpdateUsesFirstMatch() throws Exception {
		assertTrue(new Snapshot("old content", new FunctionTest(newSuite())).match("!shared"));

		FunctionTestSuite suite = newSuite();
		FunctionTest first = new FunctionTest(suite);
		FunctionTest second = new FunctionTest(suite);
		first.setUpdateSnapshot(true);
		second.setUpdateSnapshot(true);
		assertTrue(new Snapshot("new content", first).match("!shared"));
		assertTrue(new Snapshot("new content", second).match("!shared"));
		RuntimeException mismatch = assertThrows(RuntimeException.class,
				() -> new Snapshot("different content", second).match("!shared"));
		assertTrue(mismatch.getMessage().startsWith("Different Snapshot:"));
		assertEquals("new content", newSuite().getSnapshot().getSnapshot("!shared").getContent());
	}

	@Test
	public void testDuplicateSnapshotsRequireExplicitSharing() throws Exception {
		FunctionTest test = new FunctionTest(newSuite());
		assertTrue(new Snapshot("content", test).match("ordinary"));
		assertThrows(RuntimeException.class, () -> new Snapshot("content", test).match("ordinary"));

		test.name("!implicit");
		assertTrue(new Snapshot("content", test).match());
		assertThrows(RuntimeException.class, () -> new Snapshot("content", test).match());
		assertThrows(RuntimeException.class, () -> new Snapshot("content", test).match("!implicit"));
	}

	@Test
	public void testMissingSharedSnapshotInCiMode() {
		FunctionTest test = new FunctionTest(newSuite());
		test.setCIMode(true);
		RuntimeException missing = assertThrows(RuntimeException.class, () -> new Snapshot("content", test).match("!shared"));
		assertTrue(missing.getMessage().contains("snapshot with id '!shared' not found"));
		assertFalse(Files.exists(directory.resolve("shared.nf.test.snap")));
	}

}
