// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface Function7<T1, T2, T3, T4, T5, T6, T7, R>
{
    R apply(final T1 p0, final T2 p1, final T3 p2, final T4 p3, final T5 p4, final T6 p5, final T7 p6);
    
    default Function<T1, Function6<T2, T3, T4, T5, T6, T7, R>> curry() {
        return (Function<T1, Function6<T2, T3, T4, T5, T6, T7, R>>)(t1 -> (t2, t3, t4, t5, t6, t7) -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
    
    default BiFunction<T1, T2, Function5<T3, T4, T5, T6, T7, R>> curry2() {
        return (BiFunction<T1, T2, Function5<T3, T4, T5, T6, T7, R>>)((t1, t2) -> (t3, t4, t5, t6, t7) -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
    
    default Function3<T1, T2, T3, Function4<T4, T5, T6, T7, R>> curry3() {
        return (Function3<T1, T2, T3, Function4<T4, T5, T6, T7, R>>)((t1, t2, t3) -> (t4, t5, t6, t7) -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
    
    default Function4<T1, T2, T3, T4, Function3<T5, T6, T7, R>> curry4() {
        return (Function4<T1, T2, T3, T4, Function3<T5, T6, T7, R>>)((t1, t2, t3, t4) -> (t5, t6, t7) -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
    
    default Function5<T1, T2, T3, T4, T5, BiFunction<T6, T7, R>> curry5() {
        return (Function5<T1, T2, T3, T4, T5, BiFunction<T6, T7, R>>)((t1, t2, t3, t4, t5) -> (t6, t7) -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
    
    default Function6<T1, T2, T3, T4, T5, T6, Function<T7, R>> curry6() {
        return (Function6<T1, T2, T3, T4, T5, T6, Function<T7, R>>)((t1, t2, t3, t4, t5, t6) -> t7 -> this.apply(t1, t2, t3, t4, t5, t6, t7));
    }
}
