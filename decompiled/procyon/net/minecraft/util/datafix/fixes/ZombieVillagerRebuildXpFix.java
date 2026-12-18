// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class ZombieVillagerRebuildXpFix extends NamedEntityFix
{
    public ZombieVillagerRebuildXpFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "Zombie Villager XP rebuild", References.ENTITY, "minecraft:zombie_villager");
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final Optional<Number> optional = dynamic.get("Xp").asNumber().result();
            if (optional.isEmpty()) {
                final int _int = dynamic.get("VillagerData").get("level").asInt(1);
                return dynamic.set("Xp", dynamic.createInt(VillagerRebuildLevelAndXpFix.getMinXpPerLevel(_int)));
            }
            else {
                return dynamic;
            }
        });
    }
}
