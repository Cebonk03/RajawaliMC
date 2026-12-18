package org.apache.maven.model;

import java.io.Serializable;

public class FileSet extends PatternSet implements Serializable, Cloneable {
   private String directory;

   public FileSet clone() {
      try {
         return (FileSet)super.clone();
      } catch (Exception ex) {
         throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
      }
   }

   public String getDirectory() {
      return this.directory;
   }

   public void setDirectory(String directory) {
      this.directory = directory;
   }

   @Override
   public String toString() {
      return "FileSet {directory: " + this.getDirectory() + ", " + super.toString() + "}";
   }
}
