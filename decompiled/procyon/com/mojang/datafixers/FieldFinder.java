// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers;

import java.util.Objects;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.types.Type;
import javax.annotation.Nullable;

public final class FieldFinder<FT> implements OpticFinder<FT>
{
    @Nullable
    private final String name;
    private final Type<FT> type;
    
    public FieldFinder(@Nullable final String name, final Type<FT> type) {
        this.name = name;
        this.type = type;
    }
    
    @Override
    public Type<FT> type() {
        return this.type;
    }
    
    @Override
    public <A, FR> Either<TypedOptic<A, ?, FT, FR>, Type.FieldNotFoundException> findType(final Type<A> containerType, final Type<FR> resultType, final boolean recurse) {
        return containerType.findTypeCached(this.type, resultType, (Type.TypeMatcher<FT, FR>)new FieldFinder.Matcher(this.name, (Type)this.type, (Type)resultType), recurse);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FieldFinder)) {
            return false;
        }
        final FieldFinder<?> that = (FieldFinder<?>)o;
        return Objects.equals(this.name, that.name) && Objects.equals(this.type, that.type);
    }
    
    @Override
    public int hashCode() {
        int result = (this.name != null) ? this.name.hashCode() : 0;
        result = 31 * result + this.type.hashCode();
        return result;
    }
}
