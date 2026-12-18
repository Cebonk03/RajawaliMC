// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.Collection;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;

public class ClassTraverser implements Iterator<Class<?>>
{
    private final Set<Class<?>> visit;
    private final Set<Class<?>> toVisit;
    private Class<?> next;
    
    public ClassTraverser(final Class<?> next) {
        this.visit = new HashSet<Class<?>>();
        this.toVisit = new HashSet<Class<?>>();
        this.next = next;
    }
    
    @Override
    public boolean hasNext() {
        return this.next != null;
    }
    
    @Override
    public Class<?> next() {
        final Class<?> clazz = this.next;
        this.visit.add(this.next);
        final Set<Class<?>> classes = Sets.newHashSet(clazz.getInterfaces());
        classes.add(clazz.getSuperclass());
        classes.remove(null);
        classes.removeAll(this.visit);
        this.toVisit.addAll(classes);
        if (this.toVisit.isEmpty()) {
            this.next = null;
            return clazz;
        }
        this.next = this.toVisit.iterator().next();
        this.toVisit.remove(this.next);
        return clazz;
    }
}
