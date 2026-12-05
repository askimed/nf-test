package com.askimed.nf.test.lang.extensions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.askimed.nf.test.core.ITest;
import com.askimed.nf.test.core.ITestSuite;

public class SnapshotNameTest {

	@Test
	public void rejectsReservedSnapshotName(@TempDir Path tempDir) throws Exception {
		SnapshotFile file = new SnapshotFile(tempDir.resolve("example.snap").toString());
		ITestSuite suite = (ITestSuite) Proxy.newProxyInstance(
				ITestSuite.class.getClassLoader(), new Class<?>[] { ITestSuite.class },
				(proxy, method, arguments) -> method.getName().equals("getSnapshot") ? file : null);
		ITest test = (ITest) Proxy.newProxyInstance(
				ITest.class.getClassLoader(), new Class<?>[] { ITest.class },
				(proxy, method, arguments) -> method.getName().equals("getTestSuite") ? suite : false);

		Snapshot snapshot = new Snapshot("content", test);
		IllegalArgumentException error = assertThrows(
				IllegalArgumentException.class, () -> snapshot.match("mapping"));
		assertTrue(error.getMessage().contains("reserved"));

		assertTrue(snapshot.match("sample-mapping"));
		assertEquals("content", file.getSnapshot("sample-mapping").getContent());
	}
}
