// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.Map;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import java.util.List;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class InlineBlockPosFormatFix extends DataFix
{
    public InlineBlockPosFormatFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<?> opticFinder = this.entityFinder("minecraft:vex");
        final OpticFinder<?> opticFinder2 = this.entityFinder("minecraft:phantom");
        final OpticFinder<?> opticFinder3 = this.entityFinder("minecraft:turtle");
        final List<OpticFinder<?>> list = List.of(this.entityFinder("minecraft:item_frame"), this.entityFinder("minecraft:glow_item_frame"), this.entityFinder("minecraft:painting"), this.entityFinder("minecraft:leash_knot"));
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("InlineBlockPosFormatFix - player", this.getInputSchema().getType(References.PLAYER), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixPlayer)), this.fixTypeEverywhereTyped("InlineBlockPosFormatFix - entity", this.getInputSchema().getType(References.ENTITY), typed -> {
            typed = typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixLivingEntity).updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixVex)).updateTyped(opticFinder1, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixPhantom)).updateTyped(opticFinder2, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTurtle));
            list.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final OpticFinder<?> opticFinder4 = iterator.next();
                typed = typed.updateTyped((OpticFinder)opticFinder4, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBlockAttached));
            }
            return typed;
        }));
    }
    
    private OpticFinder<?> entityFinder(final String entityName) {
        return DSL.namedChoice(entityName, this.getInputSchema().getChoiceType(References.ENTITY, entityName));
    }
    
    private Dynamic<?> fixPlayer(Dynamic<?> data) {
        data = this.fixLivingEntity(data);
        final Optional<Number> optional = data.get("SpawnX").asNumber().result();
        final Optional<Number> optional2 = data.get("SpawnY").asNumber().result();
        final Optional<Number> optional3 = data.get("SpawnZ").asNumber().result();
        if (optional.isPresent() && optional2.isPresent() && optional3.isPresent()) {
            Dynamic<?> dynamic = data.createMap(Map.of(data.createString("pos"), ExtraDataFixUtils.createBlockPos(data, optional.get().intValue(), optional2.get().intValue(), optional3.get().intValue())));
            dynamic = Dynamic.copyField(data, "SpawnAngle", dynamic, "angle");
            dynamic = Dynamic.copyField(data, "SpawnDimension", dynamic, "dimension");
            dynamic = Dynamic.copyField(data, "SpawnForced", dynamic, "forced");
            data = data.remove("SpawnX").remove("SpawnY").remove("SpawnZ").remove("SpawnAngle").remove("SpawnDimension").remove("SpawnForced");
            data = data.set("respawn", dynamic);
        }
        final Optional<? extends Dynamic<?>> optional4 = data.get("enteredNetherPosition").result();
        if (optional4.isPresent()) {
            data = data.remove("enteredNetherPosition").set("entered_nether_pos", data.createList(Stream.of(data.createDouble(((Dynamic)optional4.get()).get("x").asDouble(0.0)), data.createDouble(((Dynamic)optional4.get()).get("y").asDouble(0.0)), data.createDouble(((Dynamic)optional4.get()).get("z").asDouble(0.0)))));
        }
        return data;
    }
    
    private Dynamic<?> fixLivingEntity(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixInlineBlockPos(data, "SleepingX", "SleepingY", "SleepingZ", "sleeping_pos");
    }
    
    private Dynamic<?> fixVex(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixInlineBlockPos(data.renameField("LifeTicks", "life_ticks"), "BoundX", "BoundY", "BoundZ", "bound_pos");
    }
    
    private Dynamic<?> fixPhantom(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixInlineBlockPos(data.renameField("Size", "size"), "AX", "AY", "AZ", "anchor_pos");
    }
    
    private Dynamic<?> fixTurtle(Dynamic<?> data) {
        data = data.remove("TravelPosX").remove("TravelPosY").remove("TravelPosZ");
        data = ExtraDataFixUtils.fixInlineBlockPos(data, "HomePosX", "HomePosY", "HomePosZ", "home_pos");
        return data.renameField("HasEgg", "has_egg");
    }
    
    private Dynamic<?> fixBlockAttached(final Dynamic<?> data) {
        return ExtraDataFixUtils.fixInlineBlockPos(data, "TileX", "TileY", "TileZ", "block_pos");
    }
}
