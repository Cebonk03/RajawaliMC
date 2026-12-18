/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt.visitors;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.visitors.FieldSelector;

public record FieldTree(int depth, Map<String, TagType<?>> selectedFields, Map<String, FieldTree> fieldsToRecurse) {
    private static transient /* synthetic */ String IQFAYPBCJQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FieldTree(int depth) {
        this(depth, new HashMap(), new HashMap<String, FieldTree>());
    }

    public static FieldTree createRoot() {
        return new FieldTree(1);
    }

    public void addEntry(FieldSelector selector) {
        if (this.depth <= selector.path().size()) {
            this.fieldsToRecurse.computeIfAbsent(selector.path().get(this.depth - 1), fieldName -> new FieldTree(this.depth + 1)).addEntry(selector);
        } else {
            this.selectedFields.put(selector.name(), selector.type());
        }
    }

    public boolean isSelected(TagType<?> type, String name) {
        return type.equals(this.selectedFields().get(name));
    }
}

