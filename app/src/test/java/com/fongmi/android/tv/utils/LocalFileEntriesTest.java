package com.fongmi.android.tv.utils;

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

public class LocalFileEntriesTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void rejectsMalformedBytesWithoutAliasingAnActualReplacementCharacter() throws Exception {
        File valid = folder.newFile("okq\uFFFDjar");
        // Path.toUri() keeps the file:/// form so the Unix provider receives the raw 0xc6 byte.
        URI malformed = URI.create(folder.getRoot().toPath().toUri().toASCIIString() + "okq%C6jar");
        assertNull(LocalFileEntries.toFile(Paths.get(malformed)));
        assertEquals(valid, LocalFileEntries.toFile(valid.toPath()));
    }

    @Test
    public void listsFilesAndFoldersInBothPickerModes() throws Exception {
        File last = folder.newFile("本地+配置.json");
        File first = folder.newFile("A.json");
        File dir = folder.newFolder("z");
        assertEquals(Arrays.asList(dir, first, last), LocalFileEntries.list(folder.getRoot(), false));
        assertEquals(Collections.singletonList(dir), LocalFileEntries.list(folder.getRoot(), true));
        assertTrue(LocalFileEntries.list(dir, false).isEmpty());
        assertTrue(LocalFileEntries.list(new File(dir, "missing"), false).isEmpty());
    }
}
