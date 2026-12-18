// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, R>
{
    R apply(final T1 p0, final T2 p1, final T3 p2, final T4 p3, final T5 p4, final T6 p5, final T7 p6, final T8 p7, final T9 p8, final T10 p9, final T11 p10);
    
    default Function<T1, Function10<T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, R>> curry() {
        return (Function<T1, Function10<T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, R>>)(t1 -> (t2, t3, t4, t5, t6, t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default BiFunction<T1, T2, Function9<T3, T4, T5, T6, T7, T8, T9, T10, T11, R>> curry2() {
        return (BiFunction<T1, T2, Function9<T3, T4, T5, T6, T7, T8, T9, T10, T11, R>>)((t1, t2) -> (t3, t4, t5, t6, t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function3<T1, T2, T3, Function8<T4, T5, T6, T7, T8, T9, T10, T11, R>> curry3() {
        return (Function3<T1, T2, T3, Function8<T4, T5, T6, T7, T8, T9, T10, T11, R>>)((t1, t2, t3) -> (t4, t5, t6, t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function4<T1, T2, T3, T4, Function7<T5, T6, T7, T8, T9, T10, T11, R>> curry4() {
        return (Function4<T1, T2, T3, T4, Function7<T5, T6, T7, T8, T9, T10, T11, R>>)((t1, t2, t3, t4) -> (t5, t6, t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function5<T1, T2, T3, T4, T5, Function6<T6, T7, T8, T9, T10, T11, R>> curry5() {
        return (Function5<T1, T2, T3, T4, T5, Function6<T6, T7, T8, T9, T10, T11, R>>)((t1, t2, t3, t4, t5) -> (t6, t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function6<T1, T2, T3, T4, T5, T6, Function5<T7, T8, T9, T10, T11, R>> curry6() {
        return (Function6<T1, T2, T3, T4, T5, T6, Function5<T7, T8, T9, T10, T11, R>>)((t1, t2, t3, t4, t5, t6) -> (t7, t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function7<T1, T2, T3, T4, T5, T6, T7, Function4<T8, T9, T10, T11, R>> curry7() {
        return (Function7<T1, T2, T3, T4, T5, T6, T7, Function4<T8, T9, T10, T11, R>>)((t1, t2, t3, t4, t5, t6, t7) -> (t8, t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function8<T1, T2, T3, T4, T5, T6, T7, T8, Function3<T9, T10, T11, R>> curry8() {
        return (Function8<T1, T2, T3, T4, T5, T6, T7, T8, Function3<T9, T10, T11, R>>)((t1, t2, t3, t4, t5, t6, t7, t8) -> (t9, t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, BiFunction<T10, T11, R>> curry9() {
        return (Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, BiFunction<T10, T11, R>>)((t1, t2, t3, t4, t5, t6, t7, t8, t9) -> (t10, t11) -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
    
    default Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, Function<T11, R>> curry10() {
        return (Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, Function<T11, R>>)((t1, t2, t3, t4, t5, t6, t7, t8, t9, t10) -> t11 -> this.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11));
    }
}
