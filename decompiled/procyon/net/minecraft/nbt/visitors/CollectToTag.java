// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.Tag;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.nbt.StreamTagVisitor;

public class CollectToTag implements StreamTagVisitor
{
    private final Deque<ContainerBuilder> containerStack;
    
    public CollectToTag() {
        (this.containerStack = new ArrayDeque<ContainerBuilder>()).addLast(new RootBuilder());
    }
    
    public Tag getResult() {
        return this.containerStack.getFirst().build();
    }
    
    protected int depth() {
        return this.containerStack.size() - 1;
    }
    
    private void appendEntry(final Tag tag) {
        this.containerStack.getLast().acceptValue(tag);
    }
    
    @Override
    public ValueResult visitEnd() {
        this.appendEntry(EndTag.INSTANCE);
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final String entry) {
        this.appendEntry(StringTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final byte entry) {
        this.appendEntry(ByteTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final short entry) {
        this.appendEntry(ShortTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final int entry) {
        this.appendEntry(IntTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final long entry) {
        this.appendEntry(LongTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final float entry) {
        this.appendEntry(FloatTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final double entry) {
        this.appendEntry(DoubleTag.valueOf(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final byte[] entry) {
        this.appendEntry(new ByteArrayTag(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final int[] entry) {
        this.appendEntry(new IntArrayTag(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visit(final long[] entry) {
        this.appendEntry(new LongArrayTag(entry));
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visitList(final TagType<?> type, final int size) {
        return ValueResult.CONTINUE;
    }
    
    @Override
    public EntryResult visitElement(final TagType<?> type, final int size) {
        this.enterContainerIfNeeded(type);
        return EntryResult.ENTER;
    }
    
    @Override
    public EntryResult visitEntry(final TagType<?> type) {
        return EntryResult.ENTER;
    }
    
    @Override
    public EntryResult visitEntry(final TagType<?> type, final String id) {
        this.containerStack.getLast().acceptKey(id);
        this.enterContainerIfNeeded(type);
        return EntryResult.ENTER;
    }
    
    private void enterContainerIfNeeded(final TagType<?> type) {
        if (type == ListTag.TYPE) {
            this.containerStack.addLast(new ListBuilder());
        }
        else if (type == CompoundTag.TYPE) {
            this.containerStack.addLast(new CompoundBuilder());
        }
    }
    
    @Override
    public ValueResult visitContainerEnd() {
        final ContainerBuilder containerBuilder = this.containerStack.removeLast();
        final Tag tag = containerBuilder.build();
        if (tag != null) {
            this.containerStack.getLast().acceptValue(tag);
        }
        return ValueResult.CONTINUE;
    }
    
    @Override
    public ValueResult visitRootEntry(final TagType<?> type) {
        this.enterContainerIfNeeded(type);
        return ValueResult.CONTINUE;
    }
    
    static class CompoundBuilder implements ContainerBuilder
    {
        private final CompoundTag compound;
        private String lastId;
        
        CompoundBuilder() {
            this.compound = new CompoundTag();
            this.lastId = "";
        }
        
        @Override
        public void acceptKey(final String lastId) {
            this.lastId = lastId;
        }
        
        @Override
        public void acceptValue(final Tag tag) {
            this.compound.put(this.lastId, tag);
        }
        
        @Override
        public Tag build() {
            return this.compound;
        }
    }
    
    interface ContainerBuilder
    {
        default void acceptKey(final String lastId) {
        }
        
        void acceptValue(final Tag p0);
        
        Tag build();
    }
    
    static class ListBuilder implements ContainerBuilder
    {
        private final ListTag list;
        
        ListBuilder() {
            this.list = new ListTag();
        }
        
        @Override
        public void acceptValue(final Tag tag) {
            this.list.addAndUnwrap(tag);
        }
        
        @Override
        public Tag build() {
            return this.list;
        }
    }
    
    static class RootBuilder implements ContainerBuilder
    {
        private Tag result;
        
        @Override
        public void acceptValue(final Tag tag) {
            this.result = tag;
        }
        
        @Override
        public Tag build() {
            return this.result;
        }
    }
}
