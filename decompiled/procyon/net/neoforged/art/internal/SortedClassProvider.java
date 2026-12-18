// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.io.IOException;
import java.util.Iterator;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import java.util.Map;
import java.util.function.Consumer;
import java.util.List;
import net.neoforged.art.api.ClassProvider;

class SortedClassProvider implements ClassProvider
{
    List<ClassProvider> classProviders;
    private final Consumer<String> log;
    private final Map<String, Optional<? extends IClassInfo>> classCache;
    
    SortedClassProvider(final List<ClassProvider> classProviders, final Consumer<String> log) {
        this.classCache = new ConcurrentHashMap<String, Optional<? extends IClassInfo>>();
        this.classProviders = classProviders;
        this.log = log;
    }
    
    @Override
    public Optional<? extends IClassInfo> getClass(final String cls) {
        return this.classCache.computeIfAbsent(cls, this::computeClassInfo);
    }
    
    private Optional<? extends IClassInfo> computeClassInfo(final String name) {
        for (final ClassProvider classProvider : this.classProviders) {
            final Optional<? extends IClassInfo> classInfo = classProvider.getClass(name);
            if (classInfo.isPresent()) {
                return classInfo;
            }
        }
        this.log.accept("Can't Find Class: " + name);
        return Optional.empty();
    }
    
    void clearCache() {
        this.classCache.clear();
    }
    
    @Override
    public void close() throws IOException {
        for (final ClassProvider classProvider : this.classProviders) {
            classProvider.close();
        }
    }
}
