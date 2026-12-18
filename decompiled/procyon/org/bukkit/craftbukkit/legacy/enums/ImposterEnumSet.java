// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.enums;

import org.jetbrains.annotations.NotNull;
import org.bukkit.util.OldEnum;
import java.util.Collections;
import java.util.Collection;
import java.util.Iterator;
import org.bukkit.Registry;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.EnumSet;
import java.util.Set;
import java.util.AbstractSet;

public class ImposterEnumSet extends AbstractSet<Object>
{
    private final Class<?> objectClass;
    private final Set set;
    
    private static Set createSet(final Class<?> clazz) {
        if (clazz.isEnum()) {
            return EnumSet.noneOf(clazz);
        }
        return new TreeSet();
    }
    
    public static ImposterEnumSet noneOf(final Class<?> clazz) {
        final Set set = createSet(clazz);
        return new ImposterEnumSet(set, clazz);
    }
    
    public static ImposterEnumSet allOf(final Class<?> clazz) {
        Set set;
        if (clazz.isEnum()) {
            set = EnumSet.allOf(clazz);
        }
        else {
            set = new HashSet();
            final Registry registry = EnumEvil.getRegistry(clazz);
            if (registry == null) {
                throw new IllegalArgumentException("Class " + String.valueOf(clazz) + " is not an Enum nor an OldEnum");
            }
            for (final Object object : registry) {
                set.add(object);
            }
        }
        return new ImposterEnumSet(set, clazz);
    }
    
    public static ImposterEnumSet copyOf(Set set) {
        Class<?> clazz;
        if (set instanceof final ImposterEnumSet imposter) {
            set = imposter.set;
            clazz = imposter.objectClass;
        }
        else if (!set.isEmpty()) {
            clazz = (Class)set.stream().filter(val -> val != null).map(val -> val.getClass()).findAny().orElse(Object.class);
        }
        else {
            clazz = Object.class;
        }
        final Set newSet = createSet(clazz);
        newSet.addAll(set);
        return new ImposterEnumSet(newSet, clazz);
    }
    
    public static ImposterEnumSet copyOf(Collection collection) {
        Class<?> clazz;
        if (collection instanceof final ImposterEnumSet imposter) {
            collection = imposter.set;
            clazz = imposter.objectClass;
        }
        else if (!collection.isEmpty()) {
            clazz = collection.stream().filter(val -> val != null).map(val -> val.getClass()).findAny().orElse(Object.class);
        }
        else {
            clazz = Object.class;
        }
        final Set newSet = createSet(clazz);
        newSet.addAll(collection);
        return new ImposterEnumSet(newSet, clazz);
    }
    
    public static ImposterEnumSet complementOf(Set set) {
        Class<?> clazz = null;
        if (set instanceof final ImposterEnumSet imposter) {
            set = imposter.set;
            clazz = imposter.objectClass;
        }
        if (set instanceof EnumSet) {
            EnumSet<?> enumSet = (EnumSet<?>)set;
            enumSet = EnumSet.complementOf(enumSet);
            if (clazz != null) {
                return new ImposterEnumSet(enumSet, clazz);
            }
            if (!set.isEmpty()) {
                clazz = (Class)set.stream().filter(val -> val != null).map(val -> val.getClass()).findAny().orElse(Object.class);
            }
            else {
                clazz = enumSet.stream().filter(val -> val != null).map(val -> val.getClass()).map(val -> val).findAny().orElse(Object.class);
            }
            return new ImposterEnumSet(enumSet, clazz);
        }
        else {
            if (set.isEmpty() && clazz == null) {
                throw new IllegalStateException("Class is null and set is empty, cannot get class!");
            }
            if (clazz == null) {
                clazz = (Class)set.stream().filter(val -> val != null).map(val -> val.getClass()).findAny().orElse(Object.class);
            }
            final Registry registry = EnumEvil.getRegistry(clazz);
            final Set newSet = new HashSet();
            for (final Object value : registry) {
                if (set.contains(value)) {
                    continue;
                }
                newSet.add(value);
            }
            return new ImposterEnumSet(newSet, clazz);
        }
    }
    
    public static ImposterEnumSet of(final Object e) {
        final Set set = createSet(e.getClass());
        set.add(e);
        return new ImposterEnumSet(set, e.getClass());
    }
    
