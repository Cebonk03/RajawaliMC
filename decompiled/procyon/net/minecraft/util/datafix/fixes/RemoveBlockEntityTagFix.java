// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.Util;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class RemoveBlockEntityTagFix extends DataFix
{
    private final Set<String> blockEntityIdsToDrop;
    
    public RemoveBlockEntityTagFix(final Schema outputSchema, final Set<String> blockEntityIdsToDrop) {
        super(outputSchema, true);
        this.blockEntityIdsToDrop = blockEntityIdsToDrop;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = type.findField("tag");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("BlockEntityTag");
        final Type<?> type2 = this.getInputSchema().getType(References.ENTITY);
        final OpticFinder<?> opticFinder3 = DSL.namedChoice("minecraft:falling_block", this.getInputSchema().getChoiceType(References.ENTITY, "minecraft:falling_block"));
        final OpticFinder<?> opticFinder4 = opticFinder3.type().findField("TileEntityData");
        final Type<?> type3 = this.getInputSchema().getType(References.STRUCTURE);
        final OpticFinder<?> opticFinder5 = type3.findField("blocks");
        final OpticFinder<?> opticFinder6 = DSL.typeFinder(((List.ListType)opticFinder5.type()).getElement());
        final OpticFinder<?> opticFinder7 = opticFinder6.type().findField("nbt");
        final OpticFinder<String> opticFinder8 = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        return TypeRewriteRule.seq(this.fixTypeEverywhereTyped("ItemRemoveBlockEntityTagFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> this.removeBlockEntity((Typed<?>)typed1, opticFinder1, opticFinder7, "BlockEntityTag"))), new TypeRewriteRule[] { this.fixTypeEverywhereTyped("FallingBlockEntityRemoveBlockEntityTagFix", type2, typed -> typed.updateTyped(opticFinder2, typed1 -> this.removeBlockEntity((Typed<?>)typed1, opticFinder3, opticFinder7, "TileEntityData"))), this.fixTypeEverywhereTyped("StructureRemoveBlockEntityTagFix", type3, typed -> typed.updateTyped(opticFinder4, typed1 -> typed1.updateTyped(opticFinder5, typed2 -> this.removeBlockEntity((Typed<?>)typed2, opticFinder6, opticFinder7, "nbt")))), this.convertUnchecked("ItemRemoveBlockEntityTagFix - update block entity type", this.getInputSchema().getType(References.BLOCK_ENTITY), this.getOutputSchema().getType(References.BLOCK_ENTITY)) });
    }
    
    private Typed<?> removeBlockEntity(final Typed<?> data, final OpticFinder<?> tagFinder, final OpticFinder<String> idFinder, final String key) {
        final Optional<? extends Typed<?>> optionalTyped = data.getOptionalTyped((OpticFinder)tagFinder);
        if (optionalTyped.isEmpty()) {
            return data;
        }
        final String string = ((Typed)optionalTyped.get()).getOptional((OpticFinder)idFinder).orElse("");
        return this.blockEntityIdsToDrop.contains(string) ? Util.writeAndReadTypedOrThrow(data, (Type<Object>)data.getType(), dynamic -> dynamic.remove(key)) : data;
    }
}
