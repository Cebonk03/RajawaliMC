// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap.reflect;

import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandles;
import java.security.CodeSource;
import java.nio.ByteBuffer;
import java.security.ProtectionDomain;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Objects;
import io.papermc.paper.util.MappingEnvironment;
import io.papermc.paper.util.ObfHelper;
import java.util.Map;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.reflectionrewriter.runtime.DefineClassReflectionProxy;
import io.papermc.reflectionrewriter.runtime.AbstractDefaultRulesReflectionProxy;

@DefaultQualifier(NonNull.class)
public final class PaperReflection extends AbstractDefaultRulesReflectionProxy implements DefineClassReflectionProxy
{
    private static final Logger LOGGER;
    private static final String CB_PACKAGE_PREFIX;
    private static final String LEGACY_CB_PACKAGE_PREFIX;
    private final DefineClassReflectionProxy defineClassProxy;
    private final Map<String, ObfHelper.ClassMapping> mappingsByMojangName;
    private final Map<String, ObfHelper.ClassMapping> mappingsByObfName;
    private final Map<String, Map<String, String>> strippedMethodMappings;
    
    PaperReflection() {
        this.defineClassProxy = DefineClassReflectionProxy.create(PaperReflection::processClass);
        if (!MappingEnvironment.hasMappings()) {
            this.mappingsByMojangName = Map.of();
            this.mappingsByObfName = Map.of();
            this.strippedMethodMappings = Map.of();
            return;
        }
        final ObfHelper obfHelper = ObfHelper.INSTANCE;
        this.mappingsByMojangName = Objects.requireNonNull(obfHelper.mappingsByMojangName(), "mappingsByMojangName");
        this.mappingsByObfName = Objects.requireNonNull(obfHelper.mappingsByObfName(), "mappingsByObfName");
        this.strippedMethodMappings = this.mappingsByMojangName.entrySet().stream().collect(Collectors.toUnmodifiableMap((Function<? super Object, ? extends String>)Map.Entry::getKey, entry -> entry.getValue().strippedMethods()));
    }
    
    @Override
    protected String mapClassName(final String name) {
        final ObfHelper.ClassMapping mapping = this.mappingsByObfName.get(name);
        return (mapping != null) ? mapping.mojangName() : removeCraftBukkitRelocation(name);
    }
    
    @Override
    protected String mapDeclaredMethodName(final Class<?> clazz, final String name, final Class<?>... parameterTypes) {
        final Map<String, String> mapping = this.strippedMethodMappings.get(clazz.getName());
        if (mapping == null) {
            return name;
        }
        return mapping.getOrDefault(strippedMethodKey(name, parameterTypes), name);
    }
    
    @Override
    protected String mapMethodName(final Class<?> clazz, final String name, final Class<?>... parameterTypes) {
        final String mapped = this.findMappedMethodName(clazz, name, parameterTypes);
        return (mapped != null) ? mapped : name;
    }
    
    @Override
    protected String mapDeclaredFieldName(final Class<?> clazz, final String name) {
        final ObfHelper.ClassMapping mapping = this.mappingsByMojangName.get(clazz.getName());
        if (mapping == null) {
            return name;
        }
        return mapping.fieldsByObf().getOrDefault(name, name);
    }
    
    @Override
    protected String mapFieldName(final Class<?> clazz, final String name) {
        final String mapped = this.findMappedFieldName(clazz, name);
        return (mapped != null) ? mapped : name;
    }
    
    private String findMappedMethodName(final Class<?> clazz, final String name, final Class<?>... parameterTypes) {
        final Map<String, String> map = this.strippedMethodMappings.get(clazz.getName());
        String mapped = null;
        if (map != null) {
            mapped = map.get(strippedMethodKey(name, parameterTypes));
            if (mapped != null) {
                return mapped;
            }
        }
        final Class<?> superClass = clazz.getSuperclass();
        if (superClass != null) {
            mapped = this.findMappedMethodName(superClass, name, parameterTypes);
        }
        if (mapped == null) {
            for (final Class<?> i : clazz.getInterfaces()) {
                mapped = this.findMappedMethodName(i, name, parameterTypes);
                if (mapped != null) {
                    break;
                }
            }
        }
        return mapped;
    }
    
    private String findMappedFieldName(final Class<?> clazz, final String name) {
        final ObfHelper.ClassMapping mapping = this.mappingsByMojangName.get(clazz.getName());
        String mapped = null;
        if (mapping != null) {
            mapped = mapping.fieldsByObf().get(name);
            if (mapped != null) {
                return mapped;
            }
        }
        final Class<?> superClass = clazz.getSuperclass();
        if (superClass != null) {
            mapped = this.findMappedFieldName(superClass, name);
        }
        if (mapped == null) {
            for (final Class<?> i : clazz.getInterfaces()) {
                mapped = this.findMappedFieldName(i, name);
                if (mapped != null) {
                    break;
                }
            }
        }
        return mapped;
    }
    
    private static String strippedMethodKey(final String methodName, final Class<?>... parameterTypes) {
        return methodName + parameterDescriptor(parameterTypes);
    }
    
    private static String parameterDescriptor(final Class<?>... parameterTypes) {
        if (parameterTypes == null) {
            return "()";
        }
        final StringBuilder builder = new StringBuilder();
        builder.append('(');
        for (final Class<?> parameterType : parameterTypes) {
            builder.append(parameterType.descriptorString());
        }
        builder.append(')');
        return builder.toString();
    }
    
    private static String removeCraftBukkitRelocation(final String name) {
        if (MappingEnvironment.hasMappings()) {
            return name;
        }
        if (name.startsWith(PaperReflection.LEGACY_CB_PACKAGE_PREFIX)) {
            return PaperReflection.CB_PACKAGE_PREFIX + name.substring(PaperReflection.LEGACY_CB_PACKAGE_PREFIX.length());
        }
        return name;
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final byte[] b, final int off, final int len) throws ClassFormatError {
        return this.defineClassProxy.defineClass(loader, b, off, len);
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len) throws ClassFormatError {
        return this.defineClassProxy.defineClass(loader, name, b, off, len);
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len, final ProtectionDomain protectionDomain) throws ClassFormatError {
        return this.defineClassProxy.defineClass(loader, name, b, off, len, protectionDomain);
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final ByteBuffer b, final ProtectionDomain protectionDomain) throws ClassFormatError {
        return this.defineClassProxy.defineClass(loader, name, b, protectionDomain);
    }
    
    @Override
    public Class<?> defineClass(final Object secureLoader, final String name, final byte[] b, final int off, final int len, final CodeSource cs) {
        return this.defineClassProxy.defineClass(secureLoader, name, b, off, len, cs);
    }
    
    @Override
    public Class<?> defineClass(final Object secureLoader, final String name, final ByteBuffer b, final CodeSource cs) {
        return this.defineClassProxy.defineClass(secureLoader, name, b, cs);
    }
    
    @Override
    public Class<?> defineClass(final MethodHandles.Lookup lookup, final byte[] bytes) throws IllegalAccessException {
        return this.defineClassProxy.defineClass(lookup, bytes);
    }
    
    private static byte[] processClass(final byte[] bytes) {
        try {
            return ReflectionRemapper.processClass(bytes);
        }
        catch (final Exception ex) {
            PaperReflection.LOGGER.warn("Failed to process class bytes", ex);
            return bytes;
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CB_PACKAGE_PREFIX = "org.bukkit.".concat("craftbukkit.");
        LEGACY_CB_PACKAGE_PREFIX = "org.bukkit.".concat("craftbukkit.") + "v1_21_R7.";
    }
}
