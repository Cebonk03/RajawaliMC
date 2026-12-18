// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.villager;

import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;

record VillagerProfession(Component name, Predicate<Holder<PoiType>> heldJobSite, Predicate<Holder<PoiType>> acquirableJobSite, Item[] requestedItems, Block secondaryPoi, SoundEvent workSound) {
    public static final Predicate<Holder<PoiType>> ALL_ACQUIRABLE_JOBS;
    public static final ResourceKey<VillagerProfession> NONE;
    public static final ResourceKey<VillagerProfession> ARMORER;
    public static final ResourceKey<VillagerProfession> BUTCHER;
    public static final ResourceKey<VillagerProfession> CARTOGRAPHER;
    public static final ResourceKey<VillagerProfession> CLERIC;
    public static final ResourceKey<VillagerProfession> FARMER;
    public static final ResourceKey<VillagerProfession> FISHERMAN;
    public static final ResourceKey<VillagerProfession> FLETCHER;
    public static final ResourceKey<VillagerProfession> LEATHERWORKER;
    public static final ResourceKey<VillagerProfession> LIBRARIAN;
    public static final ResourceKey<VillagerProfession> MASON;
    public static final ResourceKey<VillagerProfession> NITWIT;
    public static final ResourceKey<VillagerProfession> SHEPHERD;
    public static final ResourceKey<VillagerProfession> TOOLSMITH;
    public static final ResourceKey<VillagerProfession> WEAPONSMITH;
    
    private static ResourceKey<VillagerProfession> createKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<VillagerProfession>>)Registries.VILLAGER_PROFESSION, Identifier.withDefaultNamespace(name));
    }
    
    private static VillagerProfession register(final Registry<VillagerProfession> registry, final ResourceKey<VillagerProfession> name, final ResourceKey<PoiType> poiType, final SoundEvent workSound) {
        return register(registry, name, holder -> holder.is(poiType), holder -> holder.is(poiType), workSound);
    }
    
    private static VillagerProfession register(final Registry<VillagerProfession> registry, final ResourceKey<VillagerProfession> name, final Predicate<Holder<PoiType>> heldJobSite, final Predicate<Holder<PoiType>> acquirableJobSite, final SoundEvent workSound) {
        return register(registry, name, heldJobSite, acquirableJobSite, null, null, workSound);
    }
    
    private static VillagerProfession register(final Registry<VillagerProfession> registry, final ResourceKey<VillagerProfession> name, final ResourceKey<PoiType> jobSite, final Item[] requestedItems, final Block secondaryPoi, final SoundEvent workSound) {
        return register(registry, name, holder -> holder.is(jobSite), holder -> holder.is(jobSite), requestedItems, secondaryPoi, workSound);
    }
    
    private static VillagerProfession register(final Registry<VillagerProfession> registry, final ResourceKey<VillagerProfession> name, final Predicate<Holder<PoiType>> heldJobSite, final Predicate<Holder<PoiType>> acquirableJobSite, final Item[] requestedItems, final Block secondaryPoi, final SoundEvent workSound) {
        return Registry.register(registry, name, new VillagerProfession(Component.translatable("entity." + name.identifier().getNamespace() + ".villager." + name.identifier().getPath()), heldJobSite, acquirableJobSite, requestedItems, secondaryPoi, workSound));
    }
    
    public static VillagerProfession bootstrap(final Registry<VillagerProfession> registry) {
        register(registry, VillagerProfession.NONE, PoiType.NONE, VillagerProfession.ALL_ACQUIRABLE_JOBS, null);
        register(registry, VillagerProfession.ARMORER, PoiTypes.ARMORER, SoundEvents.VILLAGER_WORK_ARMORER);
        register(registry, VillagerProfession.BUTCHER, PoiTypes.BUTCHER, SoundEvents.VILLAGER_WORK_BUTCHER);
        register(registry, VillagerProfession.CARTOGRAPHER, PoiTypes.CARTOGRAPHER, SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
        register(registry, VillagerProfession.CLERIC, PoiTypes.CLERIC, SoundEvents.VILLAGER_WORK_CLERIC);
        register(registry, VillagerProfession.FARMER, PoiTypes.FARMER, new Item[] { Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.BONE_MEAL }, Blocks.FARMLAND, SoundEvents.VILLAGER_WORK_FARMER);
        register(registry, VillagerProfession.FISHERMAN, PoiTypes.FISHERMAN, SoundEvents.VILLAGER_WORK_FISHERMAN);
        register(registry, VillagerProfession.FLETCHER, PoiTypes.FLETCHER, SoundEvents.VILLAGER_WORK_FLETCHER);
        register(registry, VillagerProfession.LEATHERWORKER, PoiTypes.LEATHERWORKER, SoundEvents.VILLAGER_WORK_LEATHERWORKER);
        register(registry, VillagerProfession.LIBRARIAN, PoiTypes.LIBRARIAN, SoundEvents.VILLAGER_WORK_LIBRARIAN);
        register(registry, VillagerProfession.MASON, PoiTypes.MASON, SoundEvents.VILLAGER_WORK_MASON);
        register(registry, VillagerProfession.NITWIT, PoiType.NONE, PoiType.NONE, null);
        register(registry, VillagerProfession.SHEPHERD, PoiTypes.SHEPHERD, SoundEvents.VILLAGER_WORK_SHEPHERD);
        register(registry, VillagerProfession.TOOLSMITH, PoiTypes.TOOLSMITH, SoundEvents.VILLAGER_WORK_TOOLSMITH);
        return register(registry, VillagerProfession.WEAPONSMITH, PoiTypes.WEAPONSMITH, SoundEvents.VILLAGER_WORK_WEAPONSMITH);
    }
    
    static {
        ALL_ACQUIRABLE_JOBS = (holder -> holder.is(PoiTypeTags.ACQUIRABLE_JOB_SITE));
        NONE = createKey("none");
        ARMORER = createKey("armorer");
        BUTCHER = createKey("butcher");
        CARTOGRAPHER = createKey("cartographer");
        CLERIC = createKey("cleric");
        FARMER = createKey("farmer");
        FISHERMAN = createKey("fisherman");
        FLETCHER = createKey("fletcher");
        LEATHERWORKER = createKey("leatherworker");
        LIBRARIAN = createKey("librarian");
        MASON = createKey("mason");
        NITWIT = createKey("nitwit");
        SHEPHERD = createKey("shepherd");
        TOOLSMITH = createKey("toolsmith");
        WEAPONSMITH = createKey("weaponsmith");
    }
}
