// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.optics;

import java.util.Optional;
import com.google.common.reflect.TypeToken;
import java.util.Set;
import com.mojang.datafixers.kinds.App2;
import java.util.function.Function;
import com.mojang.datafixers.kinds.K2;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.K1;

public interface Optic<Proof extends K1, S, T, A, B>
{
     <P extends K2> Function<App2<P, A, B>, App2<P, S, T>> eval(final App<? extends Proof, P> p0);
    
    default <Proof2 extends K1> Optional<Optic<? super Proof2, S, T, A, B>> upCast(final Set<TypeToken<? extends K1>> proofBounds, final TypeToken<Proof2> proof) {
        if (proofBounds.stream().allMatch(bound -> bound.isSupertypeOf(proof))) {
            return Optional.of(this);
        }
        return Optional.empty();
    }
}
