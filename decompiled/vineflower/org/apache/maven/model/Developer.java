package org.apache.maven.model;

import java.io.Serializable;

public class Developer extends Contributor implements Serializable, Cloneable {
   private String id;

   public Developer clone() {
      try {
         return (Developer)super.clone();
      } catch (Exception ex) {
         throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
      }
   }

   public String getId() {
      return this.id;
   }

   public void setId(String id) {
      this.id = id;
   }

   @Override
   public String toString() {
      return "Developer {id=" + this.id + ", " + super.toString() + "}";
   }
}
