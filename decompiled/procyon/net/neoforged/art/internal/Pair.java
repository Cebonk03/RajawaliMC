// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

class Pair<L, R>
{
    private final L left;
    private final R right;
    
    Pair(final L left, final R right) {
        this.left = left;
        this.right = right;
    }
    
    public L getLeft() {
        return this.left;
    }
    
    public R getRight() {
        return this.right;
    }
}
