// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm;

public interface ClassInfo
{
    String name();
    
    boolean isEnum();
    
    String superClassName();
    
    default ClassInfo create(final String name, final boolean isEnum, final String superClassName) {
        return (ClassInfo)new ClassInfoImpl(name, isEnum, superClassName);
    }
}
