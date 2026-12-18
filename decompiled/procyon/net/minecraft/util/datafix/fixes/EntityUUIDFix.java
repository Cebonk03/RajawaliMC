// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import com.mojang.datafixers.Typed;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import org.slf4j.Logger;

public class EntityUUIDFix extends AbstractUUIDFix
{
    private static final Logger LOGGER;
    private static final Set<String> ABSTRACT_HORSES;
    private static final Set<String> TAMEABLE_ANIMALS;
    private static final Set<String> ANIMALS;
    private static final Set<String> MOBS;
    private static final Set<String> LIVING_ENTITIES;
    private static final Set<String> PROJECTILES;
    
    public EntityUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.ENTITY);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("EntityUUIDFixes", this.getInputSchema().getType(super.typeReference), typed -> {
            typed = typed.update((OpticFinder)DSL.remainderFinder(), (Function)EntityUUIDFix::updateEntityUUID);
            EntityUUIDFix.ABSTRACT_HORSES.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final String string = iterator.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string, EntityUUIDFix::updateAnimalOwner);
            }
            EntityUUIDFix.TAMEABLE_ANIMALS.iterator();
            final Iterator iterator2;
            while (iterator2.hasNext()) {
                final String string2 = iterator2.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string2, EntityUUIDFix::updateAnimalOwner);
            }
            EntityUUIDFix.ANIMALS.iterator();
            final Iterator iterator3;
            while (iterator3.hasNext()) {
                final String string3 = iterator3.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string3, EntityUUIDFix::updateAnimal);
            }
            EntityUUIDFix.MOBS.iterator();
            final Iterator iterator4;
            while (iterator4.hasNext()) {
                final String string4 = iterator4.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string4, EntityUUIDFix::updateMob);
            }
            EntityUUIDFix.LIVING_ENTITIES.iterator();
            final Iterator iterator5;
            while (iterator5.hasNext()) {
                final String string5 = iterator5.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string5, EntityUUIDFix::updateLivingEntity);
            }
            EntityUUIDFix.PROJECTILES.iterator();
            final Iterator iterator6;
            while (iterator6.hasNext()) {
                final String string6 = iterator6.next();
                typed = this.updateNamedChoice((Typed<?>)typed, string6, EntityUUIDFix::updateProjectile);
            }
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:bee", EntityUUIDFix::updateHurtBy);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:zombified_piglin", EntityUUIDFix::updateHurtBy);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:fox", EntityUUIDFix::updateFox);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:item", EntityUUIDFix::updateItem);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:shulker_bullet", EntityUUIDFix::updateShulkerBullet);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:area_effect_cloud", EntityUUIDFix::updateAreaEffectCloud);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:zombie_villager", EntityUUIDFix::updateZombieVillager);
            typed = this.updateNamedChoice((Typed<?>)typed, "minecraft:evoker_fangs", EntityUUIDFix::updateEvokerFangs);
            return this.updateNamedChoice((Typed<?>)typed, "minecraft:piglin", EntityUUIDFix::updatePiglin);
        });
    }
    
    private static Dynamic<?> updatePiglin(final Dynamic<?> piglinTag) {
        return piglinTag.update("Brain", dynamic -> dynamic.update("memories", dynamic1 -> dynamic1.update("minecraft:angry_at", dynamic2 -> AbstractUUIDFix.replaceUUIDString(dynamic2, "value", "value").orElseGet(() -> {
            EntityUUIDFix.LOGGER.warn("angry_at has no value.");
            return dynamic2;
        }))));
    }
    
    private static Dynamic<?> updateEvokerFangs(final Dynamic<?> evokerFangsTag) {
        return AbstractUUIDFix.replaceUUIDLeastMost(evokerFangsTag, "OwnerUUID", "Owner").orElse(evokerFangsTag);
    }
    
    private static Dynamic<?> updateZombieVillager(final Dynamic<?> zombieVillagerTag) {
        return AbstractUUIDFix.replaceUUIDLeastMost(zombieVillagerTag, "ConversionPlayer", "ConversionPlayer").orElse(zombieVillagerTag);
    }
    
    private static Dynamic<?> updateAreaEffectCloud(final Dynamic<?> areaEffectCloudTag) {
        return AbstractUUIDFix.replaceUUIDLeastMost(areaEffectCloudTag, "OwnerUUID", "Owner").orElse(areaEffectCloudTag);
    }
    
    private static Dynamic<?> updateShulkerBullet(Dynamic<?> shulkerBulletTag) {
        shulkerBulletTag = AbstractUUIDFix.replaceUUIDMLTag(shulkerBulletTag, "Owner", "Owner").orElse(shulkerBulletTag);
        return AbstractUUIDFix.replaceUUIDMLTag(shulkerBulletTag, "Target", "Target").orElse(shulkerBulletTag);
    }
    
    private static Dynamic<?> updateItem(Dynamic<?> itemTag) {
        itemTag = AbstractUUIDFix.replaceUUIDMLTag(itemTag, "Owner", "Owner").orElse(itemTag);
        return AbstractUUIDFix.replaceUUIDMLTag(itemTag, "Thrower", "Thrower").orElse(itemTag);
    }
    
    private static Dynamic<?> updateFox(final Dynamic<?> foxTag) {
        final Optional<Dynamic<?>> optional = foxTag.get("TrustedUUIDs").result().map(dynamic -> foxTag.createList(dynamic.asStream().map(dynamic1 -> AbstractUUIDFix.createUUIDFromML(dynamic1).orElseGet(() -> {
            EntityUUIDFix.LOGGER.warn("Trusted contained invalid data.");
            return dynamic1;
        }))));
        return DataFixUtils.orElse(optional.map(dynamic -> foxTag.remove("TrustedUUIDs").set("Trusted", dynamic)), foxTag);
    }
    
    private static Dynamic<?> updateHurtBy(final Dynamic<?> tag) {
        return AbstractUUIDFix.replaceUUIDString(tag, "HurtBy", "HurtBy").orElse(tag);
    }
    
    private static Dynamic<?> updateAnimalOwner(final Dynamic<?> ownerTag) {
        final Dynamic<?> dynamic = updateAnimal(ownerTag);
        return AbstractUUIDFix.replaceUUIDString(dynamic, "OwnerUUID", "Owner").orElse(dynamic);
    }
    
    private static Dynamic<?> updateAnimal(final Dynamic<?> animalTag) {
        final Dynamic<?> dynamic = updateMob(animalTag);
        return AbstractUUIDFix.replaceUUIDLeastMost(dynamic, "LoveCause", "LoveCause").orElse(dynamic);
    }
    
    private static Dynamic<?> updateMob(final Dynamic<?> mobTag) {
        return updateLivingEntity(mobTag).update("Leash", dynamic -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic, "UUID", "UUID").orElse(dynamic));
    }
    
    public static Dynamic<?> updateLivingEntity(final Dynamic<?> livingEntityTag) {
        return livingEntityTag.update("Attributes", dynamic -> livingEntityTag.createList(dynamic.asStream().map(dynamic1 -> dynamic1.update("Modifiers", dynamic2 -> dynamic1.createList(dynamic2.asStream().map(dynamic3 -> AbstractUUIDFix.replaceUUIDLeastMost(dynamic3, "UUID", "UUID").orElse(dynamic3)))))));
    }
    
    private static Dynamic<?> updateProjectile(final Dynamic<?> projectileTag) {
        return DataFixUtils.orElse(projectileTag.get("OwnerUUID").result().map(dynamic -> projectileTag.remove("OwnerUUID").set("Owner", dynamic)), projectileTag);
    }
    
    public static Dynamic<?> updateEntityUUID(final Dynamic<?> entityTag) {
        return AbstractUUIDFix.replaceUUIDLeastMost(entityTag, "UUID", "UUID").orElse(entityTag);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ABSTRACT_HORSES = Sets.newHashSet();
        TAMEABLE_ANIMALS = Sets.newHashSet();
        ANIMALS = Sets.newHashSet();
        MOBS = Sets.newHashSet();
        LIVING_ENTITIES = Sets.newHashSet();
        PROJECTILES = Sets.newHashSet();
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:donkey");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:horse");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:llama");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:mule");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:skeleton_horse");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:trader_llama");
        EntityUUIDFix.ABSTRACT_HORSES.add("minecraft:zombie_horse");
        EntityUUIDFix.TAMEABLE_ANIMALS.add("minecraft:cat");
        EntityUUIDFix.TAMEABLE_ANIMALS.add("minecraft:parrot");
        EntityUUIDFix.TAMEABLE_ANIMALS.add("minecraft:wolf");
        EntityUUIDFix.ANIMALS.add("minecraft:bee");
        EntityUUIDFix.ANIMALS.add("minecraft:chicken");
        EntityUUIDFix.ANIMALS.add("minecraft:cow");
        EntityUUIDFix.ANIMALS.add("minecraft:fox");
        EntityUUIDFix.ANIMALS.add("minecraft:mooshroom");
        EntityUUIDFix.ANIMALS.add("minecraft:ocelot");
        EntityUUIDFix.ANIMALS.add("minecraft:panda");
        EntityUUIDFix.ANIMALS.add("minecraft:pig");
        EntityUUIDFix.ANIMALS.add("minecraft:polar_bear");
        EntityUUIDFix.ANIMALS.add("minecraft:rabbit");
        EntityUUIDFix.ANIMALS.add("minecraft:sheep");
        EntityUUIDFix.ANIMALS.add("minecraft:turtle");
        EntityUUIDFix.ANIMALS.add("minecraft:hoglin");
        EntityUUIDFix.MOBS.add("minecraft:bat");
        EntityUUIDFix.MOBS.add("minecraft:blaze");
        EntityUUIDFix.MOBS.add("minecraft:cave_spider");
        EntityUUIDFix.MOBS.add("minecraft:cod");
        EntityUUIDFix.MOBS.add("minecraft:creeper");
        EntityUUIDFix.MOBS.add("minecraft:dolphin");
        EntityUUIDFix.MOBS.add("minecraft:drowned");
        EntityUUIDFix.MOBS.add("minecraft:elder_guardian");
        EntityUUIDFix.MOBS.add("minecraft:ender_dragon");
        EntityUUIDFix.MOBS.add("minecraft:enderman");
        EntityUUIDFix.MOBS.add("minecraft:endermite");
        EntityUUIDFix.MOBS.add("minecraft:evoker");
        EntityUUIDFix.MOBS.add("minecraft:ghast");
        EntityUUIDFix.MOBS.add("minecraft:giant");
        EntityUUIDFix.MOBS.add("minecraft:guardian");
        EntityUUIDFix.MOBS.add("minecraft:husk");
        EntityUUIDFix.MOBS.add("minecraft:illusioner");
        EntityUUIDFix.MOBS.add("minecraft:magma_cube");
        EntityUUIDFix.MOBS.add("minecraft:pufferfish");
        EntityUUIDFix.MOBS.add("minecraft:zombified_piglin");
        EntityUUIDFix.MOBS.add("minecraft:salmon");
        EntityUUIDFix.MOBS.add("minecraft:shulker");
        EntityUUIDFix.MOBS.add("minecraft:silverfish");
        EntityUUIDFix.MOBS.add("minecraft:skeleton");
        EntityUUIDFix.MOBS.add("minecraft:slime");
        EntityUUIDFix.MOBS.add("minecraft:snow_golem");
        EntityUUIDFix.MOBS.add("minecraft:spider");
        EntityUUIDFix.MOBS.add("minecraft:squid");
        EntityUUIDFix.MOBS.add("minecraft:stray");
        EntityUUIDFix.MOBS.add("minecraft:tropical_fish");
        EntityUUIDFix.MOBS.add("minecraft:vex");
        EntityUUIDFix.MOBS.add("minecraft:villager");
        EntityUUIDFix.MOBS.add("minecraft:iron_golem");
        EntityUUIDFix.MOBS.add("minecraft:vindicator");
        EntityUUIDFix.MOBS.add("minecraft:pillager");
        EntityUUIDFix.MOBS.add("minecraft:wandering_trader");
        EntityUUIDFix.MOBS.add("minecraft:witch");
        EntityUUIDFix.MOBS.add("minecraft:wither");
        EntityUUIDFix.MOBS.add("minecraft:wither_skeleton");
        EntityUUIDFix.MOBS.add("minecraft:zombie");
        EntityUUIDFix.MOBS.add("minecraft:zombie_villager");
        EntityUUIDFix.MOBS.add("minecraft:phantom");
        EntityUUIDFix.MOBS.add("minecraft:ravager");
        EntityUUIDFix.MOBS.add("minecraft:piglin");
        EntityUUIDFix.LIVING_ENTITIES.add("minecraft:armor_stand");
        EntityUUIDFix.PROJECTILES.add("minecraft:arrow");
        EntityUUIDFix.PROJECTILES.add("minecraft:dragon_fireball");
        EntityUUIDFix.PROJECTILES.add("minecraft:firework_rocket");
        EntityUUIDFix.PROJECTILES.add("minecraft:fireball");
        EntityUUIDFix.PROJECTILES.add("minecraft:llama_spit");
        EntityUUIDFix.PROJECTILES.add("minecraft:small_fireball");
        EntityUUIDFix.PROJECTILES.add("minecraft:snowball");
        EntityUUIDFix.PROJECTILES.add("minecraft:spectral_arrow");
        EntityUUIDFix.PROJECTILES.add("minecraft:egg");
        EntityUUIDFix.PROJECTILES.add("minecraft:ender_pearl");
        EntityUUIDFix.PROJECTILES.add("minecraft:experience_bottle");
        EntityUUIDFix.PROJECTILES.add("minecraft:potion");
        EntityUUIDFix.PROJECTILES.add("minecraft:trident");
        EntityUUIDFix.PROJECTILES.add("minecraft:wither_skull");
    }
}
