/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import io.papermc.paper.util.MappingEnvironment;
import io.papermc.paper.util.StringPool;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.neoforged.srgutils.IMappingFile;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public enum ObfHelper {
    INSTANCE;

    private final @Nullable Map<String, ClassMapping> mappingsByObfName;
    private final @Nullable Map<String, ClassMapping> mappingsByMojangName;

    private ObfHelper() {
        @Nullable Set<ClassMapping> maps = ObfHelper.loadMappingsIfPresent();
        if (maps != null) {
            this.mappingsByObfName = maps.stream().collect(Collectors.toUnmodifiableMap(ClassMapping::obfName, map -> map));
            this.mappingsByMojangName = maps.stream().collect(Collectors.toUnmodifiableMap(ClassMapping::mojangName, map -> map));
        } else {
            this.mappingsByObfName = null;
            this.mappingsByMojangName = null;
        }
    }

    public @Nullable Map<String, ClassMapping> mappingsByObfName() {
        return this.mappingsByObfName;
    }

    public @Nullable Map<String, ClassMapping> mappingsByMojangName() {
        return this.mappingsByMojangName;
    }

    public String reobfClassName(String fullyQualifiedMojangName) {
        if (this.mappingsByMojangName == null) {
            return fullyQualifiedMojangName;
        }
        ClassMapping map = this.mappingsByMojangName.get(fullyQualifiedMojangName);
        if (map == null) {
            return fullyQualifiedMojangName;
        }
        return map.obfName();
    }

    public String deobfClassName(String fullyQualifiedObfName) {
        if (this.mappingsByObfName == null) {
            return fullyQualifiedObfName;
        }
        ClassMapping map = this.mappingsByObfName.get(fullyQualifiedObfName);
        if (map == null) {
            return fullyQualifiedObfName;
        }
        return map.mojangName();
    }

    private static @Nullable Set<ClassMapping> loadMappingsIfPresent() {
        Set set;
        block12: {
            if (!MappingEnvironment.hasMappings()) {
                return null;
            }
            InputStream mappingsInputStream = MappingEnvironment.mappingsStream();
            try {
                IMappingFile mappings = IMappingFile.load(mappingsInputStream);
                HashSet<ClassMapping> classes = new HashSet<ClassMapping>();
                StringPool pool = new StringPool();
                for (IMappingFile.IClass iClass : mappings.getClasses()) {
                    HashMap<String, String> methods = new HashMap<String, String>();
                    HashMap<String, String> fields = new HashMap<String, String>();
                    HashMap<String, String> strippedMethods = new HashMap<String, String>();
                    for (IMappingFile.IMethod iMethod : iClass.getMethods()) {
                        methods.put(pool.string(ObfHelper.methodKey(Objects.requireNonNull(iMethod.getMapped()), Objects.requireNonNull(iMethod.getMappedDescriptor()))), pool.string(Objects.requireNonNull(iMethod.getOriginal())));
                        strippedMethods.put(pool.string(pool.string(ObfHelper.strippedMethodKey(iMethod.getMapped(), iMethod.getDescriptor()))), pool.string(iMethod.getOriginal()));
                    }
                    for (IMappingFile.IField iField : iClass.getFields()) {
                        fields.put(pool.string(iField.getMapped()), pool.string(iField.getOriginal()));
                    }
                    ClassMapping map = new ClassMapping(Objects.requireNonNull(iClass.getMapped()).replace('/', '.'), Objects.requireNonNull(iClass.getOriginal()).replace('/', '.'), Map.copyOf(methods), Map.copyOf(fields), Map.copyOf(strippedMethods));
                    classes.add(map);
                }
                set = Set.copyOf(classes);
                if (mappingsInputStream == null) break block12;
            }
            catch (Throwable throwable) {
                try {
                    if (mappingsInputStream != null) {
                        try {
                            mappingsInputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException ex) {
                    System.err.println("Failed to load mappings.");
                    ex.printStackTrace();
                    return null;
                }
            }
            mappingsInputStream.close();
        }
        return set;
    }

    public static String strippedMethodKey(String methodName, String methodDescriptor) {
        String methodKey = ObfHelper.methodKey(methodName, methodDescriptor);
        int returnDescriptorEnd = methodKey.indexOf(41);
        return methodKey.substring(0, returnDescriptorEnd + 1);
    }

    public static String methodKey(String methodName, String methodDescriptor) {
        return methodName + methodDescriptor;
    }

    public record ClassMapping(String obfName, String mojangName, Map<String, String> methodsByObf, Map<String, String> fieldsByObf, Map<String, String> strippedMethods) {
        private static transient /* synthetic */ String qTyiJUFeqK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

