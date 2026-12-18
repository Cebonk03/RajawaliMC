package net.neoforged.art.api;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.function.Consumer;
import net.neoforged.art.internal.EntryImpl;
import net.neoforged.art.internal.FFLineFixer;
import net.neoforged.art.internal.IdentifierFixer;
import net.neoforged.art.internal.ParameterAnnotationFixer;
import net.neoforged.art.internal.ParameterFinalFlagRemover;
import net.neoforged.art.internal.RecordFixer;
import net.neoforged.art.internal.RenamingTransformer;
import net.neoforged.art.internal.SignatureStripperTransformer;
import net.neoforged.art.internal.SourceFixer;
import net.neoforged.srgutils.IMappingFile;

public interface Transformer {
   default Transformer.ClassEntry process(Transformer.ClassEntry entry) {
      return entry;
   }

   default Transformer.ManifestEntry process(Transformer.ManifestEntry entry) {
      return entry;
   }

   default Transformer.ResourceEntry process(Transformer.ResourceEntry entry) {
      return entry;
   }

   default Transformer.JavadoctorEntry process(Transformer.JavadoctorEntry entry) {
      return entry;
   }

   default Collection<? extends Transformer.Entry> getExtras() {
      return Collections.emptyList();
   }

   static Transformer.Factory renamerFactory(IMappingFile map, boolean collectAbstractParams) {
      return ctx -> new RenamingTransformer(ctx.getClassProvider(), map, ctx.getLog(), collectAbstractParams);
   }

   static Transformer.Factory identifierFixerFactory(IdentifierFixerConfig config) {
      return ctx -> new IdentifierFixer(config);
   }

   static Transformer.Factory parameterAnnotationFixerFactory() {
      return ctx -> ParameterAnnotationFixer.INSTANCE;
   }

   static Transformer.Factory parameterFinalFlagRemoverFactory() {
      return ctx -> ParameterFinalFlagRemover.INSTANCE;
   }

   static Transformer.Factory fernFlowerLineFixerFactory(File sourceJar) {
      return ctx -> new FFLineFixer(ctx.getDebug(), sourceJar);
   }

   static Transformer.Factory recordFixerFactory() {
      return ctx -> RecordFixer.INSTANCE;
   }

   static Transformer.Factory sourceFixerFactory(SourceFixerConfig config) {
      return ctx -> new SourceFixer(config);
   }

   static Transformer.Factory signatureStripperFactory(SignatureStripperConfig config) {
      return ctx -> new SignatureStripperTransformer(ctx.getLog(), config);
   }

   interface ClassEntry extends Transformer.Entry {
      static Transformer.ClassEntry create(String name, long time, byte[] data) {
         return new EntryImpl.ClassEntry(name, time, data);
      }

      static Transformer.ClassEntry create(String cls, long time, byte[] data, int version) {
         return create("META-INF/versions/" + version + '/' + cls + ".class", time, data);
      }

      String getClassName();

      boolean isMultiRelease();

      int getVersion();
   }

   interface Context {
      Consumer<String> getLog();

      Consumer<String> getDebug();

      ClassProvider getClassProvider();
   }

   interface Entry {
      long STABLE_TIMESTAMP = 946684800L;

      long getTime();

      String getName();

      byte[] getData();

      Transformer.Entry process(Transformer var1);
   }

   interface Factory {
      static Transformer.Factory always(Transformer transformer) {
         Objects.requireNonNull(transformer, "transformer");
         return ctx -> transformer;
      }

      Transformer create(Transformer.Context var1);
   }

   interface JavadoctorEntry extends Transformer.Entry {
      static Transformer.JavadoctorEntry create(long time, byte[] data) {
         return new EntryImpl.JavadoctorEntry(time, data);
      }
   }

   interface ManifestEntry extends Transformer.Entry {
      static Transformer.ManifestEntry create(long time, byte[] data) {
         return new EntryImpl.ManifestEntry(time, data);
      }
   }

   interface ResourceEntry extends Transformer.Entry {
      static Transformer.ResourceEntry create(String name, long time, byte[] data) {
         return new EntryImpl.ResourceEntry(name, time, data);
      }
   }
}
