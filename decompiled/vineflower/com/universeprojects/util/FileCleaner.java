package com.universeprojects.util;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FileCleaner {
   public static void cleanFiles(String folderName, int age, int count) {
      File folder = new File(folderName);
      if (!folder.isDirectory()) {
         System.err.println("Couldn't find the folder \"" + folder.getPath() + "\"! Check to make sure it's spelled correctly and is actually a folder.");
      } else {
         List<File> files = Arrays.stream(Objects.requireNonNull(folder.listFiles())).collect(Collectors.toList());
         if (!files.isEmpty()) {
            if (age > -1) {
               removeOldFiles(files, age);
            }

            if (count > -1) {
               limitFileCount(files, count);
            }
         }
      }
   }

   private static void removeOldFiles(List<File> files, int age) {
      long ageInMillis = age * 24L * 60L * 60L * 1000L;
      long currentTime = System.currentTimeMillis();
      files.removeIf(file -> {
         if (currentTime - file.lastModified() > ageInMillis) {
            file.delete();
            return true;
         } else {
            return false;
         }
      });
   }

   private static void limitFileCount(List<File> files, int maxCount) {
      files.sort(Comparator.comparingLong(File::lastModified));

      while (files.size() > maxCount) {
         files.remove(0).delete();
      }
   }
}
