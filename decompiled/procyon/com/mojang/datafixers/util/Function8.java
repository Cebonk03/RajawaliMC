// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface Function8<T1, T2, T3, T4, T5, T6, T7, T8, R>
{
    R apply(final T1 p0, final T2 p1, final T3 p2, final T4 p3, final T5 p4, final T6 p5, final T7 p6, final T8 p7);
    
    default Function<T1, Function7<T2, T3, T4, T5, T6, T7, T8, R>> curry() {
        return (Function<T1, Function7<T2, T3, T4, T5, T6, T7, T8, R>>)(t1 -> (t2, t3, t4, t5, t6, t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default BiFunction<T1, T2, Function6<T3, T4, T5, T6, T7, T8, R>> curry2() {
        return (BiFunction<T1, T2, Function6<T3, T4, T5, T6, T7, T8, R>>)((t1, t2) -> (t3, t4, t5, t6, t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default Function3<T1, T2, T3, Function5<T4, T5, T6, T7, T8, R>> curry3() {
        return (Function3<T1, T2, T3, Function5<T4, T5, T6, T7, T8, R>>)((t1, t2, t3) -> (t4, t5, t6, t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default Function4<T1, T2, T3, T4, Function4<T5, T6, T7, T8, R>> curry4() {
        return (Function4<T1, T2, T3, T4, Function4<T5, T6, T7, T8, R>>)((t1, t2, t3, t4) -> (t5, t6, t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default Function5<T1, T2, T3, T4, T5, Function3<T6, T7, T8, R>> curry5() {
        return (Function5<T1, T2, T3, T4, T5, Function3<T6, T7, T8, R>>)((t1, t2, t3, t4, t5) -> (t6, t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default Function6<T1, T2, T3, T4, T5, T6, BiFunction<T7, T8, R>> curry6() {
        return (Function6<T1, T2, T3, T4, T5, T6, BiFunction<T7, T8, R>>)((t1, t2, t3, t4, t5, t6) -> (t7, t8) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
    
    default Function7<T1, T2, T3, T4, T5, T6, T7, Function<T8, R>> curry7() {
        return (Function7<T1, T2, T3, T4, T5, T6, T7, Function<T8, R>>)((t1, t2, t3, t4, t5, t6, t7) -> t8 -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8));
    }
}
