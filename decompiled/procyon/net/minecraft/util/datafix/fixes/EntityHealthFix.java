// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import com.mojang.datafixers.Typed;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import com.mojang.datafixers.DataFix;

public class EntityHealthFix extends DataFix
{
    private static final Set<String> ENTITIES;
    
    public EntityHealthFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public Dynamic<?> fixTag(Dynamic<?> tag) {
        final Optional<Number> optional = tag.get("HealF").asNumber().result();
        final Optional<Number> optional2 = tag.get("Health").asNumber().result();
        float f;
        if (optional.isPresent()) {
            f = optional.get().floatValue();
            tag = tag.remove("HealF");
        }
        else {
            if (!optional2.isPresent()) {
                return tag;
            }
            f = optional2.get().floatValue();
        }
        return tag.set("Health", tag.createFloat(f));
    }
    
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("EntityHealthFix", this.getInputSchema().getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag));
    }
    
    static {
        ENTITIES = Sets.newHashSet("ArmorStand", "Bat", "Blaze", "CaveSpider", "Chicken", "Cow", "Creeper", "EnderDragon", "Enderman", "Endermite", "EntityHorse", "Ghast", "Giant", "Guardian", "LavaSlime", "MushroomCow", "Ozelot", "Pig", "PigZombie", "Rabbit", "Sheep", "Shulker", "Silverfish", "Skeleton", "Slime", "SnowMan", "Spider", "Squid", "Villager", "VillagerGolem", "Witch", "WitherBoss", "Wolf", "Zombie");
    }
}
