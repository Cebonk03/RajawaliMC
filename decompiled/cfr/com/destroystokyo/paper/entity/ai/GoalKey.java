/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.entity.ai;

import java.util.Objects;
import java.util.StringJoiner;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class GoalKey<T extends Mob> {
    private final Class<T> type;
    private final NamespacedKey key;
    private static transient /* synthetic */ String VcebYCyCnK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GoalKey(Class<T> type, NamespacedKey key) {
        this.type = type;
        this.key = key;
    }

    public Class<T> getEntityClass() {
        return this.type;
    }

    public NamespacedKey getNamespacedKey() {
        return this.key;
    }

    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        GoalKey goalKey = (GoalKey)o;
        return Objects.equals(this.type, goalKey.type) && Objects.equals(this.key, goalKey.key);
    }

    public int hashCode() {
        return Objects.hash(this.type, this.key);
    }

    public String toString() {
        return new StringJoiner(", ", GoalKey.class.getSimpleName() + "[", "]").add("type=" + String.valueOf(this.type)).add("key=" + String.valueOf(this.key)).toString();
    }

    public static <A extends Mob> GoalKey<A> of(Class<A> type, NamespacedKey key) {
        return new GoalKey<A>(type, key);
    }
}

