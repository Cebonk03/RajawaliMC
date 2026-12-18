// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.kinds;

import java.util.function.Function;

public interface Functor<F extends K1, Mu extends Mu> extends Kind1<F, Mu>
{
    default <F extends K1, Mu extends Functor.Mu> Functor<F, Mu> unbox(final App<Mu, F> proofBox) {
        return (Functor)proofBox;
    }
    
     <T, R> App<F, R> map(final Function<? super T, ? extends R> p0, final App<F, T> p1);
    
    public interface Mu extends Kind1.Mu
    {
    }
}
