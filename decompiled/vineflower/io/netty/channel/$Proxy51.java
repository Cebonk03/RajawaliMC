package io.netty.channel;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;

final class $Proxy51 extends Proxy implements ChannelHandlerMask.Skip {
   private static final Method m0;
   private static final Method m1;
   private static final Method m2;
   private static final Method m3;

   public $Proxy51(InvocationHandler param1) {
      super(var1);
   }

   @Override
   public final int hashCode() {
      try {
         return (Integer)super.h.invoke(this, m0, null);
      } catch (Error | RuntimeException var2) {
         throw var2;
      } catch (Throwable var3) {
         throw new UndeclaredThrowableException(var3);
      }
   }

   @Override
   public final boolean equals(Object var1) {
      try {
         return (Boolean)super.h.invoke(this, m1, new Object[]{var1});
      } catch (Error | RuntimeException var2) {
         throw var2;
      } catch (Throwable var3) {
         throw new UndeclaredThrowableException(var3);
      }
   }

   @Override
   public final String toString() {
      try {
         return (String)super.h.invoke(this, m2, null);
      } catch (Error | RuntimeException var2) {
         throw var2;
      } catch (Throwable var3) {
         throw new UndeclaredThrowableException(var3);
      }
   }

   @Override
   public final Class annotationType() {
      try {
         return (Class)super.h.invoke(this, m3, null);
      } catch (Error | RuntimeException var2) {
         throw var2;
      } catch (Throwable var3) {
         throw new UndeclaredThrowableException(var3);
      }
   }

   static {
      ClassLoader var0 = $Proxy51.class.getClassLoader();

      try {
         m0 = Class.forName("java.lang.Object", false, var0).getMethod("hashCode");
         m1 = Class.forName("java.lang.Object", false, var0).getMethod("equals", Class.forName("java.lang.Object", false, var0));
         m2 = Class.forName("java.lang.Object", false, var0).getMethod("toString");
         m3 = Class.forName("io.netty.channel.ChannelHandlerMask$Skip", false, var0).getMethod("annotationType");
      } catch (NoSuchMethodException var2) {
         throw new NoSuchMethodError(var2.getMessage());
      } catch (ClassNotFoundException var3) {
         throw new NoClassDefFoundError(var3.getMessage());
      }
   }

   private static Lookup proxyClassLookup(Lookup var0) throws IllegalAccessException {
      if (var0.lookupClass() == Proxy.class && var0.hasFullPrivilegeAccess()) {
         return MethodHandles.lookup();
      } else {
         throw new IllegalAccessException(var0.toString());
      }
   }
}
