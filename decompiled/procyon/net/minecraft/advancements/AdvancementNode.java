// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;

public class AdvancementNode
{
    private final AdvancementHolder holder;
    private final AdvancementNode parent;
    private final Set<AdvancementNode> children;
    
    @VisibleForTesting
    public AdvancementNode(final AdvancementHolder holder, final AdvancementNode parent) {
        this.children = new ReferenceOpenHashSet<AdvancementNode>();
        this.holder = holder;
        this.parent = parent;
    }
    
    public Advancement advancement() {
        return this.holder.value();
    }
    
    public AdvancementHolder holder() {
        return this.holder;
    }
    
    public AdvancementNode parent() {
        return this.parent;
    }
    
    public AdvancementNode root() {
        return getRoot(this);
    }
    
    public static AdvancementNode getRoot(final AdvancementNode node) {
        AdvancementNode advancementNode = node;
        while (true) {
            final AdvancementNode advancementNode2 = advancementNode.parent();
            if (advancementNode2 == null) {
                break;
            }
            advancementNode = advancementNode2;
        }
        return advancementNode;
    }
    
    public Iterable<AdvancementNode> children() {
        return this.children;
    }
    
    @VisibleForTesting
    public void addChild(final AdvancementNode child) {
        this.children.add(child);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final AdvancementNode advancementNode) {
                if (this.holder.equals(advancementNode.holder)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.holder.hashCode();
    }
    
    @Override
    public String toString() {
        return this.holder.id().toString();
    }
}
