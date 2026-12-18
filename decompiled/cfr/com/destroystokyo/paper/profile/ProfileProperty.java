/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.profile;

import com.google.common.base.Preconditions;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class ProfileProperty {
    private final String name;
    private final String value;
    private final @Nullable String signature;
    private static transient /* synthetic */ String ILDIrGhePX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ProfileProperty(String name, String value) {
        this(name, value, null);
    }

    public ProfileProperty(String name, String value, @Nullable String signature) {
        this.name = Preconditions.checkNotNull(name, "ProfileProperty name can not be null");
        this.value = Preconditions.checkNotNull(value, "ProfileProperty value can not be null");
        this.signature = signature;
        Preconditions.checkArgument(name.length() <= 64, "ProfileProperty name can not be longer than 64 characters");
        Preconditions.checkArgument(value.length() <= Short.MAX_VALUE, "ProfileProperty value can not be longer than 32767 characters");
        Preconditions.checkArgument(signature == null || signature.length() <= 1024, "ProfileProperty signature can not be longer than 1024 characters");
    }

    public String getName() {
        return this.name;
    }

    public String getValue() {
        return this.value;
    }

    public @Nullable String getSignature() {
        return this.signature;
    }

    public boolean isSigned() {
        return this.signature != null;
    }

    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        ProfileProperty that = (ProfileProperty)o;
        return Objects.equals(this.name, that.name) && Objects.equals(this.value, that.value) && Objects.equals(this.signature, that.signature);
    }

    public int hashCode() {
        return Objects.hash(this.name);
    }
}

