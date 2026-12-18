// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;

public class EntityTypeTagsProvider extends IntrinsicHolderTagsProvider<EntityType<?>>
{
    public EntityTypeTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> provider) {
        super(output, (ResourceKey<? extends Registry<EntityType>>)Registries.ENTITY_TYPE, provider, entityType -> entityType.builtInRegistryHolder().key());
    }
    
    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        this.tag(EntityTypeTags.SKELETONS).add(EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON, EntityType.SKELETON_HORSE, EntityType.BOGGED, EntityType.PARCHED);
        this.tag(EntityTypeTags.ZOMBIES).add(EntityType.ZOMBIE_HORSE, EntityType.CAMEL_HUSK, EntityType.ZOMBIE, EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIFIED_PIGLIN, EntityType.ZOGLIN, EntityType.DROWNED, EntityType.HUSK, EntityType.ZOMBIE_NAUTILUS);
        this.tag(EntityTypeTags.RAIDERS).add(EntityType.EVOKER, EntityType.PILLAGER, EntityType.RAVAGER, EntityType.VINDICATOR, EntityType.ILLUSIONER, EntityType.WITCH);
        ((IntrinsicHolderTagsProvider<EntityType<WitherBoss>>)this).tag((TagKey<EntityType<WitherBoss>>)EntityTypeTags.UNDEAD).addTag((TagKey<EntityType<WitherBoss>>)EntityTypeTags.SKELETONS).addTag((TagKey<EntityType<WitherBoss>>)EntityTypeTags.ZOMBIES).add(EntityType.WITHER).add((EntityType<WitherBoss>)EntityType.PHANTOM);
        this.tag(EntityTypeTags.BURN_IN_DAYLIGHT).add(EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON, EntityType.BOGGED).add(EntityType.ZOMBIE, EntityType.ZOMBIE_HORSE, EntityType.ZOMBIE_VILLAGER, EntityType.DROWNED, EntityType.ZOMBIE_NAUTILUS).add(EntityType.PHANTOM);
        ((IntrinsicHolderTagsProvider<EntityType<Bee>>)this).tag((TagKey<EntityType<Bee>>)EntityTypeTags.BEEHIVE_INHABITORS).add(EntityType.BEE);
        this.tag(EntityTypeTags.ARROWS).add(EntityType.ARROW, EntityType.SPECTRAL_ARROW);
        ((IntrinsicHolderTagsProvider<EntityType<FireworkRocketEntity>>)this).tag((TagKey<EntityType<FireworkRocketEntity>>)EntityTypeTags.IMPACT_PROJECTILES).addTag((TagKey<EntityType<FireworkRocketEntity>>)EntityTypeTags.ARROWS).add(EntityType.FIREWORK_ROCKET).add(EntityType.SNOWBALL, EntityType.FIREBALL, EntityType.SMALL_FIREBALL, EntityType.EGG, EntityType.TRIDENT, EntityType.DRAGON_FIREBALL, EntityType.WITHER_SKULL, EntityType.WIND_CHARGE, EntityType.BREEZE_WIND_CHARGE);
        this.tag(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS).add(EntityType.RABBIT, EntityType.ENDERMITE, EntityType.SILVERFISH, EntityType.FOX);
        this.tag(EntityTypeTags.AXOLOTL_HUNT_TARGETS).add(EntityType.TROPICAL_FISH, EntityType.PUFFERFISH, EntityType.SALMON, EntityType.COD, EntityType.SQUID, EntityType.GLOW_SQUID, EntityType.TADPOLE);
        this.tag(EntityTypeTags.AXOLOTL_ALWAYS_HOSTILES).add(EntityType.DROWNED, EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN);
        this.tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES).add(EntityType.STRAY, EntityType.POLAR_BEAR, EntityType.SNOW_GOLEM, EntityType.WITHER);
        this.tag(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES).add(EntityType.STRIDER, EntityType.BLAZE, EntityType.MAGMA_CUBE);
        this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).addTag(EntityTypeTags.UNDEAD).add(EntityType.AXOLOTL, EntityType.FROG, EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN, EntityType.TURTLE, EntityType.GLOW_SQUID, EntityType.COD, EntityType.PUFFERFISH, EntityType.SALMON, EntityType.SQUID, EntityType.TROPICAL_FISH, EntityType.TADPOLE, EntityType.ARMOR_STAND, EntityType.COPPER_GOLEM, EntityType.NAUTILUS);
        this.tag(EntityTypeTags.FROG_FOOD).add(EntityType.SLIME, EntityType.MAGMA_CUBE);
        this.tag(EntityTypeTags.FALL_DAMAGE_IMMUNE).add(EntityType.COPPER_GOLEM, EntityType.IRON_GOLEM, EntityType.SNOW_GOLEM, EntityType.SHULKER, EntityType.ALLAY, EntityType.BAT, EntityType.BEE, EntityType.BLAZE, EntityType.CAT, EntityType.CHICKEN, EntityType.GHAST, EntityType.HAPPY_GHAST, EntityType.PHANTOM, EntityType.MAGMA_CUBE, EntityType.OCELOT, EntityType.PARROT, EntityType.WITHER, EntityType.BREEZE);
        this.tag(EntityTypeTags.DISMOUNTS_UNDERWATER).add(EntityType.CAMEL, EntityType.CHICKEN, EntityType.DONKEY, EntityType.HAPPY_GHAST, EntityType.HORSE, EntityType.LLAMA, EntityType.MULE, EntityType.PIG, EntityType.RAVAGER, EntityType.SPIDER, EntityType.STRIDER, EntityType.TRADER_LLAMA, EntityType.ZOMBIE_HORSE);
        this.tag(EntityTypeTags.NON_CONTROLLING_RIDER).add(EntityType.SLIME, EntityType.MAGMA_CUBE);
        ((IntrinsicHolderTagsProvider<EntityType<Evoker>>)this).tag((TagKey<EntityType<Evoker>>)EntityTypeTags.ILLAGER).add(EntityType.EVOKER).add((EntityType<Evoker>)EntityType.ILLUSIONER).add((EntityType<Evoker>)EntityType.PILLAGER).add((EntityType<Evoker>)EntityType.VINDICATOR);
        ((IntrinsicHolderTagsProvider<EntityType<Turtle>>)this).tag((TagKey<EntityType<Turtle>>)EntityTypeTags.AQUATIC).add(EntityType.TURTLE).add((EntityType<Turtle>)EntityType.AXOLOTL).add((EntityType<Turtle>)EntityType.GUARDIAN).add((EntityType<Turtle>)EntityType.ELDER_GUARDIAN).add((EntityType<Turtle>)EntityType.COD).add((EntityType<Turtle>)EntityType.PUFFERFISH).add((EntityType<Turtle>)EntityType.SALMON).add((EntityType<Turtle>)EntityType.TROPICAL_FISH).add((EntityType<Turtle>)EntityType.DOLPHIN).add((EntityType<Turtle>)EntityType.SQUID).add((EntityType<Turtle>)EntityType.GLOW_SQUID).add((EntityType<Turtle>)EntityType.TADPOLE).add((EntityType<Turtle>)EntityType.NAUTILUS).add((EntityType<Turtle>)EntityType.ZOMBIE_NAUTILUS);
        ((IntrinsicHolderTagsProvider<EntityType<Bee>>)this).tag((TagKey<EntityType<Bee>>)EntityTypeTags.ARTHROPOD).add(EntityType.BEE).add((EntityType<Bee>)EntityType.ENDERMITE).add((EntityType<Bee>)EntityType.SILVERFISH).add((EntityType<Bee>)EntityType.SPIDER).add((EntityType<Bee>)EntityType.CAVE_SPIDER);
        this.tag(EntityTypeTags.IGNORES_POISON_AND_REGEN).addTag(EntityTypeTags.UNDEAD);
        this.tag(EntityTypeTags.INVERTED_HEALING_AND_HARM).addTag(EntityTypeTags.UNDEAD);
        this.tag(EntityTypeTags.WITHER_FRIENDS).addTag(EntityTypeTags.UNDEAD);
        this.tag(EntityTypeTags.ILLAGER_FRIENDS).addTag(EntityTypeTags.ILLAGER);
        ((IntrinsicHolderTagsProvider<EntityType<Turtle>>)this).tag((TagKey<EntityType<Turtle>>)EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH).add(EntityType.TURTLE).add((EntityType<Turtle>)EntityType.GUARDIAN).add((EntityType<Turtle>)EntityType.ELDER_GUARDIAN).add((EntityType<Turtle>)EntityType.COD).add((EntityType<Turtle>)EntityType.PUFFERFISH).add((EntityType<Turtle>)EntityType.SALMON).add((EntityType<Turtle>)EntityType.TROPICAL_FISH).add((EntityType<Turtle>)EntityType.DOLPHIN).add((EntityType<Turtle>)EntityType.SQUID).add((EntityType<Turtle>)EntityType.GLOW_SQUID).add((EntityType<Turtle>)EntityType.TADPOLE).add((EntityType<Turtle>)EntityType.NAUTILUS).add((EntityType<Turtle>)EntityType.ZOMBIE_NAUTILUS);
        this.tag(EntityTypeTags.SENSITIVE_TO_IMPALING).addTag(EntityTypeTags.AQUATIC);
        this.tag(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS).addTag(EntityTypeTags.ARTHROPOD);
        this.tag(EntityTypeTags.SENSITIVE_TO_SMITE).addTag(EntityTypeTags.UNDEAD);
        this.tag(EntityTypeTags.REDIRECTABLE_PROJECTILE).add(EntityType.FIREBALL, EntityType.WIND_CHARGE, EntityType.BREEZE_WIND_CHARGE);
        ((IntrinsicHolderTagsProvider<EntityType<Breeze>>)this).tag((TagKey<EntityType<Breeze>>)EntityTypeTags.DEFLECTS_PROJECTILES).add(EntityType.BREEZE);
        ((IntrinsicHolderTagsProvider<EntityType<Breeze>>)this).tag((TagKey<EntityType<Breeze>>)EntityTypeTags.CAN_TURN_IN_BOATS).add(EntityType.BREEZE);
        this.tag(EntityTypeTags.NO_ANGER_FROM_WIND_CHARGE).add(EntityType.BREEZE, EntityType.SKELETON, EntityType.BOGGED, EntityType.STRAY, EntityType.ZOMBIE, EntityType.HUSK, EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.SLIME);
        ((IntrinsicHolderTagsProvider<EntityType<Silverfish>>)this).tag((TagKey<EntityType<Silverfish>>)EntityTypeTags.IMMUNE_TO_INFESTED).add(EntityType.SILVERFISH);
        ((IntrinsicHolderTagsProvider<EntityType<Slime>>)this).tag((TagKey<EntityType<Slime>>)EntityTypeTags.IMMUNE_TO_OOZING).add(EntityType.SLIME);
        this.tag(EntityTypeTags.BOAT).add(EntityType.OAK_BOAT, EntityType.SPRUCE_BOAT, EntityType.BIRCH_BOAT, EntityType.JUNGLE_BOAT, EntityType.ACACIA_BOAT, EntityType.CHERRY_BOAT, EntityType.DARK_OAK_BOAT, EntityType.PALE_OAK_BOAT, EntityType.MANGROVE_BOAT, EntityType.BAMBOO_RAFT);
        this.tag(EntityTypeTags.CAN_EQUIP_SADDLE).add(EntityType.HORSE, EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE, EntityType.DONKEY, EntityType.MULE, EntityType.PIG, EntityType.STRIDER, EntityType.CAMEL, EntityType.CAMEL_HUSK, EntityType.NAUTILUS, EntityType.ZOMBIE_NAUTILUS);
        ((IntrinsicHolderTagsProvider<EntityType<HappyGhast>>)this).tag((TagKey<EntityType<HappyGhast>>)EntityTypeTags.CAN_EQUIP_HARNESS).add(EntityType.HAPPY_GHAST);
        ((IntrinsicHolderTagsProvider<EntityType<Horse>>)this).tag((TagKey<EntityType<Horse>>)EntityTypeTags.CAN_WEAR_HORSE_ARMOR).add(EntityType.HORSE).add((EntityType<Horse>)EntityType.ZOMBIE_HORSE);
        this.tag(EntityTypeTags.CAN_WEAR_NAUTILUS_ARMOR).add(EntityType.NAUTILUS, EntityType.ZOMBIE_NAUTILUS);
        this.tag(EntityTypeTags.FOLLOWABLE_FRIENDLY_MOBS).add(EntityType.ARMADILLO, EntityType.BEE, EntityType.CAMEL, EntityType.CAT, EntityType.CHICKEN, EntityType.COW, EntityType.DONKEY, EntityType.FOX, EntityType.GOAT, EntityType.HAPPY_GHAST, EntityType.HORSE, EntityType.SKELETON_HORSE, EntityType.LLAMA, EntityType.MULE, EntityType.OCELOT, EntityType.PANDA, EntityType.PARROT, EntityType.PIG, EntityType.POLAR_BEAR, EntityType.RABBIT, EntityType.SHEEP, EntityType.SNIFFER, EntityType.STRIDER, EntityType.VILLAGER, EntityType.WOLF);
        ((IntrinsicHolderTagsProvider<EntityType<Player>>)this).tag((TagKey<EntityType<Player>>)EntityTypeTags.CANNOT_BE_PUSHED_ONTO_BOATS).add(EntityType.PLAYER).add((EntityType<Player>)EntityType.ELDER_GUARDIAN).add((EntityType<Player>)EntityType.COD).add((EntityType<Player>)EntityType.PUFFERFISH).add((EntityType<Player>)EntityType.SALMON).add((EntityType<Player>)EntityType.TROPICAL_FISH).add((EntityType<Player>)EntityType.DOLPHIN).add((EntityType<Player>)EntityType.SQUID).add((EntityType<Player>)EntityType.GLOW_SQUID).add((EntityType<Player>)EntityType.TADPOLE).add((EntityType<Player>)EntityType.CREAKING).add((EntityType<Player>)EntityType.NAUTILUS).add((EntityType<Player>)EntityType.ZOMBIE_NAUTILUS);
        ((IntrinsicHolderTagsProvider<EntityType<CopperGolem>>)this).tag((TagKey<EntityType<CopperGolem>>)EntityTypeTags.ACCEPTS_IRON_GOLEM_GIFT).add(EntityType.COPPER_GOLEM);
        ((IntrinsicHolderTagsProvider<EntityType<Villager>>)this).tag((TagKey<EntityType<Villager>>)EntityTypeTags.CANDIDATE_FOR_IRON_GOLEM_GIFT).add(EntityType.VILLAGER).addTag((TagKey<EntityType<Villager>>)EntityTypeTags.ACCEPTS_IRON_GOLEM_GIFT);
        ((IntrinsicHolderTagsProvider<EntityType<Pufferfish>>)this).tag((TagKey<EntityType<Pufferfish>>)EntityTypeTags.NAUTILUS_HOSTILES).add(EntityType.PUFFERFISH);
        this.tag(EntityTypeTags.CAN_FLOAT_WHILE_RIDDEN).add(EntityType.HORSE, EntityType.ZOMBIE_HORSE, EntityType.MULE, EntityType.DONKEY, EntityType.CAMEL, EntityType.CAMEL_HUSK);
    }
}
