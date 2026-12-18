// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.CompoundTag;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.nbt.TagType;
import java.util.Set;

public class CollectFields extends CollectToTag
{
    private int fieldsToGetCount;
    private final Set<TagType<?>> wantedTypes;
    private final Deque<FieldTree> stack;
    
    public CollectFields(final FieldSelector... selectors) {
        this.stack = new ArrayDeque<FieldTree>();
        this.fieldsToGetCount = selectors.length;
        final ImmutableSet.Builder<TagType<?>> builder = ImmutableSet.builder();
        final FieldTree fieldTree = FieldTree.createRoot();
        for (final FieldSelector fieldSelector : selectors) {
            fieldTree.addEntry(fieldSelector);
            builder.add(fieldSelector.type());
        }
        this.stack.push(fieldTree);
        builder.add(CompoundTag.TYPE);
        this.wantedTypes = builder.build();
    }
    
    @Override
    public StreamTagVisitor.ValueResult visitRootEntry(final TagType<?> type) {
        return (type != CompoundTag.TYPE) ? StreamTagVisitor.ValueResult.HALT : super.visitRootEntry(type);
    }
    
    @Override
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type) {
        final FieldTree fieldTree = this.stack.element();
        if (this.depth() > fieldTree.depth()) {
            return super.visitEntry(type);
        }
        if (this.fieldsToGetCount <= 0) {
            return StreamTagVisitor.EntryResult.BREAK;
        }
        return this.wantedTypes.contains(type) ? super.visitEntry(type) : StreamTagVisitor.EntryResult.SKIP;
    }
    
    @Override
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type, final String id) {
        final FieldTree fieldTree = this.stack.element();
        if (this.depth() > fieldTree.depth()) {
            return super.visitEntry(type, id);
        }
        if (fieldTree.selectedFields().remove(id, type)) {
            --this.fieldsToGetCount;
            return super.visitEntry(type, id);
        }
        if (type == CompoundTag.TYPE) {
            final FieldTree fieldTree2 = fieldTree.fieldsToRecurse().get(id);
            if (fieldTree2 != null) {
                this.stack.push(fieldTree2);
                return super.visitEntry(type, id);
            }
        }
        return StreamTagVisitor.EntryResult.SKIP;
    }
    
    @Override
    public StreamTagVisitor.ValueResult visitContainerEnd() {
        if (this.depth() == this.stack.element().depth()) {
            this.stack.pop();
        }
        return super.visitContainerEnd();
    }
    
    public int getMissingFieldCount() {
        return this.fieldsToGetCount;
    }
}
