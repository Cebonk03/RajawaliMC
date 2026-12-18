// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class BeehiveFieldRenameFix extends DataFix
{
    public BeehiveFieldRenameFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    private Dynamic<?> fixBeehive(final Dynamic<?> tag) {
        return tag.remove("Bees");
    }
    
    private Dynamic<?> fixBee(Dynamic<?> tag) {
        tag = tag.remove("EntityData");
        tag = tag.renameField("TicksInHive", "ticks_in_hive");
        return tag.renameField("MinOccupationTicks", "min_ticks_in_hive");
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:beehive");
        final OpticFinder<?> opticFinder = DSL.namedChoice("minecraft:beehive", choiceType);
        final List.ListType<?> listType = (List.ListType)choiceType.findFieldType("Bees");
        final Type<?> element = listType.getElement();
        final OpticFinder<?> opticFinder2 = DSL.fieldFinder("Bees", listType);
        final OpticFinder<?> opticFinder3 = DSL.typeFinder(element);
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.BLOCK_ENTITY);
        return this.fixTypeEverywhereTyped("BeehiveFieldRenameFix", type, type2, typed -> ExtraDataFixUtils.cast((Type<Object>)type1, (com.mojang.datafixers.Typed<Object>)typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBeehive).updateTyped(opticFinder1, typed2 -> typed2.updateTyped(opticFinder2, typed3 -> typed3.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBee))))));
    }
}
