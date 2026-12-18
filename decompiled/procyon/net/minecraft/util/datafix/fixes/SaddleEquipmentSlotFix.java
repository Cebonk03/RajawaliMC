// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.types.templates.TaggedChoice;
import net.minecraft.util.Util;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.function.Function;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class SaddleEquipmentSlotFix extends DataFix
{
    private static final Set<String> ENTITIES_WITH_SADDLE_ITEM;
    private static final Set<String> ENTITIES_WITH_SADDLE_FLAG;
    private static final String SADDLE_FLAG = "Saddle";
    private static final String NEW_SADDLE = "saddle";
    
    public SaddleEquipmentSlotFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
        final OpticFinder<Pair<String, ?>> opticFinder = DSL.typeFinder((Type<Pair<String, ?>>)taggedChoiceType);
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.ENTITY);
        final Type<?> type3 = ExtraDataFixUtils.patchSubType(type, type, type2);
        return this.fixTypeEverywhereTyped("SaddleEquipmentSlotFix", type, type2, typed -> {
            final String string = typed.getOptional(opticFinder).map(Pair::getFirst).map((Function<? super Object, ? extends String>)NamespacedSchema::ensureNamespaced).orElse("");
            final Typed<?> typed2 = ExtraDataFixUtils.cast((Type<?>)type2, (com.mojang.datafixers.Typed<Object>)typed);
            if (SaddleEquipmentSlotFix.ENTITIES_WITH_SADDLE_ITEM.contains(string)) {
                return Util.writeAndReadTypedOrThrow(typed2, (Type<Object>)type1, SaddleEquipmentSlotFix::fixEntityWithSaddleItem);
            }
            else {
                return SaddleEquipmentSlotFix.ENTITIES_WITH_SADDLE_FLAG.contains(string) ? Util.writeAndReadTypedOrThrow(typed2, (Type<Object>)type1, SaddleEquipmentSlotFix::fixEntityWithSaddleFlag) : ExtraDataFixUtils.cast((Type<Object>)type1, (com.mojang.datafixers.Typed<Object>)typed);
            }
        });
    }
    
    private static Dynamic<?> fixEntityWithSaddleItem(final Dynamic<?> data) {
        return data.get("SaddleItem").result().isEmpty() ? data : fixDropChances(data.renameField("SaddleItem", "saddle"));
    }
    
    private static Dynamic<?> fixEntityWithSaddleFlag(Dynamic<?> data) {
        final boolean _boolean = data.get("Saddle").asBoolean(false);
        data = data.remove("Saddle");
        if (!_boolean) {
            return data;
        }
        final Dynamic<?> dynamic = data.emptyMap().set("id", data.createString("minecraft:saddle")).set("count", data.createInt(1));
        return fixDropChances(data.set("saddle", dynamic));
    }
    
    private static Dynamic<?> fixDropChances(final Dynamic<?> data) {
        final Dynamic<?> dynamic = data.get("drop_chances").orElseEmptyMap().set("saddle", data.createFloat(2.0f));
        return data.set("drop_chances", dynamic);
    }
    
    static {
        ENTITIES_WITH_SADDLE_ITEM = Set.of("minecraft:horse", "minecraft:skeleton_horse", "minecraft:zombie_horse", "minecraft:donkey", "minecraft:mule", "minecraft:camel", "minecraft:llama", "minecraft:trader_llama");
        ENTITIES_WITH_SADDLE_FLAG = Set.of("minecraft:pig", "minecraft:strider");
    }
}
