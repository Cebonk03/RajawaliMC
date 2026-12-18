package org.eclipse.aether.named.providers;

import java.util.concurrent.TimeUnit;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;
import org.eclipse.aether.named.support.NamedLockSupport;

@Singleton
@Named("noop")
public class NoopNamedLockFactory extends NamedLockFactorySupport {
   public static final String NAME = "noop";

   protected NoopNamedLockFactory.NoopNamedLock createLock(String name) {
      return new NoopNamedLockFactory.NoopNamedLock(name, this);
   }

   private static final class NoopNamedLock extends NamedLockSupport {
      private NoopNamedLock(String name, NamedLockFactorySupport factory) {
         super(name, factory);
      }

      @Override
      protected boolean doLockShared(long time, TimeUnit unit) {
         return true;
      }

      @Override
      protected boolean doLockExclusively(long time, TimeUnit unit) {
         return true;
      }

      @Override
      protected void doUnlock() {
      }
   }
}
