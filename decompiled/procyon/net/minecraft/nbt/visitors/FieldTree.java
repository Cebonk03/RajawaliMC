// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import java.util.HashMap;
import net.minecraft.nbt.TagType;
import java.util.Map;

record FieldTree(int depth, Map<String, TagType<?>> selectedFields, Map<String, FieldTree> fieldsToRecurse) {
    private FieldTree(final int depth) {
        this(depth, new HashMap<String, TagType<?>>(), new HashMap<String, FieldTree>());
    }
    
    public static FieldTree createRoot() {
        return new FieldTree(1);
    }
    
    public void addEntry(final FieldSelector selector) {
        if (this.depth <= selector.path().size()) {
            this.fieldsToRecurse.computeIfAbsent(selector.path().get(this.depth - 1), fieldName -> new FieldTree(this.depth + 1)).addEntry(selector);
        }
        else {
            this.selectedFields.put(selector.name(), selector.type());
        }
    }
    
    public boolean isSelected(final TagType<?> type, final String name) {
        return type.equals(this.selectedFields().get(name));
    }
}
