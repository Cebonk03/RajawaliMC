/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.identity;

import java.util.UUID;
import net.kyori.adventure.identity.Identity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class NilIdentity
implements Identity {
    static final UUID NIL_UUID = new UUID(0L, 0L);
    static final Identity INSTANCE = new NilIdentity();
    private static transient /* synthetic */ String rDhGRhxVfO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    NilIdentity() {
    }

    @Override
    @NotNull
    public UUID uuid() {
        return NIL_UUID;
    }

    public String toString() {
        return "Identity.nil()";
    }

    public boolean equals(@Nullable Object that) {
        return this == that;
    }

    public int hashCode() {
        return 0;
    }
}

