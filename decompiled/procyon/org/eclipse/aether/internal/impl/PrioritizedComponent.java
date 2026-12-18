// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

final class PrioritizedComponent<T> implements Comparable<PrioritizedComponent<?>>
{
    private final T component;
    private final Class<?> type;
    private final float priority;
    private final int index;
    
    PrioritizedComponent(final T component, final Class<?> type, final float priority, final int index) {
        this.component = component;
        this.type = type;
        this.priority = priority;
        this.index = index;
    }
    
    public T getComponent() {
        return this.component;
    }
    
    public Class<?> getType() {
        return this.type;
    }
    
    public float getPriority() {
        return this.priority;
    }
    
    public boolean isDisabled() {
        return Float.isNaN(this.priority);
    }
    
    @Override
    public int compareTo(final PrioritizedComponent<?> o) {
        int rel = (this.isDisabled() - o.isDisabled()) ? 1 : 0;
        if (rel == 0) {
            rel = Float.compare(o.priority, this.priority);
            if (rel == 0) {
                rel = this.index - o.index;
            }
        }
        return rel;
    }
    
    @Override
    public String toString() {
        return this.priority + " (#" + this.index + "): " + this.component;
    }
}
