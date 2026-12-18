// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.DataFix;

public class EntityRedundantChanceTagsFix extends DataFix
{
    private static final Codec<List<Float>> FLOAT_LIST_CODEC;
    
    public EntityRedundantChanceTagsFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("EntityRedundantChanceTagsFix", this.getInputSchema().getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            if (isZeroList(dynamic.get("HandDropChances"), 2)) {
                dynamic = dynamic.remove("HandDropChances");
            }
            if (isZeroList(dynamic.get("ArmorDropChances"), 4)) {
                dynamic = dynamic.remove("ArmorDropChances");
            }
            return dynamic;
        }));
    }
    
    private static boolean isZeroList(final OptionalDynamic<?> list, final int size) {
        final Codec<List<Float>> float_LIST_CODEC = EntityRedundantChanceTagsFix.FLOAT_LIST_CODEC;
        Objects.requireNonNull(float_LIST_CODEC);
        return list.flatMap((Function<? super Dynamic<?>, ? extends DataResult<Object>>)float_LIST_CODEC::parse).map(list1 -> list1.size() == size && list1.stream().allMatch(_float -> _float == 0.0f)).result().orElse(false);
    }
    
    static {
        FLOAT_LIST_CODEC = Codec.FLOAT.listOf();
    }
}
