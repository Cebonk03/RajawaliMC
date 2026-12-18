// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.functions;

import java.util.Objects;
import com.mojang.datafixers.kinds.App2;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.FunctionType;
import com.mojang.datafixers.kinds.K1;
import com.mojang.datafixers.optics.Optic;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypedOptic;
import java.util.function.Function;

final class ProfunctorTransformer<S, T, A, B> extends PointFree<Function<Function<A, B>, Function<S, T>>>
{
    protected final TypedOptic<S, T, A, B> optic;
    
    public ProfunctorTransformer(final TypedOptic<S, T, A, B> optic) {
        this.optic = optic;
    }
    
    public <S2, T2> ProfunctorTransformer<S2, T2, A, B> castOuterUnchecked(final Type<S2> sType, final Type<T2> tType) {
        return new ProfunctorTransformer<S2, T2, A, B>((com.mojang.datafixers.TypedOptic<S2, T2, A, B>)this.optic.castOuterUnchecked((Type)sType, (Type)tType));
    }
    
    @Override
    public Type<Function<Function<A, B>, Function<S, T>>> type() {
        return DSL.func(DSL.func((Type<A>)this.optic.aType(), (Type<B>)this.optic.bType()), DSL.func((Type<S>)this.optic.sType(), (Type<T>)this.optic.tType()));
    }
    
    @Override
    public String toString(final int level) {
        return "Optic[" + String.valueOf(this.optic);
    }
    
    @Override
    public Function<DynamicOps<?>, Function<Function<A, B>, Function<S, T>>> eval() {
        final Function<App2<FunctionType.Mu, A, B>, App2<FunctionType.Mu, S, T>> func = this.optic.upCast(FunctionType.Instance.Mu.TYPE_TOKEN).orElseThrow().eval((App<? extends K1, FunctionType.Mu>)FunctionType.Instance.INSTANCE);
        final Function<Function<A, B>, Function<S, T>> unwrappedFunction = (Function<Function<A, B>, Function<S, T>>)(input -> FunctionType.unbox((App2)func.apply(FunctionType.create(input))));
        return (Function<DynamicOps<?>, Function<Function<A, B>, Function<S, T>>>)(ops -> unwrappedFunction);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final ProfunctorTransformer<?, ?, ?, ?> that = (ProfunctorTransformer<?, ?, ?, ?>)o;
        return Objects.equals(this.optic, that.optic);
    }
    
    @Override
    public int hashCode() {
        return this.optic.hashCode();
    }
}
