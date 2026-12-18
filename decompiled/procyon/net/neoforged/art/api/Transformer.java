// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.api;

import java.util.Objects;
import net.neoforged.art.internal.EntryImpl;
import net.neoforged.art.internal.SignatureStripperTransformer;
import net.neoforged.art.internal.SourceFixer;
import net.neoforged.art.internal.RecordFixer;
import java.util.function.Consumer;
import net.neoforged.art.internal.FFLineFixer;
import java.io.File;
import net.neoforged.art.internal.ParameterFinalFlagRemover;
import net.neoforged.art.internal.ParameterAnnotationFixer;
import net.neoforged.art.internal.IdentifierFixer;
import net.neoforged.art.internal.RenamingTransformer;
import net.neoforged.srgutils.IMappingFile;
import java.util.Collections;
import java.util.Collection;

public interface Transformer
{
    default ClassEntry process(final ClassEntry entry) {
        return entry;
    }
    
    default ManifestEntry process(final ManifestEntry entry) {
        return entry;
    }
    
    default ResourceEntry process(final ResourceEntry entry) {
        return entry;
    }
    
    default Transformer.JavadoctorEntry process(final Transformer.JavadoctorEntry entry) {
        return entry;
    }
    
    default Collection<? extends Entry> getExtras() {
        return (Collection<? extends Entry>)Collections.emptyList();
    }
    
    default Factory renamerFactory(final IMappingFile map, final boolean collectAbstractParams) {
        return ctx -> new RenamingTransformer(ctx.getClassProvider(), map, ctx.getLog(), collectAbstractParams);
    }
    
    default Factory identifierFixerFactory(final IdentifierFixerConfig config) {
        return ctx -> new IdentifierFixer(config);
    }
    
    default Factory parameterAnnotationFixerFactory() {
        return ctx -> ParameterAnnotationFixer.INSTANCE;
    }
    
    default Factory parameterFinalFlagRemoverFactory() {
        return ctx -> ParameterFinalFlagRemover.INSTANCE;
    }
    
    default Factory fernFlowerLineFixerFactory(final File sourceJar) {
        return ctx -> new FFLineFixer((Consumer)ctx.getDebug(), sourceJar);
    }
    
    default Factory recordFixerFactory() {
        return ctx -> RecordFixer.INSTANCE;
    }
    
    default Factory sourceFixerFactory(final SourceFixerConfig config) {
        return ctx -> new SourceFixer(config);
    }
    
    default Factory signatureStripperFactory(final SignatureStripperConfig config) {
        return ctx -> new SignatureStripperTransformer(ctx.getLog(), config);
    }
    
    public interface ClassEntry extends Entry
    {
        default ClassEntry create(final String name, final long time, final byte[] data) {
            return new EntryImpl.ClassEntry(name, time, data);
        }
        
        default ClassEntry create(final String cls, final long time, final byte[] data, final int version) {
            return create("META-INF/versions/" + version + '/' + cls + ".class", time, data);
        }
        
        String getClassName();
        
        boolean isMultiRelease();
        
        int getVersion();
    }
    
    public interface ResourceEntry extends Entry
    {
        default ResourceEntry create(final String name, final long time, final byte[] data) {
            return new EntryImpl.ResourceEntry(name, time, data);
        }
    }
    
    public interface ManifestEntry extends Entry
    {
        default ManifestEntry create(final long time, final byte[] data) {
            return new EntryImpl.ManifestEntry(time, data);
        }
    }
    
    public interface Factory
    {
        default Factory always(final Transformer transformer) {
            Objects.requireNonNull(transformer, "transformer");
            return ctx -> transformer;
        }
        
        Transformer create(final Context p0);
    }
    
    public interface Context
    {
        Consumer<String> getLog();
        
        Consumer<String> getDebug();
        
        ClassProvider getClassProvider();
    }
    
    public interface Entry
    {
        public static final long STABLE_TIMESTAMP = 946684800L;
        
        long getTime();
        
        String getName();
        
        byte[] getData();
        
        Entry process(final Transformer p0);
    }
}
