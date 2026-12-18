// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class BlockEntityFurnaceBurnTimeFix extends NamedEntityFix
{
    public BlockEntityFurnaceBurnTimeFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false, "BlockEntityFurnaceBurnTimeFix" + entityName, References.BLOCK_ENTITY, entityName);
    }
    
    public Dynamic<?> fixBurnTime(Dynamic<?> tag) {
        tag = tag.renameField("CookTime", "cooking_time_spent");
        tag = tag.renameField("CookTimeTotal", "cooking_total_time");
        tag = tag.renameField("BurnTime", "lit_time_remaining");
        return tag.setFieldIfPresent("lit_total_time", tag.get("lit_time_remaining").result());
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBurnTime);
    }
}
