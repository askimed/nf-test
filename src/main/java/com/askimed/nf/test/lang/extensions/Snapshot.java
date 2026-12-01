package com.askimed.nf.test.lang.extensions;

import com.askimed.nf.test.core.ITest;
import com.askimed.nf.test.util.ObjectUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Snapshot {

	private Object actual;

	private ITest test;

	private SnapshotFile file;

	private static Logger log = LoggerFactory.getLogger(Snapshot.class);

	public Snapshot(Object actual, ITest test) {
		this.actual = actual;
		this.file = test.getTestSuite().getSnapshot();
		this.test = test;
	}

	public boolean match() throws IOException {
		return match(test.getName(), false);
	}

	public Snapshot md5() {
		actual = ObjectUtil.getMd5(actual);
		return this;
	}

	public boolean match(String id) throws IOException {
		return match(id, id != null && id.startsWith("!"));
	}

	private boolean match(String id, boolean shared) throws IOException {

		boolean alreadyMatched = file.getActiveSnapshots().contains(id);
		if (alreadyMatched && (!shared || !file.getSharedSnapshots().contains(id))) {
			throw new RuntimeException("A snapshot with id '" + id + "' already exists. " +
					"Snapshot ids have to be unique, and a test can only have one unnamed snapshot.");
		}

		SnapshotFileItem expected = file.getSnapshot(id);
		if (expected == null && test.isCIMode()) {
			throw new RuntimeException("CI mode activated and snapshot with id '" + id + "' not found.");
		}
		if (shared) {
			file.getSharedSnapshots().add(id);
		}
		// new snapshot --> create snapshot
		if (expected == null) {
			log.debug("Snapshot '{}' not found.", id);
			file.createSnapshot(id, actual);
			file.save();
			return true;
		}

		try {
			// compare actual snapshot with expected
			boolean match = new SnapshotFileItem(actual).equals(expected);
			log.debug("Snapshots '{}' match.", id);
			return match;
		} catch (Exception e) {
			// Only the first match may update the baseline for a shared snapshot.
			if (test.isUpdateSnapshot() && !alreadyMatched) {
				log.debug("Snapshots '{}' do not match. Update snapshots flag set.", id);
				file.updateSnapshot(id, actual);
				file.save();
				return true;
			} else {
				log.debug("Snapshots '{}' do not match.", id);
				throw e;
			}
		}

	}

	public void view() {

	}

}
