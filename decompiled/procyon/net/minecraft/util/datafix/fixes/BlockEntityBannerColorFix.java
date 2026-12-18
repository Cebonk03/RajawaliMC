// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class BlockEntityBannerColorFix extends NamedEntityFix
{
    public BlockEntityBannerColorFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityBannerColorFix", References.BLOCK_ENTITY, "minecraft:banner");
    }
    
    public Dynamic<?> fixTag(Dynamic<?> tag) {
        tag = tag.update("Base", dynamic -> dynamic.createInt(15 - dynamic.asInt(0)));
        return tag.update("Patterns", dynamic -> {
            dynamic.asStreamOpt().map(stream -> stream.map(dynamic1 -> dynamic1.update("Color", dynamic2 -> dynamic2.createInt(15 - dynamic2.asInt(0)))));
            Objects.requireNonNull(dynamic);
            final DataResult dataResult;
            return DataFixUtils.orElse(dataResult.map(dynamic::createList).result(), dynamic);
        });
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
