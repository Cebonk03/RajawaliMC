// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityBrushableBlockFieldsRenameFix extends NamedEntityFix
{
    public EntityBrushableBlockFieldsRenameFix(final Schema outputSchema) {
        super(outputSchema, false, "EntityBrushableBlockFieldsRenameFix", References.BLOCK_ENTITY, "minecraft:brushable_block");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        return tag.renameField("loot_table", "LootTable").renameField("loot_table_seed", "LootTableSeed");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
