package org.eclipse.aether.impl;

public interface RepositorySystemLifecycle {
   void systemEnded();

   void addOnSystemEndedHandler(Runnable var1);
}
