// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookValueTypeEnforceNamespaced;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookEnforceNamespacedID;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.walkers.tile_entity.DataWalkerTileEntities;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import java.util.Objects;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.block_name.DataWalkerBlockNames;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V705
{
    public static final int VERSION = 705;
    private static final Map<String, String> ENTITY_ID_UPDATE;
    
    private static void registerThrowableProjectile(final String id) {
        MCTypeRegistry.ENTITY.addWalker(705, id, new DataWalkerBlockNames(new String[] { "inTile" }));
    }
    
    public static void register() {
        final int version = 705;
        final Map<String, String> entity_ID_UPDATE = V705.ENTITY_ID_UPDATE;
        Objects.requireNonNull(entity_ID_UPDATE);
        ConverterAbstractEntityRename.register(version, (Function<String, String>)entity_ID_UPDATE::get);
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:area_effect_cloud", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.PARTICLE, new String[] { "Particle" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:arrow", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:chest_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:chest_minecart", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:commandblock_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:commandblock_minecart", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "LastOutput" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:donkey", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:donkey", new DataWalkerItems(new String[] { "SaddleItem" }));
        registerThrowableProjectile("minecraft:egg");
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:enderman", new DataWalkerBlockNames(new String[] { "carried" }));
        registerThrowableProjectile("minecraft:ender_pearl");
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:falling_block", new DataWalkerBlockNames(new String[] { "Block" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:falling_block", new DataWalkerTileEntities(new String[] { "TileEntityData" }));
        registerThrowableProjectile("minecraft:fireball");
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:fireworks_rocket", new DataWalkerItems(new String[] { "FireworksItem" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:furnace_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:hopper_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:hopper_minecart", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:horse", new DataWalkerItems(new String[] { "ArmorItem", "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:item", new DataWalkerItems(new String[] { "Item" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:item_frame", new DataWalkerItems(new String[] { "Item" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:mule", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:mule", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:potion", new DataWalkerItems(new String[] { "Potion" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:potion", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:skeleton_horse", new DataWalkerItems(new String[] { "SaddleItem" }));
        registerThrowableProjectile("minecraft:small_fireball");
        registerThrowableProjectile("minecraft:snowball");
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:spawner_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:spawner_minecart", (data, fromVersion, toVersion) -> MCTypeRegistry.UNTAGGED_SPAWNER.convert(data, fromVersion, toVersion));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:spectral_arrow", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:tnt_minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:villager", (data, fromVersion, toVersion) -> {
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, data, "Inventory", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.VILLAGER_TRADE, data.getMap("Offers"), "Recipes", fromVersion, toVersion);
            return null;
        });
        registerThrowableProjectile("minecraft:wither_skull");
        registerThrowableProjectile("minecraft:xp_bottle");
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:zombie_horse", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:zombie_villager", (data, fromVersion, toVersion) -> {
            WalkerUtils.convertList(MCTypeRegistry.VILLAGER_TRADE, data.getMap("Offers"), "Recipes", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:llama", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(705, "minecraft:llama", new DataWalkerItems(new String[] { "SaddleItem", "DecorItem" }));
        MCTypeRegistry.ENTITY.addStructureHook(705, new DataHookEnforceNamespacedID());
        MCTypeRegistry.ENTITY_NAME.addStructureHook(705, new DataHookValueTypeEnforceNamespaced());
    }
    
    private V705() {
    }
    
    static {
        (ENTITY_ID_UPDATE = new HashMap<String, String>()).put("AreaEffectCloud", "minecraft:area_effect_cloud");
        V705.ENTITY_ID_UPDATE.put("ArmorStand", "minecraft:armor_stand");
        V705.ENTITY_ID_UPDATE.put("Arrow", "minecraft:arrow");
        V705.ENTITY_ID_UPDATE.put("Bat", "minecraft:bat");
        V705.ENTITY_ID_UPDATE.put("Blaze", "minecraft:blaze");
        V705.ENTITY_ID_UPDATE.put("Boat", "minecraft:boat");
        V705.ENTITY_ID_UPDATE.put("CaveSpider", "minecraft:cave_spider");
        V705.ENTITY_ID_UPDATE.put("Chicken", "minecraft:chicken");
        V705.ENTITY_ID_UPDATE.put("Cow", "minecraft:cow");
        V705.ENTITY_ID_UPDATE.put("Creeper", "minecraft:creeper");
        V705.ENTITY_ID_UPDATE.put("Donkey", "minecraft:donkey");
        V705.ENTITY_ID_UPDATE.put("DragonFireball", "minecraft:dragon_fireball");
        V705.ENTITY_ID_UPDATE.put("ElderGuardian", "minecraft:elder_guardian");
        V705.ENTITY_ID_UPDATE.put("EnderCrystal", "minecraft:ender_crystal");
        V705.ENTITY_ID_UPDATE.put("EnderDragon", "minecraft:ender_dragon");
        V705.ENTITY_ID_UPDATE.put("Enderman", "minecraft:enderman");
        V705.ENTITY_ID_UPDATE.put("Endermite", "minecraft:endermite");
        V705.ENTITY_ID_UPDATE.put("EyeOfEnderSignal", "minecraft:eye_of_ender_signal");
        V705.ENTITY_ID_UPDATE.put("FallingSand", "minecraft:falling_block");
        V705.ENTITY_ID_UPDATE.put("Fireball", "minecraft:fireball");
        V705.ENTITY_ID_UPDATE.put("FireworksRocketEntity", "minecraft:fireworks_rocket");
        V705.ENTITY_ID_UPDATE.put("Ghast", "minecraft:ghast");
        V705.ENTITY_ID_UPDATE.put("Giant", "minecraft:giant");
        V705.ENTITY_ID_UPDATE.put("Guardian", "minecraft:guardian");
        V705.ENTITY_ID_UPDATE.put("Horse", "minecraft:horse");
        V705.ENTITY_ID_UPDATE.put("Husk", "minecraft:husk");
        V705.ENTITY_ID_UPDATE.put("Item", "minecraft:item");
        V705.ENTITY_ID_UPDATE.put("ItemFrame", "minecraft:item_frame");
        V705.ENTITY_ID_UPDATE.put("LavaSlime", "minecraft:magma_cube");
        V705.ENTITY_ID_UPDATE.put("LeashKnot", "minecraft:leash_knot");
        V705.ENTITY_ID_UPDATE.put("MinecartChest", "minecraft:chest_minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartCommandBlock", "minecraft:commandblock_minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartFurnace", "minecraft:furnace_minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartHopper", "minecraft:hopper_minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartRideable", "minecraft:minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartSpawner", "minecraft:spawner_minecart");
        V705.ENTITY_ID_UPDATE.put("MinecartTNT", "minecraft:tnt_minecart");
        V705.ENTITY_ID_UPDATE.put("Mule", "minecraft:mule");
        V705.ENTITY_ID_UPDATE.put("MushroomCow", "minecraft:mooshroom");
        V705.ENTITY_ID_UPDATE.put("Ozelot", "minecraft:ocelot");
        V705.ENTITY_ID_UPDATE.put("Painting", "minecraft:painting");
        V705.ENTITY_ID_UPDATE.put("Pig", "minecraft:pig");
        V705.ENTITY_ID_UPDATE.put("PigZombie", "minecraft:zombie_pigman");
        V705.ENTITY_ID_UPDATE.put("PolarBear", "minecraft:polar_bear");
        V705.ENTITY_ID_UPDATE.put("PrimedTnt", "minecraft:tnt");
        V705.ENTITY_ID_UPDATE.put("Rabbit", "minecraft:rabbit");
        V705.ENTITY_ID_UPDATE.put("Sheep", "minecraft:sheep");
        V705.ENTITY_ID_UPDATE.put("Shulker", "minecraft:shulker");
        V705.ENTITY_ID_UPDATE.put("ShulkerBullet", "minecraft:shulker_bullet");
        V705.ENTITY_ID_UPDATE.put("Silverfish", "minecraft:silverfish");
        V705.ENTITY_ID_UPDATE.put("Skeleton", "minecraft:skeleton");
        V705.ENTITY_ID_UPDATE.put("SkeletonHorse", "minecraft:skeleton_horse");
        V705.ENTITY_ID_UPDATE.put("Slime", "minecraft:slime");
        V705.ENTITY_ID_UPDATE.put("SmallFireball", "minecraft:small_fireball");
        V705.ENTITY_ID_UPDATE.put("SnowMan", "minecraft:snowman");
        V705.ENTITY_ID_UPDATE.put("Snowball", "minecraft:snowball");
        V705.ENTITY_ID_UPDATE.put("SpectralArrow", "minecraft:spectral_arrow");
        V705.ENTITY_ID_UPDATE.put("Spider", "minecraft:spider");
        V705.ENTITY_ID_UPDATE.put("Squid", "minecraft:squid");
        V705.ENTITY_ID_UPDATE.put("Stray", "minecraft:stray");
        V705.ENTITY_ID_UPDATE.put("ThrownEgg", "minecraft:egg");
        V705.ENTITY_ID_UPDATE.put("ThrownEnderpearl", "minecraft:ender_pearl");
        V705.ENTITY_ID_UPDATE.put("ThrownExpBottle", "minecraft:xp_bottle");
        V705.ENTITY_ID_UPDATE.put("ThrownPotion", "minecraft:potion");
        V705.ENTITY_ID_UPDATE.put("Villager", "minecraft:villager");
        V705.ENTITY_ID_UPDATE.put("VillagerGolem", "minecraft:villager_golem");
        V705.ENTITY_ID_UPDATE.put("Witch", "minecraft:witch");
        V705.ENTITY_ID_UPDATE.put("WitherBoss", "minecraft:wither");
        V705.ENTITY_ID_UPDATE.put("WitherSkeleton", "minecraft:wither_skeleton");
        V705.ENTITY_ID_UPDATE.put("WitherSkull", "minecraft:wither_skull");
        V705.ENTITY_ID_UPDATE.put("Wolf", "minecraft:wolf");
        V705.ENTITY_ID_UPDATE.put("XPOrb", "minecraft:xp_orb");
        V705.ENTITY_ID_UPDATE.put("Zombie", "minecraft:zombie");
        V705.ENTITY_ID_UPDATE.put("ZombieHorse", "minecraft:zombie_horse");
        V705.ENTITY_ID_UPDATE.put("ZombieVillager", "minecraft:zombie_villager");
    }
}
