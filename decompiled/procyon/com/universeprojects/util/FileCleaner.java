// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import java.util.Comparator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Objects;
import java.util.List;
import java.io.File;

public class FileCleaner
{
    public static void cleanFiles(final String folderName, final int age, final int count) {
        final File folder = new File(folderName);
        if (!folder.isDirectory()) {
            System.err.println("Couldn't find the folder \"" + folder.getPath() + "\"! Check to make sure it's spelled correctly and is actually a folder.");
            return;
        }
        final List<File> files = Arrays.stream((Object[])Objects.requireNonNull((T[])folder.listFiles())).collect((Collector<? super Object, ?, List<File>>)Collectors.toList());
        if (files.isEmpty()) {
            return;
        }
        if (age > -1) {
            removeOldFiles(files, age);
        }
        if (count > -1) {
            limitFileCount(files, count);
        }
    }
    
    private static void removeOldFiles(final List<File> files, final int age) {
        final long ageInMillis = age * 24L * 60L * 60L * 1000L;
        final long currentTime = System.currentTimeMillis();
        files.removeIf(file -> {
            if (currentTime - file.lastModified() > ageInMillis) {
                file.delete();
                return true;
            }
            else {
                return false;
            }
        });
    }
    
    private static void limitFileCount(final List<File> files, final int maxCount) {
        files.sort(Comparator.comparingLong(File::lastModified));
        while (files.size() > maxCount) {
            files.remove(0).delete();
        }
    }
}
