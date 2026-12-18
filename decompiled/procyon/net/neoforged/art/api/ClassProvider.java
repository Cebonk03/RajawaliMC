// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.api;

import java.util.Collection;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;
import net.neoforged.art.internal.ClassLoaderClassProvider;
import java.nio.file.Path;
import net.neoforged.art.internal.ClassProviderBuilderImpl;
import java.io.Closeable;

public interface ClassProvider extends Closeable
{
    default Builder builder() {
        return new ClassProviderBuilderImpl();
    }
    
    default ClassProvider fromPaths(final Path... paths) {
        final Builder builder = builder().shouldCacheAll(true);
        for (final Path path : paths) {
            builder.addLibrary(path);
        }
        return builder.build();
    }
    
    default ClassProvider fromJvmClasspath() {
        return (ClassProvider)new ClassLoaderClassProvider((ClassLoader)null);
    }
    
    default ClassProvider fromClassLoader(@Nullable final ClassLoader classLoader) {
        return (ClassProvider)new ClassLoaderClassProvider(classLoader);
    }
    
    Optional<? extends IClassInfo> getClass(final String p0);
    
    public interface IMethodInfo
    {
        int getAccess();
        
        String getName();
        
        String getDescriptor();
    }
    
    public interface IFieldInfo
    {
        int getAccess();
        
        String getName();
        
        String getDescriptor();
    }
    
    public interface IClassInfo
    {
        int getAccess();
        
        String getName();
        
        @Nullable
        String getSuper();
        
        Collection<String> getInterfaces();
        
        Collection<? extends IFieldInfo> getFields();
        
        Optional<? extends IFieldInfo> getField(final String p0);
        
        Collection<? extends IMethodInfo> getMethods();
        
        Optional<? extends IMethodInfo> getMethod(final String p0, final String p1);
    }
    
    public interface Builder
    {
        Builder addLibrary(final Path p0);
        
        Builder addClass(final String p0, final byte[] p1);
        
        Builder shouldCacheAll(final boolean p0);
        
        ClassProvider build();
    }
}
