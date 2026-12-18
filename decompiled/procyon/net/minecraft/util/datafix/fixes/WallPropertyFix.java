// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Typed;
import java.util.function.Predicate;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class WallPropertyFix extends DataFix
{
    private static final Set<String> WALL_BLOCKS;
    
    public WallPropertyFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("WallPropertyFix", this.getInputSchema().getType(References.BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)WallPropertyFix::upgradeBlockStateTag));
    }
    
    private static String mapProperty(final String property) {
        return "true".equals(property) ? "low" : "none";
    }
    
    private static <T> Dynamic<T> fixWallProperty(final Dynamic<T> dynamic, final String key) {
        return dynamic.update(key, dynamic1 -> {
            dynamic1.asString().result().map(WallPropertyFix::mapProperty);
            Objects.requireNonNull(dynamic1);
            final Optional optional;
            return DataFixUtils.orElse(optional.map(dynamic1::createString), dynamic1);
        });
    }
    
    private static <T> Dynamic<T> upgradeBlockStateTag(final Dynamic<T> dynamic) {
        final Optional<String> result = dynamic.get("Name").asString().result();
        final Set<String> wall_BLOCKS = WallPropertyFix.WALL_BLOCKS;
        Objects.requireNonNull(wall_BLOCKS);
        final boolean isPresent = result.filter(wall_BLOCKS::contains).isPresent();
        return isPresent ? dynamic.update("Properties", dynamic1 -> {
            final Dynamic<?> dynamic2 = fixWallProperty((Dynamic<?>)dynamic1, "east");
            final Dynamic<?> dynamic3 = fixWallProperty(dynamic2, "west");
            final Dynamic<?> dynamic4 = fixWallProperty(dynamic3, "north");
            return fixWallProperty(dynamic4, "south");
        }) : dynamic;
    }
    
    static {
        WALL_BLOCKS = ImmutableSet.of("minecraft:andesite_wall", "minecraft:brick_wall", "minecraft:cobblestone_wall", "minecraft:diorite_wall", "minecraft:end_stone_brick_wall", "minecraft:granite_wall", "minecraft:mossy_cobblestone_wall", "minecraft:mossy_stone_brick_wall", "minecraft:nether_brick_wall", "minecraft:prismarine_wall", "minecraft:red_nether_brick_wall", "minecraft:red_sandstone_wall", "minecraft:sandstone_wall", "minecraft:stone_brick_wall");
    }
}
