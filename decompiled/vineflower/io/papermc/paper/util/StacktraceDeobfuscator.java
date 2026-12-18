package io.papermc.paper.util;

import io.papermc.paper.configuration.GlobalConfiguration;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

@DefaultQualifier(NonNull.class)
public enum StacktraceDeobfuscator {
   INSTANCE;

   private final Map<Class<?>, Int2ObjectMap<String>> lineMapCache = Collections.synchronizedMap(
      new LinkedHashMap<Class<?>, Int2ObjectMap<String>>(128, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<Class<?>, Int2ObjectMap<String>> eldest) {
            return this.size() > 127;
         }
      }
   );

   public void deobfuscateThrowable(Throwable throwable) {
      if (MappingEnvironment.reobf()) {
         if (GlobalConfiguration.get() == null || GlobalConfiguration.get().logging.deobfuscateStacktraces) {
            throwable.setStackTrace(this.deobfuscateStacktrace(throwable.getStackTrace()));
            Throwable cause = throwable.getCause();
            if (cause != null) {
               this.deobfuscateThrowable(cause);
            }

            for (Throwable suppressed : throwable.getSuppressed()) {
               this.deobfuscateThrowable(suppressed);
            }
         }
      }
   }

   public StackTraceElement[] deobfuscateStacktrace(StackTraceElement[] traceElements) {
      if (!MappingEnvironment.reobf()) {
         return traceElements;
      }

      if (GlobalConfiguration.get() != null && !GlobalConfiguration.get().logging.deobfuscateStacktraces) {
         return traceElements;
      }

      Map<String, ObfHelper.ClassMapping> mappings = ObfHelper.INSTANCE.mappingsByObfName();
      if (mappings != null && traceElements.length != 0) {
         StackTraceElement[] result = new StackTraceElement[traceElements.length];

         for (int i = 0; i < traceElements.length; i++) {
            StackTraceElement element = traceElements[i];
            String className = element.getClassName();
            String methodName = element.getMethodName();
            ObfHelper.ClassMapping classMapping = mappings.get(className);
            if (classMapping == null) {
               result[i] = element;
            } else {
               Class<?> clazz;
               try {
                  clazz = Class.forName(className);
               } catch (ClassNotFoundException ex) {
                  throw new RuntimeException(ex);
               }

               String methodKey = this.determineMethodForLine(clazz, element.getLineNumber());
               String mappedMethodName = methodKey == null ? null : classMapping.methodsByObf().get(methodKey);
               result[i] = new StackTraceElement(
                  element.getClassLoaderName(),
                  element.getModuleName(),
                  element.getModuleVersion(),
                  classMapping.mojangName(),
                  mappedMethodName != null ? mappedMethodName : methodName,
                  sourceFileName(classMapping.mojangName()),
                  element.getLineNumber()
               );
            }
         }

         return result;
      } else {
         return traceElements;
      }
   }

   private @Nullable String determineMethodForLine(Class<?> clazz, int lineNumber) {
      return this.lineMapCache.computeIfAbsent(clazz, StacktraceDeobfuscator::buildLineMap).get(lineNumber);
   }

   private static String sourceFileName(String fullClassName) {
      int dot = fullClassName.lastIndexOf(46);
      String className = dot == -1 ? fullClassName : fullClassName.substring(dot + 1);
      String rootClassName = className.split("\\$")[0];
      return rootClassName + ".java";
   }

   private static Int2ObjectMap<String> buildLineMap(Class<?> key) {
      final StringPool pool = new StringPool();
      final Int2ObjectMap<String> lineMap = new Int2ObjectOpenHashMap<>();
      ClassVisitor classVisitor = new ClassVisitor(589824) {
         @Override
         public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            return new LineCollectingMethodVisitor(name, descriptor, lineMap, pool);
         }
      };

      final class LineCollectingMethodVisitor extends MethodVisitor {
         private final String name;
         private final String descriptor;

         LineCollectingMethodVisitor(String name, String descriptor, Int2ObjectMap var3, StringPool var4) {
            super(589824);
            this.val$lineMap = var3;
            this.val$pool = var4;
            this.name = name;
            this.descriptor = descriptor;
         }

         @Override
         public void visitLineNumber(int line, Label start) {
            this.val$lineMap.put(line, this.val$pool.string(ObfHelper.methodKey(this.name, this.descriptor)));
         }
      }

      try {
         InputStream inputStream = StacktraceDeobfuscator.class.getClassLoader().getResourceAsStream(key.getName().replace('.', '/') + ".class");
         if (inputStream == null) {
            throw new IllegalStateException("Could not find class file: " + key.getName());
         }

         byte[] classData;
         try (inputStream) {
            classData = inputStream.readAllBytes();
         }

         ClassReader reader = new ClassReader(classData);
         reader.accept(classVisitor, 0);
         return lineMap;
      } catch (IOException ex) {
         throw new RuntimeException(ex);
      }
   }
}
