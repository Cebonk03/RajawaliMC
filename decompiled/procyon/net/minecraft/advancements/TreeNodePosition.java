// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import java.util.Iterator;
import com.google.common.collect.Lists;
import java.util.List;

public class TreeNodePosition
{
    private final AdvancementNode node;
    private final TreeNodePosition parent;
    private final TreeNodePosition previousSibling;
    private final int childIndex;
    private final List<TreeNodePosition> children;
    private TreeNodePosition ancestor;
    private TreeNodePosition thread;
    private int x;
    private float y;
    private float mod;
    private float change;
    private float shift;
    
    public TreeNodePosition(final AdvancementNode node, final TreeNodePosition parent, final TreeNodePosition previousSibling, final int childIndex, final int x) {
        this.children = (List<TreeNodePosition>)Lists.newArrayList();
        if (node.advancement().display().isEmpty()) {
            throw new IllegalArgumentException("Can't position an invisible advancement!");
        }
        this.node = node;
        this.parent = parent;
        this.previousSibling = previousSibling;
        this.childIndex = childIndex;
        this.ancestor = this;
        this.x = x;
        this.y = -1.0f;
        TreeNodePosition treeNodePosition = null;
        for (final AdvancementNode advancementNode : node.children()) {
            treeNodePosition = this.addChild(advancementNode, treeNodePosition);
        }
    }
    
    private TreeNodePosition addChild(final AdvancementNode child, TreeNodePosition previousSibling) {
        if (child.advancement().display().isPresent()) {
            previousSibling = new TreeNodePosition(child, this, previousSibling, this.children.size() + 1, this.x + 1);
            this.children.add(previousSibling);
        }
        else {
            for (final AdvancementNode advancementNode : child.children()) {
                previousSibling = this.addChild(advancementNode, previousSibling);
            }
        }
        return previousSibling;
    }
    
    private void firstWalk() {
        if (this.children.isEmpty()) {
            if (this.previousSibling != null) {
                this.y = this.previousSibling.y + 1.0f;
            }
            else {
                this.y = 0.0f;
            }
        }
        else {
            TreeNodePosition treeNodePosition = null;
            for (final TreeNodePosition treeNodePosition2 : this.children) {
                treeNodePosition2.firstWalk();
                treeNodePosition = treeNodePosition2.apportion((treeNodePosition == null) ? treeNodePosition2 : treeNodePosition);
            }
            this.executeShifts();
            final float f = (this.children.get(0).y + this.children.get(this.children.size() - 1).y) / 2.0f;
            if (this.previousSibling != null) {
                this.y = this.previousSibling.y + 1.0f;
                this.mod = this.y - f;
            }
            else {
                this.y = f;
            }
        }
    }
    
    private float secondWalk(final float offsetY, final int columnX, float subtreeTopY) {
        this.y += offsetY;
        this.x = columnX;
        if (this.y < subtreeTopY) {
            subtreeTopY = this.y;
        }
        for (final TreeNodePosition treeNodePosition : this.children) {
            subtreeTopY = treeNodePosition.secondWalk(offsetY + this.mod, columnX + 1, subtreeTopY);
        }
        return subtreeTopY;
    }
    
    private void thirdWalk(final float y) {
        this.y += y;
        for (final TreeNodePosition treeNodePosition : this.children) {
            treeNodePosition.thirdWalk(y);
        }
    }
    
    private void executeShifts() {
        float f = 0.0f;
        float f2 = 0.0f;
        for (int i = this.children.size() - 1; i >= 0; --i) {
            final TreeNodePosition treeNodePosition2;
            final TreeNodePosition treeNodePosition = treeNodePosition2 = this.children.get(i);
            treeNodePosition2.y += f;
            final TreeNodePosition treeNodePosition3 = treeNodePosition;
            treeNodePosition3.mod += f;
            f2 += treeNodePosition.change;
            f += treeNodePosition.shift + f2;
        }
    }
    
