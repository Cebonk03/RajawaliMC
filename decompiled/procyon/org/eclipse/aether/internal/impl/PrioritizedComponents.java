// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.RepositorySystemSession;
import java.util.List;
import java.util.Map;

final class PrioritizedComponents<T>
{
    private static final String FACTORY_SUFFIX = "Factory";
    private final Map<?, ?> configProps;
    private final boolean useInsertionOrder;
    private final List<PrioritizedComponent<T>> components;
    private int firstDisabled;
    
    PrioritizedComponents(final RepositorySystemSession session) {
        this(session.getConfigProperties());
    }
    
    PrioritizedComponents(final Map<?, ?> configurationProperties) {
        this.configProps = configurationProperties;
        this.useInsertionOrder = ConfigUtils.getBoolean(this.configProps, false, "aether.priority.implicit");
        this.components = new ArrayList<PrioritizedComponent<T>>();
        this.firstDisabled = 0;
    }
    
    public void add(final T component, float priority) {
        final Class<?> type = getImplClass(component);
        int index = this.components.size();
        priority = (this.useInsertionOrder ? ((float)(-index)) : ConfigUtils.getFloat(this.configProps, priority, getConfigKeys(type)));
        final PrioritizedComponent<T> pc = new PrioritizedComponent<T>(component, type, priority, index);
        if (!this.useInsertionOrder) {
            index = Collections.binarySearch(this.components, pc);
            if (index < 0) {
                index = -index - 1;
            }
            else {
                ++index;
            }
        }
        this.components.add(index, pc);
        if (index <= this.firstDisabled && !pc.isDisabled()) {
            ++this.firstDisabled;
        }
    }
    
    private static Class<?> getImplClass(final Object component) {
        Class<?> type = component.getClass();
        final int idx = type.getName().indexOf("$$");
        if (idx >= 0) {
            final Class<?> base = type.getSuperclass();
            if (base != null && idx == base.getName().length() && type.getName().startsWith(base.getName())) {
                type = base;
            }
        }
        return type;
    }
    
    static String[] getConfigKeys(final Class<?> type) {
        final List<String> keys = new ArrayList<String>();
        keys.add("aether.priority." + type.getName());
        final String sn = type.getSimpleName();
        keys.add("aether.priority." + sn);
        if (sn.endsWith("Factory")) {
            keys.add("aether.priority." + sn.substring(0, sn.length() - "Factory".length()));
        }
        return keys.toArray(new String[0]);
    }
    
    public boolean isEmpty() {
        return this.components.isEmpty();
    }
    
    public List<PrioritizedComponent<T>> getAll() {
        return this.components;
    }
    
    public List<PrioritizedComponent<T>> getEnabled() {
        return this.components.subList(0, this.firstDisabled);
    }
    
    public void list(final StringBuilder buffer) {
        int i = 0;
        for (final PrioritizedComponent<?> component : this.components) {
            if (i++ > 0) {
                buffer.append(", ");
            }
            buffer.append(component.getType().getSimpleName());
            if (component.isDisabled()) {
                buffer.append(" (disabled)");
            }
        }
    }
    
    @Override
    public String toString() {
        return this.components.toString();
    }
}
