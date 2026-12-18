// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class EntityZombieVillagerTypeFix extends NamedEntityFix
{
    private static final int PROFESSION_MAX = 6;
    
    public EntityZombieVillagerTypeFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityZombieVillagerTypeFix", References.ENTITY, "Zombie");
    }
    
    public Dynamic<?> fixTag(Dynamic<?> tag) {
        if (tag.get("IsVillager").asBoolean(false)) {
            if (tag.get("ZombieType").result().isEmpty()) {
                int villagerProfession = this.getVillagerProfession(tag.get("VillagerProfession").asInt(-1));
                if (villagerProfession == -1) {
                    villagerProfession = this.getVillagerProfession(RandomSource.create().nextInt(6));
                }
                tag = tag.set("ZombieType", tag.createInt(villagerProfession));
            }
            tag = tag.remove("IsVillager");
        }
        return tag;
    }
    
    private int getVillagerProfession(final int villagerProfession) {
        return (villagerProfession >= 0 && villagerProfession < 6) ? villagerProfession : -1;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
