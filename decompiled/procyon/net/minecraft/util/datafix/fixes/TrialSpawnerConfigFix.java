// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class TrialSpawnerConfigFix extends NamedEntityWriteReadFix
{
    public TrialSpawnerConfigFix(final Schema outputSchema) {
        super(outputSchema, true, "Trial Spawner config tag fixer", References.BLOCK_ENTITY, "minecraft:trial_spawner");
    }
    
    private static <T> Dynamic<T> moveToConfigTag(Dynamic<T> data) {
        final List<String> list = List.of("spawn_range", "total_mobs", "simultaneous_mobs", "total_mobs_added_per_player", "simultaneous_mobs_added_per_player", "ticks_between_spawn", "spawn_potentials", "loot_tables_to_eject", "items_to_drop_when_ominous");
        final Map<Dynamic<T>, Dynamic<T>> map = new HashMap<Dynamic<T>, Dynamic<T>>(list.size());
        for (final String string : list) {
            final Optional<Dynamic<T>> optional = data.get(string).get().result();
            if (optional.isPresent()) {
                map.put(data.createString(string), optional.get());
                data = data.remove(string);
            }
        }
        return map.isEmpty() ? data : data.set("normal_config", data.createMap(map));
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        return (Dynamic<T>)moveToConfigTag((Dynamic<Object>)tag);
    }
}
