// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import java.util.StringJoiner;
import java.util.Objects;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Mob;

@NullMarked
public final class GoalKey<T extends Mob>
{
    private final Class<T> type;
    private final NamespacedKey key;
    
    private GoalKey(final Class<T> type, final NamespacedKey key) {
        this.type = type;
        this.key = key;
    }
    
    public Class<T> getEntityClass() {
        return this.type;
    }
    
    public NamespacedKey getNamespacedKey() {
        return this.key;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final GoalKey<?> goalKey = (GoalKey<?>)o;
        return Objects.equals(this.type, goalKey.type) && Objects.equals(this.key, goalKey.key);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.type, this.key);
    }
    
    @Override
    public String toString() {
        return new StringJoiner((CharSequence)", ", GoalKey.class.getSimpleName(), (CharSequence)"]").add("type=" + String.valueOf(this.type)).add("key=" + String.valueOf(this.key)).toString();
    }
    
    public static <A extends Mob> GoalKey<A> of(final Class<A> type, final NamespacedKey key) {
        return new GoalKey<A>(type, key);
    }
}
