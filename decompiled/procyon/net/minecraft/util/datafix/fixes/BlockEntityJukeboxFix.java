// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class BlockEntityJukeboxFix extends NamedEntityFix
{
    public BlockEntityJukeboxFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityJukeboxFix", References.BLOCK_ENTITY, "minecraft:jukebox");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:jukebox");
        final Type<?> type = choiceType.findFieldType("RecordItem");
        final OpticFinder<?> opticFinder = DSL.fieldFinder("RecordItem", type);
        final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
        final int _int = dynamic.get("Record").asInt(0);
        if (_int > 0) {
            dynamic.remove("Record");
            final String string = ItemStackTheFlatteningFix.updateItem(ItemIdFix.getItem(_int), 0);
            if (string != null) {
                Dynamic<?> dynamic2 = dynamic.emptyMap();
                dynamic2 = dynamic2.set("id", dynamic2.createString(string));
                dynamic2 = dynamic2.set("Count", dynamic2.createByte((byte)1));
                return (Typed<?>)typed.set((OpticFinder)opticFinder, (Typed)type.readTyped(dynamic2).result().orElseThrow(() -> new IllegalStateException("Could not create record item stack.")).getFirst()).set((OpticFinder)DSL.remainderFinder(), (Object)dynamic);
            }
        }
        return typed;
    }
}
