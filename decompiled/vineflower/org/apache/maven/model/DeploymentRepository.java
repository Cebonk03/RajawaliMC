package org.apache.maven.model;

import java.io.Serializable;

public class DeploymentRepository extends Repository implements Serializable, Cloneable {
   private boolean uniqueVersion = true;

   public DeploymentRepository clone() {
      try {
         return (DeploymentRepository)super.clone();
      } catch (Exception ex) {
         throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
      }
   }

   public boolean isUniqueVersion() {
      return this.uniqueVersion;
   }

   public void setUniqueVersion(boolean uniqueVersion) {
      this.uniqueVersion = uniqueVersion;
   }
}
