// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.datafixers.Typed;
import java.util.stream.Stream;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.datafixers.DataFix;

public class ItemStackEnchantmentNamesFix extends DataFix
{
    private static final Int2ObjectMap<String> MAP;
    
    public ItemStackEnchantmentNamesFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = type.findField("tag");
        return this.fixTypeEverywhereTyped("ItemStackEnchantmentFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag)));
    }
    
    private Dynamic<?> fixTag(Dynamic<?> tag) {
        final DataResult<Object> map = tag.get("ench").asStreamOpt().map(stream -> stream.map(dynamic -> dynamic.set("id", dynamic.createString(ItemStackEnchantmentNamesFix.MAP.getOrDefault(dynamic.get("id").asInt(0), "null")))));
        final Dynamic<?> obj = tag;
        Objects.requireNonNull(obj);
        final Optional<? extends Dynamic<?>> optional = (Optional<? extends Dynamic<?>>)map.map((Function<? super Object, ?>)obj::createList).result();
        if (optional.isPresent()) {
            tag = tag.remove("ench").set("Enchantments", (Dynamic<?>)optional.get());
        }
        return tag.update("StoredEnchantments", dynamic -> {
            dynamic.asStreamOpt().map(stream -> stream.map(dynamic1 -> dynamic1.set("id", dynamic1.createString(ItemStackEnchantmentNamesFix.MAP.getOrDefault(dynamic1.get("id").asInt(0), "null")))));
            Objects.requireNonNull(dynamic);
            final DataResult dataResult;
            return DataFixUtils.orElse(dataResult.map(dynamic::createList).result(), dynamic);
        });
    }
    
    static {
        MAP = DataFixUtils.make((Int2ObjectOpenHashMap)new Int2ObjectOpenHashMap(), map -> {
            map.put(0, "minecraft:protection");
            map.put(1, "minecraft:fire_protection");
            map.put(2, "minecraft:feather_falling");
            map.put(3, "minecraft:blast_protection");
            map.put(4, "minecraft:projectile_protection");
            map.put(5, "minecraft:respiration");
            map.put(6, "minecraft:aqua_affinity");
            map.put(7, "minecraft:thorns");
            map.put(8, "minecraft:depth_strider");
            map.put(9, "minecraft:frost_walker");
            map.put(10, "minecraft:binding_curse");
            map.put(16, "minecraft:sharpness");
            map.put(17, "minecraft:smite");
            map.put(18, "minecraft:bane_of_arthropods");
            map.put(19, "minecraft:knockback");
            map.put(20, "minecraft:fire_aspect");
            map.put(21, "minecraft:looting");
            map.put(22, "minecraft:sweeping");
            map.put(32, "minecraft:efficiency");
            map.put(33, "minecraft:silk_touch");
            map.put(34, "minecraft:unbreaking");
            map.put(35, "minecraft:fortune");
            map.put(48, "minecraft:power");
            map.put(49, "minecraft:punch");
            map.put(50, "minecraft:flame");
            map.put(51, "minecraft:infinity");
            map.put(61, "minecraft:luck_of_the_sea");
            map.put(62, "minecraft:lure");
            map.put(65, "minecraft:loyalty");
            map.put(66, "minecraft:impaling");
            map.put(67, "minecraft:riptide");
            map.put(68, "minecraft:channeling");
            map.put(70, "minecraft:mending");
            map.put(71, "minecraft:vanishing_curse");
        });
    }
}
