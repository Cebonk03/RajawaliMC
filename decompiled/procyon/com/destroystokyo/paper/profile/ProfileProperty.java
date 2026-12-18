// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import java.util.Objects;
import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ProfileProperty
{
    private final String name;
    private final String value;
    private final String signature;
    
    public ProfileProperty(final String name, final String value) {
        this(name, value, null);
    }
    
    public ProfileProperty(final String name, final String value, final String signature) {
        this.name = Preconditions.checkNotNull(name, (Object)"ProfileProperty name can not be null");
        this.value = Preconditions.checkNotNull(value, (Object)"ProfileProperty value can not be null");
        this.signature = signature;
        Preconditions.checkArgument(name.length() <= 64, (Object)"ProfileProperty name can not be longer than 64 characters");
        Preconditions.checkArgument(value.length() <= 32767, (Object)"ProfileProperty value can not be longer than 32767 characters");
        Preconditions.checkArgument(signature == null || signature.length() <= 1024, (Object)"ProfileProperty signature can not be longer than 1024 characters");
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getValue() {
        return this.value;
    }
    
    public String getSignature() {
        return this.signature;
    }
    
    public boolean isSigned() {
        return this.signature != null;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final ProfileProperty that = (ProfileProperty)o;
        return Objects.equals(this.name, that.name) && Objects.equals(this.value, that.value) && Objects.equals(this.signature, that.signature);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.name);
    }
}
