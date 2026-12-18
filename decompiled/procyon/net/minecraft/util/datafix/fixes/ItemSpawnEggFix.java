// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ItemSpawnEggFix extends DataFix
{
    public static final String[] ID_TO_ENTITY;
    
    public ItemSpawnEggFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Schema inputSchema = this.getInputSchema();
        final Type<?> type = inputSchema.getType(References.ITEM_STACK);
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<String> opticFinder2 = DSL.fieldFinder("id", DSL.string());
        final OpticFinder<?> opticFinder3 = type.findField("tag");
        final OpticFinder<?> opticFinder4 = opticFinder3.type().findField("EntityTag");
        final OpticFinder<?> opticFinder5 = DSL.typeFinder(inputSchema.getTypeRaw(References.ENTITY));
        return this.fixTypeEverywhereTyped("ItemSpawnEggFix", type, typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(optional.get().getSecond(), "minecraft:spawn_egg")) {
                final Dynamic<?> dynamic = (Dynamic<?>)typed.get((OpticFinder)DSL.remainderFinder());
                final short _short = dynamic.get("Damage").asShort((short)0);
                final Optional<? extends Typed<?>> optionalTyped = typed.getOptionalTyped(opticFinder2);
                Typed<?> typed3 = null;
                final Optional<? extends Typed<?>> optional2 = optionalTyped.flatMap(typed3 -> typed3.getOptionalTyped(opticFinder3));
                final Optional<? extends Typed<?>> optional3 = optional2.flatMap(typed3 -> typed3.getOptionalTyped(opticFinder4));
                final Optional<String> optional4 = optional3.flatMap(typed3 -> typed3.getOptional(opticFinder1));
                Typed<?> typed2 = (Typed<?>)typed;
                final String string = ItemSpawnEggFix.ID_TO_ENTITY[_short & 0xFF];
                if (string != null && (optional4.isEmpty() || !Objects.equals(optional4.get(), string))) {
                    typed3 = (Typed<?>)typed.getOrCreateTyped(opticFinder2);
                    final Dynamic<?> dynamic2 = DataFixUtils.orElse(typed3.getOptionalTyped(opticFinder3).map(typed3 -> typed3.write().getOrThrow()), dynamic.emptyMap());
                    final Dynamic<?> dynamic3 = dynamic2.set("id", dynamic2.createString(string));
                    typed2 = (Typed<?>)typed.set(opticFinder2, (Typed)ExtraDataFixUtils.readAndSet(typed3, (OpticFinder<Object>)opticFinder3, dynamic3));
                }
                if (_short != 0) {
                    final Dynamic<?> dynamic4 = dynamic.set("Damage", dynamic.createShort((short)0));
                    typed2 = (Typed<?>)typed2.set((OpticFinder)DSL.remainderFinder(), (Object)dynamic4);
                }
                return typed2;
            }
            else {
                return (Typed<?>)typed;
            }
        });
    }
    
    static {
        ID_TO_ENTITY = DataFixUtils.make(new String[256], array -> {
            array[1] = "Item";
            array[2] = "XPOrb";
            array[7] = "ThrownEgg";
            array[8] = "LeashKnot";
            array[9] = "Painting";
            array[10] = "Arrow";
            array[11] = "Snowball";
            array[12] = "Fireball";
            array[13] = "SmallFireball";
            array[14] = "ThrownEnderpearl";
            array[15] = "EyeOfEnderSignal";
            array[16] = "ThrownPotion";
            array[17] = "ThrownExpBottle";
            array[18] = "ItemFrame";
            array[19] = "WitherSkull";
            array[20] = "PrimedTnt";
            array[21] = "FallingSand";
            array[22] = "FireworksRocketEntity";
            array[23] = "TippedArrow";
            array[24] = "SpectralArrow";
            array[25] = "ShulkerBullet";
            array[26] = "DragonFireball";
            array[30] = "ArmorStand";
            array[41] = "Boat";
            array[42] = "MinecartRideable";
            array[43] = "MinecartChest";
            array[44] = "MinecartFurnace";
            array[45] = "MinecartTNT";
            array[46] = "MinecartHopper";
            array[47] = "MinecartSpawner";
            array[40] = "MinecartCommandBlock";
            array[50] = "Creeper";
            array[51] = "Skeleton";
            array[52] = "Spider";
            array[53] = "Giant";
            array[54] = "Zombie";
            array[55] = "Slime";
            array[56] = "Ghast";
            array[57] = "PigZombie";
            array[58] = "Enderman";
            array[59] = "CaveSpider";
            array[60] = "Silverfish";
            array[61] = "Blaze";
            array[62] = "LavaSlime";
            array[63] = "EnderDragon";
            array[64] = "WitherBoss";
            array[65] = "Bat";
            array[66] = "Witch";
            array[67] = "Endermite";
            array[68] = "Guardian";
            array[69] = "Shulker";
            array[90] = "Pig";
            array[91] = "Sheep";
            array[92] = "Cow";
            array[93] = "Chicken";
            array[94] = "Squid";
            array[95] = "Wolf";
            array[96] = "MushroomCow";
            array[97] = "SnowMan";
            array[98] = "Ozelot";
            array[99] = "VillagerGolem";
            array[100] = "EntityHorse";
            array[101] = "Rabbit";
            array[120] = "Villager";
            array[200] = "EnderCrystal";
        });
    }
}
