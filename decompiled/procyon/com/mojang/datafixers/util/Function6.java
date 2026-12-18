// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface Function6<T1, T2, T3, T4, T5, T6, R>
{
    R apply(final T1 p0, final T2 p1, final T3 p2, final T4 p3, final T5 p4, final T6 p5);
    
    default Function<T1, Function5<T2, T3, T4, T5, T6, R>> curry() {
        return (Function<T1, Function5<T2, T3, T4, T5, T6, R>>)(t1 -> (t2, t3, t4, t5, t6) -> this.apply(t1, t2, t3, t4, t5, t6));
    }
    
    default BiFunction<T1, T2, Function4<T3, T4, T5, T6, R>> curry2() {
        return (BiFunction<T1, T2, Function4<T3, T4, T5, T6, R>>)((t1, t2) -> (t3, t4, t5, t6) -> this.apply(t1, t2, t3, t4, t5, t6));
    }
    
    default Function3<T1, T2, T3, Function3<T4, T5, T6, R>> curry3() {
        return (Function3<T1, T2, T3, Function3<T4, T5, T6, R>>)((t1, t2, t3) -> (t4, t5, t6) -> this.apply(t1, t2, t3, t4, t5, t6));
    }
    
    default Function4<T1, T2, T3, T4, BiFunction<T5, T6, R>> curry4() {
        return (Function4<T1, T2, T3, T4, BiFunction<T5, T6, R>>)((t1, t2, t3, t4) -> (t5, t6) -> this.apply(t1, t2, t3, t4, t5, t6));
    }
    
    default Function5<T1, T2, T3, T4, T5, Function<T6, R>> curry5() {
        return (Function5<T1, T2, T3, T4, T5, Function<T6, R>>)((t1, t2, t3, t4, t5) -> t6 -> this.apply(t1, t2, t3, t4, t5, t6));
    }
}
