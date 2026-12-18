/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.FeatureFlag;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
final class FeatureFlagImpl
extends Record
implements FeatureFlag {
    private final NamespacedKey key;
    static final Set<FeatureFlag> ALL_FLAGS = new HashSet<FeatureFlag>();
    private static transient /* synthetic */ String UjRgsPKNKJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    FeatureFlagImpl(NamespacedKey key) {
        this.key = key;
    }

    @Override
    public NamespacedKey getKey() {
        return this.key;
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{FeatureFlagImpl.class, "key", "key"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{FeatureFlagImpl.class, "key", "key"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{FeatureFlagImpl.class, "key", "key"}, this, o);
    }

    @Override
    public NamespacedKey key() {
        return this.key;
    }

    @ApiStatus.Internal
    static final class Deprecated
    extends Record
    implements FeatureFlag {
        private final NamespacedKey key;
        private static transient /* synthetic */ String MtYHNAtOaS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Deprecated(NamespacedKey key) {
            this.key = key;
        }

        @Override
        public NamespacedKey getKey() {
            return this.key;
        }

        @Override
        public final String toString() {
            return ObjectMethods.bootstrap("toString", new MethodHandle[]{Deprecated.class, "key", "key"}, this);
        }

        @Override
        public final int hashCode() {
            return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{Deprecated.class, "key", "key"}, this);
        }

        @Override
        public final boolean equals(Object o) {
            return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{Deprecated.class, "key", "key"}, this, o);
        }

        @Override
        public NamespacedKey key() {
            return this.key;
        }
    }
}

