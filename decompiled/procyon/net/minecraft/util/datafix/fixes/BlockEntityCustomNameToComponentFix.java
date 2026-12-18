// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import net.minecraft.util.Util;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class BlockEntityCustomNameToComponentFix extends DataFix
{
    private static final Set<String> NAMEABLE_BLOCK_ENTITIES;
    
    public BlockEntityCustomNameToComponentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<String> opticFinder = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> type3 = ExtraDataFixUtils.patchSubType(type, type, type2);
        return this.fixTypeEverywhereTyped("BlockEntityCustomNameToComponentFix", type, type2, typed -> {
            final Optional<String> optional = typed.getOptional(opticFinder);
            return (optional.isPresent() && !BlockEntityCustomNameToComponentFix.NAMEABLE_BLOCK_ENTITIES.contains(optional.get())) ? ExtraDataFixUtils.cast((Type<Object>)type1, (com.mojang.datafixers.Typed<Object>)typed) : Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)ExtraDataFixUtils.cast((Type<A>)type2, (com.mojang.datafixers.Typed<Object>)typed), (Type<Object>)type1, BlockEntityCustomNameToComponentFix::fixTagCustomName);
        });
    }
    
    public static <T> Dynamic<T> fixTagCustomName(final Dynamic<T> tag) {
        final String string = tag.get("CustomName").asString("");
        return string.isEmpty() ? tag.remove("CustomName") : tag.set("CustomName", LegacyComponentDataFixUtils.createPlainTextComponent(tag.getOps(), string));
    }
    
    static {
        NAMEABLE_BLOCK_ENTITIES = Set.of(new String[] { "minecraft:beacon", "minecraft:banner", "minecraft:brewing_stand", "minecraft:chest", "minecraft:trapped_chest", "minecraft:dispenser", "minecraft:dropper", "minecraft:enchanting_table", "minecraft:furnace", "minecraft:hopper", "minecraft:shulker_box" });
    }
}
