// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import java.util.ArrayDeque;
import java.util.Deque;

public class SkipFields extends CollectToTag
{
    private final Deque<FieldTree> stack;
    
    public SkipFields(final FieldSelector... selectors) {
        this.stack = new ArrayDeque<FieldTree>();
        final FieldTree fieldTree = FieldTree.createRoot();
        for (final FieldSelector fieldSelector : selectors) {
            fieldTree.addEntry(fieldSelector);
        }
        this.stack.push(fieldTree);
    }
    
    @Override
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type, final String id) {
        final FieldTree fieldTree = this.stack.element();
        if (fieldTree.isSelected(type, id)) {
            return StreamTagVisitor.EntryResult.SKIP;
        }
        if (type == CompoundTag.TYPE) {
            final FieldTree fieldTree2 = fieldTree.fieldsToRecurse().get(id);
            if (fieldTree2 != null) {
                this.stack.push(fieldTree2);
            }
        }
        return super.visitEntry(type, id);
    }
    
    @Override
    public StreamTagVisitor.ValueResult visitContainerEnd() {
        if (this.depth() == this.stack.element().depth()) {
            this.stack.pop();
        }
        return super.visitContainerEnd();
    }
}
