package com.fongmi.android.tv.ui.activity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class FilePickerEntriesTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void rejectsMalformedBytesWithoutAliasingAnActualReplacementCharacter() throws Exception {
        File valid = folder.newFile("okq\uFFFDjar");
        // Path.toUri() keeps the file:/// form so the Unix provider receives the raw 0xc6 byte.
        URI malformed = URI.create(folder.getRoot().toPath().toUri().toASCIIString() + "okq%C6jar");
        assertNull(FilePickerEntries.toFile(Paths.get(malformed)));
        assertEquals(valid, FilePickerEntries.toFile(valid.toPath()));
    }

    @Test
    public void listsFilesAndFoldersInBothPickerModes() throws Exception {
        File last = folder.newFile("本地+配置.json");
        File first = folder.newFile("A.json");
        File dir = folder.newFolder("z");
        assertEquals(Arrays.asList(dir, first, last), FilePickerEntries.list(folder.getRoot(), false));
        assertEquals(Collections.singletonList(dir), FilePickerEntries.list(folder.getRoot(), true));
        assertTrue(FilePickerEntries.list(dir, false).isEmpty());
        assertTrue(FilePickerEntries.list(new File(dir, "missing"), false).isEmpty());
    }
}
