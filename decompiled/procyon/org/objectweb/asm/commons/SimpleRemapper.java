// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm.commons;

import java.util.Collections;
import java.util.Map;

public class SimpleRemapper extends Remapper
{
    private final Map<String, String> mapping;
    
    public SimpleRemapper(final Map<String, String> mapping) {
        this.mapping = mapping;
    }
    
    public SimpleRemapper(final String oldName, final String newName) {
        this.mapping = Collections.singletonMap(oldName, newName);
    }
    
    @Override
    public String mapMethodName(final String owner, final String name, final String descriptor) {
        final String remappedName = this.map(stringConcat$0(owner, name, descriptor));
        return (remappedName == null) ? name : remappedName;
    }
    
    private static /* synthetic */ String stringConcat$0(final String str, final String str2, final String str3) {
        return str + "." + str2 + str3;
    }
    
    @Override
    public String mapInvokeDynamicMethodName(final String name, final String descriptor) {
        final String remappedName = this.map(stringConcat$1(name, descriptor));
        return (remappedName == null) ? name : remappedName;
    }
    
    private static /* synthetic */ String stringConcat$1(final String str, final String str2) {
        return "." + str + str2;
    }
    
    @Override
    public String mapAnnotationAttributeName(final String descriptor, final String name) {
        final String remappedName = this.map(stringConcat$2(descriptor, name));
        return (remappedName == null) ? name : remappedName;
    }
    
    private static /* synthetic */ String stringConcat$2(final String str, final String str2) {
        return str + "." + str2;
    }
    
    @Override
    public String mapFieldName(final String owner, final String name, final String descriptor) {
        final String remappedName = this.map(stringConcat$3(owner, name));
        return (remappedName == null) ? name : remappedName;
    }
    
    private static /* synthetic */ String stringConcat$3(final String str, final String str2) {
        return str + "." + str2;
    }
    
    @Override
    public String map(final String key) {
        return this.mapping.get(key);
    }
}
