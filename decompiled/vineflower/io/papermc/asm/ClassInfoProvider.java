package io.papermc.asm;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.Nullable;

@FunctionalInterface
public interface ClassInfoProvider {
   @Nullable ClassInfo info(String className);

   static ClassInfoProvider basic() {
      return className -> {
         try {
            Class<?> clazz = Class.forName(className.replace("/", "."));
            return ClassInfo.create(className, clazz.isEnum(), clazz.getSuperclass() == null ? null : clazz.getSuperclass().getName().replace(".", "/"));
         } catch (ClassNotFoundException ex) {
            return null;
         }
      };
   }

   static ClassInfoProvider caching(final ClassInfoProvider backing, final boolean cacheMisses, final int cacheSize) {
      return new ClassInfoProvider() {
         private static final ClassInfo NULL_INFO = ClassInfo.create("", false, null);
         private final Map<String, ClassInfo> classInfoCache = Collections.synchronizedMap(new LinkedHashMap<String, ClassInfo>(cacheSize, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(final Entry<String, ClassInfo> eldest) {
               return this.size() > cacheSize - 1;
            }
         });

         @Override
         public ClassInfo info(final String className) {
            ClassInfo info = this.classInfoCache.computeIfAbsent(className, cls -> {
               ClassInfo find = backing.info(cls);
               return find == null && cacheMisses ? NULL_INFO : find;
            });
            return info == NULL_INFO ? null : info;
         }
      };
   }
}
