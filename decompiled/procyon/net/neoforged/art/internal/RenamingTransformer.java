// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Collection;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonElement;
import net.neoforged.javadoctor.spec.JavadoctorInformation;
import java.util.Map;
import net.neoforged.javadoctor.spec.DocReferences;
import net.neoforged.javadoctor.spec.ClassJavadoc;
import java.util.HashMap;
import com.google.gson.JsonObject;
import net.neoforged.javadoctor.io.gson.GsonJDocIO;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ClassReader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.neoforged.srgutils.IMappingFile;
import net.neoforged.art.api.ClassProvider;
import java.util.Set;
import net.neoforged.art.api.Transformer;

public class RenamingTransformer implements Transformer
{
    private static final String ABSTRACT_FILE = "fernflower_abstract_parameter_names.txt";
    private final EnhancedRemapper remapper;
    private final Set<String> abstractParams;
    private final boolean collectAbstractParams;
    
    public RenamingTransformer(final ClassProvider classProvider, final IMappingFile map, final Consumer<String> log) {
        this(classProvider, map, log, true);
    }
    
    public RenamingTransformer(final ClassProvider classProvider, final IMappingFile map, final Consumer<String> log, final boolean collectAbstractParams) {
        this.abstractParams = (Set<String>)ConcurrentHashMap.newKeySet();
        this.collectAbstractParams = collectAbstractParams;
        this.remapper = new EnhancedRemapper(classProvider, map, log);
    }
    
    @Override
    public ClassEntry process(final ClassEntry entry) {
        final ClassReader reader = new ClassReader(entry.getData());
        final ClassWriter writer = new ClassWriter(0);
        final ClassRemapper remapper = new EnhancedClassRemapper(writer, this.remapper, this);
        reader.accept(remapper, 0);
        final byte[] data = writer.toByteArray();
        final String newName = this.remapper.map(entry.getClassName());
        if (entry.isMultiRelease()) {
            return ClassEntry.create(newName, entry.getTime(), data, entry.getVersion());
        }
        return ClassEntry.create(newName + ".class", entry.getTime(), data);
    }
    
    @Override
    public Transformer.JavadoctorEntry process(final Transformer.JavadoctorEntry entry) {
        final JavadoctorInformation docs = GsonJDocIO.read(GsonJDocIO.GSON, (JsonObject)GsonJDocIO.GSON.fromJson(new String(entry.getData()), JsonObject.class));
        final JavadoctorRemapper remapper = new JavadoctorRemapper(this.remapper, docs.getReferences());
        final Map<String, ClassJavadoc> newEntries = new HashMap<String, ClassJavadoc>();
        docs.getClassDocs().forEach((clazz, jdoc) -> {
            final ClassJavadoc classJavadoc = newEntries.put(this.remapper.map(clazz.replace('.', '/')).replace('/', '.'), remapper.remap(clazz, clazz.replace('.', '/'), jdoc));
            return;
        });
        final Map<String, String> referencedClasses = new HashMap<String, String>(docs.getReferences().getClasses().size(), 1.0f);
        docs.getReferences().getClasses().forEach((key, internal) -> {
            final String mapped = this.remapper.map(internal);
            referencedClasses.put(mapped.replace('/', '.').replace('$', '.'), mapped);
            return;
        });
        return Transformer.JavadoctorEntry.create(entry.getTime(), GsonJDocIO.GSON.toJson(GsonJDocIO.write(GsonJDocIO.GSON, new JavadoctorInformation(new DocReferences((Map)referencedClasses), (Map)newEntries))).getBytes(StandardCharsets.UTF_8));
    }
    
    @Override
    public ResourceEntry process(final ResourceEntry entry) {
        if ("fernflower_abstract_parameter_names.txt".equals(entry.getName())) {
            return null;
        }
        return entry;
    }
    
    @Override
    public Collection<? extends Entry> getExtras() {
        if (this.abstractParams.isEmpty() || !this.collectAbstractParams) {
            return (Collection<? extends Entry>)Collections.emptyList();
        }
        final byte[] data = this.abstractParams.stream().sorted().collect((Collector<? super Object, ?, String>)Collectors.joining("\n")).getBytes(StandardCharsets.UTF_8);
        return Collections.singletonList(ResourceEntry.create("fernflower_abstract_parameter_names.txt", 946684800L, data));
    }
    
    void storeNames(final String className, final String methodName, final String methodDescriptor, final Collection<String> paramNames) {
        this.abstractParams.add(className + ' ' + methodName + ' ' + methodDescriptor + ' ' + paramNames.stream().collect(Collectors.joining(" ")));
    }
}
