// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

public interface IRenamer
{
    default String rename(final IMappingFile.IPackage value) {
        return value.getMapped();
    }
    
    default String rename(final IMappingFile.IClass value) {
        return value.getMapped();
    }
    
    default String rename(final IMappingFile.IField value) {
        return value.getMapped();
    }
    
    default String rename(final IMappingFile.IMethod value) {
        return value.getMapped();
    }
    
    default String rename(final IMappingFile.IParameter value) {
        return value.getMapped();
    }
}
