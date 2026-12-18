// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Map;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Objects;
import java.util.HashMap;

public final class V3447
{
    private static final int VERSION = 3447;
    
    public static void register() {
        final String[] targets = { "minecraft:angler_pottery_shard", "minecraft:archer_pottery_shard", "minecraft:arms_up_pottery_shard", "minecraft:blade_pottery_shard", "minecraft:brewer_pottery_shard", "minecraft:burn_pottery_shard", "minecraft:danger_pottery_shard", "minecraft:explorer_pottery_shard", "minecraft:friend_pottery_shard", "minecraft:heart_pottery_shard", "minecraft:heartbreak_pottery_shard", "minecraft:howl_pottery_shard", "minecraft:miner_pottery_shard", "minecraft:mourner_pottery_shard", "minecraft:plenty_pottery_shard", "minecraft:prize_pottery_shard", "minecraft:sheaf_pottery_shard", "minecraft:shelter_pottery_shard", "minecraft:skull_pottery_shard", "minecraft:snort_pottery_shard" };
        final Map<String, String> rename = new HashMap<String, String>(targets.length);
        for (final String target : targets) {
            final String replace = target.replace("_pottery_shard", "_pottery_sherd");
            if (rename.put(target, replace) != null) {
                throw new IllegalArgumentException("Duplicate target " + target);
            }
        }
        final int version = 3447;
        final Map<String, String> obj = rename;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractItemRename.register(version, (Function<String, String>)obj::get);
    }
    
    private V3447() {
    }
}
