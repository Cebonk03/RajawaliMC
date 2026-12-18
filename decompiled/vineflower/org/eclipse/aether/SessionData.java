package org.eclipse.aether;

import java.util.function.Supplier;

public interface SessionData {
   void set(Object var1, Object var2);

   boolean set(Object var1, Object var2, Object var3);

   Object get(Object var1);

   Object computeIfAbsent(Object var1, Supplier<Object> var2);
}
