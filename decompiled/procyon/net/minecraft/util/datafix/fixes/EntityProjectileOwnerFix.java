// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import java.util.function.Function;
import java.util.Arrays;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class EntityProjectileOwnerFix extends DataFix
{
    public EntityProjectileOwnerFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        return this.fixTypeEverywhereTyped("EntityProjectileOwner", inputSchema.getType(References.ENTITY), this::updateProjectiles);
    }
    
    private Typed<?> updateProjectiles(Typed<?> typed) {
        typed = this.updateEntity(typed, "minecraft:egg", this::updateOwnerThrowable);
        typed = this.updateEntity(typed, "minecraft:ender_pearl", this::updateOwnerThrowable);
        typed = this.updateEntity(typed, "minecraft:experience_bottle", this::updateOwnerThrowable);
        typed = this.updateEntity(typed, "minecraft:snowball", this::updateOwnerThrowable);
        typed = this.updateEntity(typed, "minecraft:potion", this::updateOwnerThrowable);
        typed = this.updateEntity(typed, "minecraft:llama_spit", this::updateOwnerLlamaSpit);
        typed = this.updateEntity(typed, "minecraft:arrow", this::updateOwnerArrow);
        typed = this.updateEntity(typed, "minecraft:spectral_arrow", this::updateOwnerArrow);
        return this.updateEntity(typed, "minecraft:trident", this::updateOwnerArrow);
    }
    
    private Dynamic<?> updateOwnerArrow(final Dynamic<?> arrowTag) {
        final long _long = arrowTag.get("OwnerUUIDMost").asLong(0L);
        final long _long2 = arrowTag.get("OwnerUUIDLeast").asLong(0L);
        return this.setUUID(arrowTag, _long, _long2).remove("OwnerUUIDMost").remove("OwnerUUIDLeast");
    }
    
    private Dynamic<?> updateOwnerLlamaSpit(final Dynamic<?> llamaSpitTag) {
        final OptionalDynamic<?> optionalDynamic = llamaSpitTag.get("Owner");
        final long _long = optionalDynamic.get("OwnerUUIDMost").asLong(0L);
        final long _long2 = optionalDynamic.get("OwnerUUIDLeast").asLong(0L);
        return this.setUUID(llamaSpitTag, _long, _long2).remove("Owner");
    }
    
    private Dynamic<?> updateOwnerThrowable(final Dynamic<?> throwableTag) {
        final String string = "owner";
        final OptionalDynamic<?> optionalDynamic = throwableTag.get("owner");
        final long _long = optionalDynamic.get("M").asLong(0L);
        final long _long2 = optionalDynamic.get("L").asLong(0L);
        return this.setUUID(throwableTag, _long, _long2).remove("owner");
    }
    
    private Dynamic<?> setUUID(final Dynamic<?> dynamic, final long uuidMost, final long uuidLeast) {
        final String string = "OwnerUUID";
        return (uuidMost != 0L && uuidLeast != 0L) ? dynamic.set("OwnerUUID", dynamic.createIntList(Arrays.stream(createUUIDArray(uuidMost, uuidLeast)))) : dynamic;
    }
    
    private static int[] createUUIDArray(final long uuidMost, final long uuidLeast) {
        return new int[] { (int)(uuidMost >> 32), (int)uuidMost, (int)(uuidLeast >> 32), (int)uuidLeast };
    }
    
    private Typed<?> updateEntity(final Typed<?> typed, final String choiceName, final Function<Dynamic<?>, Dynamic<?>> updater) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.ENTITY, choiceName);
        final Type<?> choiceType2 = this.getOutputSchema().getChoiceType(References.ENTITY, choiceName);
        return (Typed<?>)typed.updateTyped((OpticFinder)DSL.namedChoice(choiceName, choiceType), (Type)choiceType2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), updater));
    }
}
