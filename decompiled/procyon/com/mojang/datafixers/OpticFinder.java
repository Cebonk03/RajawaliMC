// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers;

import javax.annotation.Nullable;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.types.Type;

public interface OpticFinder<FT>
{
    Type<FT> type();
    
     <A, FR> Either<TypedOptic<A, ?, FT, FR>, Type.FieldNotFoundException> findType(final Type<A> p0, final Type<FR> p1, final boolean p2);
    
    default <A> Either<TypedOptic<A, ?, FT, FT>, Type.FieldNotFoundException> findType(final Type<A> containerType, final boolean recurse) {
        return this.findType(containerType, this.type(), recurse);
    }
    
    default <GT> OpticFinder<FT> inField(@Nullable final String name, final Type<GT> type) {
        final OpticFinder<FT> outer = this;
        return (OpticFinder<FT>)new OpticFinder.OpticFinder$1(this, (OpticFinder)outer, (Type)type, name);
    }
}
