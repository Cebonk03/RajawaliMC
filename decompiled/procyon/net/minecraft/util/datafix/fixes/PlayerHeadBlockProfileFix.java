// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class PlayerHeadBlockProfileFix extends NamedEntityFix
{
    public PlayerHeadBlockProfileFix(final Schema outputSchema) {
        super(outputSchema, false, "PlayerHeadBlockProfileFix", References.BLOCK_ENTITY, "minecraft:skull");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fix);
    }
    
    private <T> Dynamic<T> fix(Dynamic<T> tag) {
        final Optional<Dynamic<T>> optional = tag.get("SkullOwner").result();
        final Optional<Dynamic<T>> optional2 = tag.get("ExtraType").result();
        final Optional<Dynamic<T>> optional3 = optional.or(() -> optional1);
        if (optional3.isEmpty()) {
            return tag;
        }
        tag = tag.remove("SkullOwner").remove("ExtraType");
        return tag.set("profile", ItemStackComponentizationFix.fixProfile(optional3.get()));
    }
}
