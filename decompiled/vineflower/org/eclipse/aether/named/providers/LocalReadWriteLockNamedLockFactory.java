package org.eclipse.aether.named.providers;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;
import org.eclipse.aether.named.support.ReadWriteLockNamedLock;

@Singleton
@Named("rwlock-local")
public class LocalReadWriteLockNamedLockFactory extends NamedLockFactorySupport {
   public static final String NAME = "rwlock-local";

   protected ReadWriteLockNamedLock createLock(String name) {
      return new ReadWriteLockNamedLock(name, this, new ReentrantReadWriteLock());
   }
}
