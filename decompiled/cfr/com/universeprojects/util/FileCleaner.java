/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FileCleaner {
    private static transient /* synthetic */ String AePhFkpRpi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void cleanFiles(String folderName, int age, int count) {
        File folder = new File(folderName);
        if (!folder.isDirectory()) {
            System.err.println("Couldn't find the folder \"" + folder.getPath() + "\"! Check to make sure it's spelled correctly and is actually a folder.");
            return;
        }
        List<File> files = Arrays.stream(Objects.requireNonNull(folder.listFiles())).collect(Collectors.toList());
        if (files.isEmpty()) {
            return;
        }
        if (age > -1) {
            FileCleaner.removeOldFiles(files, age);
        }
        if (count > -1) {
            FileCleaner.limitFileCount(files, count);
        }
    }

    private static void removeOldFiles(List<File> files, int age) {
        long ageInMillis = (long)age * 24L * 60L * 60L * 1000L;
        long currentTime = System.currentTimeMillis();
        files.removeIf(file -> {
            if (currentTime - file.lastModified() > ageInMillis) {
                file.delete();
                return true;
            }
            return false;
        });
    }

    private static void limitFileCount(List<File> files, int maxCount) {
        files.sort(Comparator.comparingLong(File::lastModified));
        while (files.size() > maxCount) {
            files.remove(0).delete();
        }
    }
}

