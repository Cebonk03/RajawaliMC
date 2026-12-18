// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class BlockEntityBlockStateFix extends NamedEntityFix
{
    public BlockEntityBlockStateFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityBlockStateFix", References.BLOCK_ENTITY, "minecraft:piston");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        final Type<?> choiceType = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:piston");
        final Type<?> type = choiceType.findFieldType("blockState");
        final OpticFinder<?> opticFinder = DSL.fieldFinder("blockState", type);
        Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
        final int _int = dynamic.get("blockId").asInt(0);
        dynamic = dynamic.remove("blockId");
        final int i = dynamic.get("blockData").asInt(0) & 0xF;
        dynamic = dynamic.remove("blockData");
        final Dynamic<?> tag = BlockStateData.getTag(_int << 4 | i);
        final Typed<?> typed2 = choiceType.pointTyped(typed.getOps()).orElseThrow(() -> new IllegalStateException("Could not create new piston block entity."));
        return (Typed<?>)typed2.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic).set((OpticFinder)opticFinder, (Typed)type.readTyped(tag).result().orElseThrow(() -> new IllegalStateException("Could not parse newly created block state tag.")).getFirst());
    }
}
