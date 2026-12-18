// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm;

@FunctionalInterface
public interface ClassInfoProvider
{
    ClassInfo info(final String className);
    
    default ClassInfoProvider basic() {
        return className -> {
            try {
                final Class<?> clazz = Class.forName(className.replace("/", "."));
                return ClassInfo.create(className, clazz.isEnum(), (clazz.getSuperclass() == null) ? null : clazz.getSuperclass().getName().replace(".", "/"));
            }
            catch (final ClassNotFoundException ex) {
                return null;
            }
        };
    }
    
    default ClassInfoProvider caching(final ClassInfoProvider backing, final boolean cacheMisses, final int cacheSize) {
        return (ClassInfoProvider)new ClassInfoProvider.ClassInfoProvider$1(cacheSize, backing, cacheMisses);
    }
}
