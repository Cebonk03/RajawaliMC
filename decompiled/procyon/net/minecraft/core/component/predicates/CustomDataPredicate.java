// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.DataComponentGetter;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.criterion.NbtPredicate;

record CustomDataPredicate(NbtPredicate value) implements DataComponentPredicate {
    public static final Codec<CustomDataPredicate> CODEC;
    
    @Override
    public boolean matches(final DataComponentGetter componentGetter) {
        return this.value.matches(componentGetter);
    }
    
    public static CustomDataPredicate customData(final NbtPredicate value) {
        return new CustomDataPredicate(value);
    }
    
    static {
        CODEC = NbtPredicate.CODEC.xmap((Function<? super NbtPredicate, ? extends CustomDataPredicate>)CustomDataPredicate::new, (Function<? super CustomDataPredicate, ? extends NbtPredicate>)CustomDataPredicate::value);
    }
}
