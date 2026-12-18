// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import net.minecraft.nbt.TagType;
import java.util.List;

record FieldSelector(List<String> path, TagType<?> type, String name) {
    public FieldSelector(final TagType<?> type, final String name) {
        this(List.of(), type, name);
    }
    
    public FieldSelector(final String element, final TagType<?> type, final String name) {
        this(List.of(element), type, name);
    }
    
    public FieldSelector(final String firstElement, final String secondElement, final TagType<?> type, final String name) {
        this(List.of(firstElement, secondElement), type, name);
    }
}
