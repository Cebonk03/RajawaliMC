// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class BoatSplitFix extends DataFix
{
    public BoatSplitFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    private static boolean isNormalBoat(final String id) {
        return id.equals("minecraft:boat");
    }
    
    private static boolean isChestBoat(final String id) {
        return id.equals("minecraft:chest_boat");
    }
    
    private static boolean isAnyBoat(final String id) {
        return isNormalBoat(id) || isChestBoat(id);
    }
    
    private static String mapVariantToNormalBoat(final String variant) {
        return switch (variant) {
            case "spruce" -> "minecraft:spruce_boat";
            case "birch" -> "minecraft:birch_boat";
            case "jungle" -> "minecraft:jungle_boat";
            case "acacia" -> "minecraft:acacia_boat";
            case "cherry" -> "minecraft:cherry_boat";
            case "dark_oak" -> "minecraft:dark_oak_boat";
            case "mangrove" -> "minecraft:mangrove_boat";
            case "bamboo" -> "minecraft:bamboo_raft";
            default -> "minecraft:oak_boat";
        };
    }
    
    private static String mapVariantToChestBoat(final String variant) {
        return switch (variant) {
            case "spruce" -> "minecraft:spruce_chest_boat";
            case "birch" -> "minecraft:birch_chest_boat";
            case "jungle" -> "minecraft:jungle_chest_boat";
            case "acacia" -> "minecraft:acacia_chest_boat";
            case "cherry" -> "minecraft:cherry_chest_boat";
            case "dark_oak" -> "minecraft:dark_oak_chest_boat";
            case "mangrove" -> "minecraft:mangrove_chest_boat";
            case "bamboo" -> "minecraft:bamboo_chest_raft";
            default -> "minecraft:oak_chest_boat";
        };
    }
    
    public TypeRewriteRule makeRule() {
        final OpticFinder<String> opticFinder = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        final Type<?> type = this.getInputSchema().getType(References.ENTITY);
        final Type<?> type2 = this.getOutputSchema().getType(References.ENTITY);
        return this.fixTypeEverywhereTyped("BoatSplitFix", type, type2, typed -> {
            final Optional<String> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && isAnyBoat(optional.get())) {
                final Dynamic<?> dynamic = (Dynamic<?>)typed.getOrCreate((OpticFinder)DSL.remainderFinder());
                final Optional<String> optional2 = dynamic.get("Type").asString().result();
                String string;
                if (isChestBoat(optional.get())) {
                    string = optional2.map((Function<? super String, ? extends String>)BoatSplitFix::mapVariantToChestBoat).orElse("minecraft:oak_chest_boat");
                }
                else {
                    string = optional2.map((Function<? super String, ? extends String>)BoatSplitFix::mapVariantToNormalBoat).orElse("minecraft:oak_boat");
                }
                return ExtraDataFixUtils.cast((Type<Object>)type1, (com.mojang.datafixers.Typed<Object>)typed).update((OpticFinder)DSL.remainderFinder(), data -> data.remove("Type")).set(opticFinder, (Object)string);
            }
            else {
                return ExtraDataFixUtils.cast((Type<Object>)type1, (com.mojang.datafixers.Typed<Object>)typed);
            }
        });
    }
}