    public static ImposterEnumSet of(final Object e1, final Object e2) {
        final Set set = createSet(e1.getClass());
        set.add(e1);
        set.add(e2);
        return new ImposterEnumSet(set, e1.getClass());
    }
    
    public static ImposterEnumSet of(final Object e1, final Object e2, final Object e3) {
        final Set set = createSet(e1.getClass());
        set.add(e1);
        set.add(e2);
        set.add(e3);
        return new ImposterEnumSet(set, e1.getClass());
    }
    
    public static ImposterEnumSet of(final Object e1, final Object e2, final Object e3, final Object e4) {
        final Set set = createSet(e1.getClass());
        set.add(e1);
        set.add(e2);
        set.add(e3);
        set.add(e4);
        return new ImposterEnumSet(set, e1.getClass());
    }
    
    public static ImposterEnumSet of(final Object e1, final Object e2, final Object e3, final Object e4, final Object e5) {
        final Set set = createSet(e1.getClass());
        set.add(e1);
        set.add(e2);
        set.add(e3);
        set.add(e4);
        set.add(e5);
        return new ImposterEnumSet(set, e1.getClass());
    }
    
    public static ImposterEnumSet of(final Object e, final Object... rest) {
        final Set set = createSet(e.getClass());
        set.add(e);
        Collections.addAll(set, rest);
        return new ImposterEnumSet(set, e.getClass());
    }
    
    public static ImposterEnumSet range(final Object from, final Object to) {
        Set set;
        if (from.getClass().isEnum()) {
            set = EnumSet.range(from, to);
        }
        else {
            set = new HashSet();
            final Registry registry = EnumEvil.getRegistry(from.getClass());
            for (final Object o : registry) {
                if (((OldEnum)o).ordinal() < ((OldEnum)from).ordinal()) {
                    continue;
                }
                if (((OldEnum)o).ordinal() > ((OldEnum)to).ordinal()) {
                    continue;
                }
                set.add(o);
            }
        }
        return new ImposterEnumSet(set, from.getClass());
    }
    
    private ImposterEnumSet(final Set set, final Class<?> objectClass) {
        this.set = set;
        this.objectClass = objectClass;
    }
    
    @Override
    public Iterator<Object> iterator() {
        return this.set.iterator();
    }
    
    @Override
    public int size() {
        return this.set.size();
    }
    
    @Override
    public boolean equals(final Object o) {
        return this.set.equals(o);
    }
    
    @Override
    public int hashCode() {
        return this.set.hashCode();
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        return this.set.removeAll(c);
    }
    
    @Override
    public boolean isEmpty() {
        return this.set.isEmpty();
    }
    
    @Override
    public boolean contains(final Object o) {
        return this.set.contains(o);
    }
    
    @NotNull
    @Override
    public Object[] toArray() {
        return this.set.toArray();
    }
    
    @NotNull
    @Override
    public <T> T[] toArray(@NotNull final T[] a) {
        return this.set.toArray(a);
    }
    
    @Override
    public boolean add(final Object o) {
        this.typeCheck(o);
        return this.set.add(o);
    }
    
    @Override
    public boolean remove(final Object o) {
        return this.set.remove(o);
    }
    
    @Override
    public boolean containsAll(@NotNull final Collection<?> c) {
        return this.set.containsAll(c);
    }
    
    @Override
    public boolean addAll(@NotNull final Collection<?> c) {
        if (this.set instanceof EnumSet) {
            this.set.addAll(c);
        }
        return super.addAll(c);
    }
    
    @Override
    public boolean retainAll(@NotNull final Collection<?> c) {
        return this.set.retainAll(c);
    }
    
    @Override
    public void clear() {
        this.set.clear();
    }
    
    @Override
    public String toString() {
        return this.set.toString();
    }
    
    public ImposterEnumSet clone() {
        final Set set = this.set;
        Set newSet;
        if (set instanceof EnumSet) {
            final EnumSet<?> enumSet = (EnumSet<?>)set;
            newSet = enumSet.clone();
        }
        else {
            newSet = new HashSet();
            newSet.addAll(this.set);
        }
        return new ImposterEnumSet(newSet, this.objectClass);
    }
    
    private void typeCheck(final Object object) {
        if (this.objectClass != DummyEnum.class && !this.objectClass.isAssignableFrom(object.getClass())) {
            throw new ClassCastException(String.valueOf(object.getClass()) + " != " + String.valueOf(this.objectClass));
        }
    }
}