    private TreeNodePosition previousOrThread() {
        if (this.thread != null) {
            return this.thread;
        }
        return this.children.isEmpty() ? null : this.children.get(0);
    }
    
    private TreeNodePosition nextOrThread() {
        if (this.thread != null) {
            return this.thread;
        }
        return this.children.isEmpty() ? null : this.children.get(this.children.size() - 1);
    }
    
    private TreeNodePosition apportion(TreeNodePosition node) {
        if (this.previousSibling == null) {
            return node;
        }
        TreeNodePosition treeNodePosition = this;
        TreeNodePosition treeNodePosition2 = this;
        TreeNodePosition treeNodePosition3 = this.previousSibling;
        TreeNodePosition treeNodePosition4 = this.parent.children.get(0);
        float f = this.mod;
        float f2 = this.mod;
        float f3 = treeNodePosition3.mod;
        float f4 = treeNodePosition4.mod;
        while (treeNodePosition3.nextOrThread() != null && treeNodePosition.previousOrThread() != null) {
            treeNodePosition3 = treeNodePosition3.nextOrThread();
            treeNodePosition = treeNodePosition.previousOrThread();
            treeNodePosition4 = treeNodePosition4.previousOrThread();
            treeNodePosition2 = treeNodePosition2.nextOrThread();
            treeNodePosition2.ancestor = this;
            final float f5 = treeNodePosition3.y + f3 - (treeNodePosition.y + f) + 1.0f;
            if (f5 > 0.0f) {
                treeNodePosition3.getAncestor(this, node).moveSubtree(this, f5);
                f += f5;
                f2 += f5;
            }
            f3 += treeNodePosition3.mod;
            f += treeNodePosition.mod;
            f4 += treeNodePosition4.mod;
            f2 += treeNodePosition2.mod;
        }
        if (treeNodePosition3.nextOrThread() != null && treeNodePosition2.nextOrThread() == null) {
            treeNodePosition2.thread = treeNodePosition3.nextOrThread();
            final TreeNodePosition treeNodePosition5 = treeNodePosition2;
            treeNodePosition5.mod += f3 - f2;
        }
        else {
            if (treeNodePosition.previousOrThread() != null && treeNodePosition4.previousOrThread() == null) {
                treeNodePosition4.thread = treeNodePosition.previousOrThread();
                final TreeNodePosition treeNodePosition6 = treeNodePosition4;
                treeNodePosition6.mod += f - f4;
            }
            node = this;
        }
        return node;
    }
    
    private void moveSubtree(final TreeNodePosition node, final float shift) {
        final float f = (float)(node.childIndex - this.childIndex);
        if (f != 0.0f) {
            node.change -= shift / f;
            this.change += shift / f;
        }
        node.shift += shift;
        node.y += shift;
        node.mod += shift;
    }
    
    private TreeNodePosition getAncestor(final TreeNodePosition self, final TreeNodePosition other) {
        return (this.ancestor != null && self.parent.children.contains(this.ancestor)) ? this.ancestor : other;
    }
    
    private void finalizePosition() {
        this.node.advancement().display().ifPresent(displayInfo -> displayInfo.setLocation((float)this.x, this.y));
        if (!this.children.isEmpty()) {
            for (final TreeNodePosition treeNodePosition : this.children) {
                treeNodePosition.finalizePosition();
            }
        }
    }
    
    public static void run(final AdvancementNode rootNode) {
        if (rootNode.advancement().display().isEmpty()) {
            throw new IllegalArgumentException("Can't position children of an invisible root!");
        }
        final TreeNodePosition treeNodePosition = new TreeNodePosition(rootNode, null, null, 1, 0);
        treeNodePosition.firstWalk();
        final float f = treeNodePosition.secondWalk(0.0f, 0, treeNodePosition.y);
        if (f < 0.0f) {
            treeNodePosition.thirdWalk(-f);
        }
        treeNodePosition.finalizePosition();
    }
}
