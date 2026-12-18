// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.Iterator;
import java.io.InputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.Objects;
import java.util.HashMap;
import java.util.HashSet;
import net.neoforged.srgutils.IMappingFile;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public enum ObfHelper
{
    INSTANCE;
    
    private final Map<String, ClassMapping> mappingsByObfName;
    private final Map<String, ClassMapping> mappingsByMojangName;
    
    private ObfHelper() {
        final Set<ClassMapping> maps = loadMappingsIfPresent();
        if (maps != null) {
            this.mappingsByObfName = maps.stream().collect(Collectors.toUnmodifiableMap((Function<? super Object, ? extends String>)ClassMapping::obfName, map -> map));
            this.mappingsByMojangName = maps.stream().collect(Collectors.toUnmodifiableMap((Function<? super Object, ? extends String>)ClassMapping::mojangName, map -> map));
        }
        else {
            this.mappingsByObfName = null;
            this.mappingsByMojangName = null;
        }
    }
    
    public Map<String, ClassMapping> mappingsByObfName() {
        return this.mappingsByObfName;
    }
    
    public Map<String, ClassMapping> mappingsByMojangName() {
        return this.mappingsByMojangName;
    }
    
    public String reobfClassName(final String fullyQualifiedMojangName) {
        if (this.mappingsByMojangName == null) {
            return fullyQualifiedMojangName;
        }
        final ClassMapping map = this.mappingsByMojangName.get(fullyQualifiedMojangName);
        if (map == null) {
            return fullyQualifiedMojangName;
        }
        return map.obfName();
    }
    
    public String deobfClassName(final String fullyQualifiedObfName) {
        if (this.mappingsByObfName == null) {
            return fullyQualifiedObfName;
        }
        final ClassMapping map = this.mappingsByObfName.get(fullyQualifiedObfName);
        if (map == null) {
            return fullyQualifiedObfName;
        }
        return map.mojangName();
    }
    
    private static Set<ClassMapping> loadMappingsIfPresent() {
        if (!MappingEnvironment.hasMappings()) {
            return null;
        }
        try (final InputStream mappingsInputStream = MappingEnvironment.mappingsStream()) {
            final IMappingFile mappings = IMappingFile.load(mappingsInputStream);
            final Set<ClassMapping> classes = new HashSet<ClassMapping>();
            final StringPool pool = new StringPool();
            for (final IMappingFile.IClass cls : mappings.getClasses()) {
                final Map<String, String> methods = new HashMap<String, String>();
                final Map<String, String> fields = new HashMap<String, String>();
                final Map<String, String> strippedMethods = new HashMap<String, String>();
                for (final IMappingFile.IMethod methodMapping : cls.getMethods()) {
                    methods.put(pool.string(methodKey(Objects.requireNonNull(methodMapping.getMapped()), Objects.requireNonNull(methodMapping.getMappedDescriptor()))), pool.string(Objects.requireNonNull(methodMapping.getOriginal())));
                    strippedMethods.put(pool.string(pool.string(strippedMethodKey(methodMapping.getMapped(), methodMapping.getDescriptor()))), pool.string(methodMapping.getOriginal()));
                }
                for (final IMappingFile.IField field : cls.getFields()) {
                    fields.put(pool.string(field.getMapped()), pool.string(field.getOriginal()));
                }
                final ClassMapping map = new ClassMapping(Objects.requireNonNull(cls.getMapped()).replace('/', '.'), Objects.requireNonNull(cls.getOriginal()).replace('/', '.'), Map.copyOf((Map<? extends String, ? extends String>)methods), Map.copyOf((Map<? extends String, ? extends String>)fields), Map.copyOf((Map<? extends String, ? extends String>)strippedMethods));
                classes.add(map);
            }
            final Set<Object> copy = Set.copyOf((Collection<?>)classes);
            return (Set<ClassMapping>)copy;
        }
        catch (final IOException ex) {
            System.err.println("Failed to load mappings.");
            ex.printStackTrace();
            return null;
        }
    }
    
    public static String strippedMethodKey(final String methodName, final String methodDescriptor) {
        final String methodKey = methodKey(methodName, methodDescriptor);
        final int returnDescriptorEnd = methodKey.indexOf(41);
        return methodKey.substring(0, returnDescriptorEnd + 1);
    }
    
    public static String methodKey(final String methodName, final String methodDescriptor) {
        return methodName + methodDescriptor;
    }
    
    record ClassMapping(String obfName, String mojangName, Map<String, String> methodsByObf, Map<String, String> fieldsByObf, Map<String, String> strippedMethods) {}
}
