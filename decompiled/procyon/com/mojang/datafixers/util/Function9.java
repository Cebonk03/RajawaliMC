// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, R>
{
    R apply(final T1 p0, final T2 p1, final T3 p2, final T4 p3, final T5 p4, final T6 p5, final T7 p6, final T8 p7, final T9 p8);
    
    default Function<T1, Function8<T2, T3, T4, T5, T6, T7, T8, T9, R>> curry() {
        return (Function<T1, Function8<T2, T3, T4, T5, T6, T7, T8, T9, R>>)(t1 -> (t2, t3, t4, t5, t6, t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default BiFunction<T1, T2, Function7<T3, T4, T5, T6, T7, T8, T9, R>> curry2() {
        return (BiFunction<T1, T2, Function7<T3, T4, T5, T6, T7, T8, T9, R>>)((t1, t2) -> (t3, t4, t5, t6, t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function3<T1, T2, T3, Function6<T4, T5, T6, T7, T8, T9, R>> curry3() {
        return (Function3<T1, T2, T3, Function6<T4, T5, T6, T7, T8, T9, R>>)((t1, t2, t3) -> (t4, t5, t6, t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function4<T1, T2, T3, T4, Function5<T5, T6, T7, T8, T9, R>> curry4() {
        return (Function4<T1, T2, T3, T4, Function5<T5, T6, T7, T8, T9, R>>)((t1, t2, t3, t4) -> (t5, t6, t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function5<T1, T2, T3, T4, T5, Function4<T6, T7, T8, T9, R>> curry5() {
        return (Function5<T1, T2, T3, T4, T5, Function4<T6, T7, T8, T9, R>>)((t1, t2, t3, t4, t5) -> (t6, t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function6<T1, T2, T3, T4, T5, T6, Function3<T7, T8, T9, R>> curry6() {
        return (Function6<T1, T2, T3, T4, T5, T6, Function3<T7, T8, T9, R>>)((t1, t2, t3, t4, t5, t6) -> (t7, t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function7<T1, T2, T3, T4, T5, T6, T7, BiFunction<T8, T9, R>> curry7() {
        return (Function7<T1, T2, T3, T4, T5, T6, T7, BiFunction<T8, T9, R>>)((t1, t2, t3, t4, t5, t6, t7) -> (t8, t9) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
    
    default Function8<T1, T2, T3, T4, T5, T6, T7, T8, Function<T9, R>> curry8() {
        return (Function8<T1, T2, T3, T4, T5, T6, T7, T8, Function<T9, R>>)((t1, t2, t3, t4, t5, t6, t7, t8) -> t9 -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9));
    }
}
