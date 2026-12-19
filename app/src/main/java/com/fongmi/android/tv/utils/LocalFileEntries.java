package com.fongmi.android.tv.utils;

import com.github.catvod.utils.Path;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class LocalFileEntries {
    private LocalFileEntries() {}

    public static List<File> list(File directory, boolean directoriesOnly) {
        List<File> entries = new ArrayList<>();
        // File.listFiles() can abort inside NewStringUTF before a Java filter or catch can run.
        try (DirectoryStream<java.nio.file.Path> stream = Files.newDirectoryStream(directory.toPath())) {
            for (java.nio.file.Path path : stream) {
                File file = toFile(path);
                if (file != null && (!directoriesOnly || file.isDirectory())) entries.add(file);
            }
        } catch (IOException | DirectoryIteratorException | SecurityException ignored) {
            // A removable volume may disappear mid-scan. Keep any entries already read.
        }
        File[] sorted = entries.toArray(new File[0]);
        Path.sort(sorted);
        return Arrays.asList(sorted);
    }

    static File toFile(java.nio.file.Path path) {
        // A malformed byte sequence can decode to the name of a different, valid file.
        File file = path.toFile();
        return path.equals(file.toPath()) ? file : null;
    }
}
