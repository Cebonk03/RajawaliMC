// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.BannerItem;
import org.bukkit.inventory.ItemType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.bukkit.inventory.meta.OminousBottleMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.AxolotlBucketMeta;
import org.bukkit.inventory.meta.TropicalFishBucketMeta;
import org.bukkit.inventory.meta.ShieldMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.KnowledgeBookMeta;
import com.destroystokyo.paper.inventory.meta.ArmorStandMeta;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.ColorableArmorMeta;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class CraftItemMetas
{
    private static final ItemMetaData<ItemMeta> EMPTY_META_DATA;
    private static final ItemMetaData<ItemMeta> ITEM_META_DATA;
    private static final ItemMetaData<BookMeta> SIGNED_BOOK_META_DATA;
    private static final ItemMetaData<BookMeta> WRITABLE_BOOK_META_DATA;
    private static final ItemMetaData<SkullMeta> SKULL_META_DATA;
    private static final ItemMetaData<ArmorMeta> ARMOR_META_DATA;
    private static final ItemMetaData<ColorableArmorMeta> COLORABLE_ARMOR_META_DATA;
    private static final ItemMetaData<LeatherArmorMeta> LEATHER_ARMOR_META_DATA;
    private static final ItemMetaData<PotionMeta> POTION_META_DATA;
    private static final ItemMetaData<MapMeta> MAP_META_DATA;
    private static final ItemMetaData<FireworkMeta> FIREWORK_META_DATA;
    private static final ItemMetaData<FireworkEffectMeta> CHARGE_META_DATA;
    private static final ItemMetaData<EnchantmentStorageMeta> ENCHANTED_BOOK_META_DATA;
    private static final ItemMetaData<BannerMeta> BANNER_META_DATA;
    private static final ItemMetaData<SpawnEggMeta> SPAWN_EGG_META_DATA;
    private static final ItemMetaData<ArmorStandMeta> ARMOR_STAND_META_DATA;
    private static final ItemMetaData<KnowledgeBookMeta> KNOWLEDGE_BOOK_META_DATA;
    private static final ItemMetaData<BlockStateMeta> BLOCK_STATE_META_DATA;
    private static final ItemMetaData<ShieldMeta> SHIELD_META_DATA;
    private static final ItemMetaData<TropicalFishBucketMeta> TROPICAL_FISH_BUCKET_META_DATA;
    private static final ItemMetaData<AxolotlBucketMeta> AXOLOTL_BUCKET_META_DATA;
    private static final ItemMetaData<CrossbowMeta> CROSSBOW_META_DATA;
    private static final ItemMetaData<SuspiciousStewMeta> SUSPICIOUS_STEW_META_DATA;
    private static final ItemMetaData<ItemMeta> ENTITY_TAG_META_DATA;
    private static final ItemMetaData<CompassMeta> COMPASS_META_DATA;
    private static final ItemMetaData<BundleMeta> BUNDLE_META_DATA;
    private static final ItemMetaData<MusicInstrumentMeta> MUSIC_INSTRUMENT_META_DATA;
    private static final ItemMetaData<OminousBottleMeta> OMINOUS_BOTTLE_META_DATA;
    
    public static <I extends ItemMeta> ItemMetaData<I> getItemMetaData(final CraftItemType<?> itemType) {
        final Item itemHandle = itemType.getHandle();
        Block block;
        if (itemHandle instanceof final BlockItem itemBlock) {
            block = itemBlock.getBlock();
        }
        else {
            block = null;
        }
        final Block blockHandle = block;
        if (itemType == ItemType.AIR) {
            return asType(CraftItemMetas.EMPTY_META_DATA);
        }
        if (itemType == ItemType.WRITTEN_BOOK) {
            return asType(CraftItemMetas.SIGNED_BOOK_META_DATA);
        }
        if (itemType == ItemType.WRITABLE_BOOK) {
            return asType(CraftItemMetas.WRITABLE_BOOK_META_DATA);
        }
        if (itemType == ItemType.CREEPER_HEAD || itemType == ItemType.DRAGON_HEAD || itemType == ItemType.PIGLIN_HEAD || itemType == ItemType.PLAYER_HEAD || itemType == ItemType.SKELETON_SKULL || itemType == ItemType.WITHER_SKELETON_SKULL || itemType == ItemType.ZOMBIE_HEAD) {
            return asType(CraftItemMetas.SKULL_META_DATA);
        }
        if (itemType == ItemType.CHAINMAIL_HELMET || itemType == ItemType.CHAINMAIL_CHESTPLATE || itemType == ItemType.CHAINMAIL_LEGGINGS || itemType == ItemType.CHAINMAIL_BOOTS || itemType == ItemType.DIAMOND_HELMET || itemType == ItemType.DIAMOND_CHESTPLATE || itemType == ItemType.DIAMOND_LEGGINGS || itemType == ItemType.DIAMOND_BOOTS || itemType == ItemType.GOLDEN_HELMET || itemType == ItemType.GOLDEN_CHESTPLATE || itemType == ItemType.GOLDEN_LEGGINGS || itemType == ItemType.GOLDEN_BOOTS || itemType == ItemType.IRON_HELMET || itemType == ItemType.IRON_CHESTPLATE || itemType == ItemType.IRON_LEGGINGS || itemType == ItemType.IRON_BOOTS || itemType == ItemType.NETHERITE_HELMET || itemType == ItemType.NETHERITE_CHESTPLATE || itemType == ItemType.NETHERITE_LEGGINGS || itemType == ItemType.NETHERITE_BOOTS || itemType == ItemType.COPPER_HELMET || itemType == ItemType.COPPER_CHESTPLATE || itemType == ItemType.COPPER_LEGGINGS || itemType == ItemType.COPPER_BOOTS || itemType == ItemType.TURTLE_HELMET) {
            return asType(CraftItemMetas.ARMOR_META_DATA);
        }
        if (itemType == ItemType.LEATHER_HELMET || itemType == ItemType.LEATHER_CHESTPLATE || itemType == ItemType.LEATHER_LEGGINGS || itemType == ItemType.LEATHER_BOOTS || itemType == ItemType.WOLF_ARMOR) {
            return asType(CraftItemMetas.COLORABLE_ARMOR_META_DATA);
        }
        if (itemType == ItemType.LEATHER_HORSE_ARMOR) {
            return asType(CraftItemMetas.LEATHER_ARMOR_META_DATA);
        }
        if (itemType == ItemType.POTION || itemType == ItemType.SPLASH_POTION || itemType == ItemType.LINGERING_POTION || itemType == ItemType.TIPPED_ARROW) {
            return asType(CraftItemMetas.POTION_META_DATA);
        }
        if (itemType == ItemType.FILLED_MAP) {
            return asType(CraftItemMetas.MAP_META_DATA);
        }
        if (itemType == ItemType.FIREWORK_ROCKET) {
            return asType(CraftItemMetas.FIREWORK_META_DATA);
        }
        if (itemType == ItemType.FIREWORK_STAR) {
            return asType(CraftItemMetas.CHARGE_META_DATA);
        }
        if (itemType == ItemType.ENCHANTED_BOOK) {
            return asType(CraftItemMetas.ENCHANTED_BOOK_META_DATA);
        }
        if (itemHandle instanceof BannerItem) {
            return asType(CraftItemMetas.BANNER_META_DATA);
        }
        if (itemHandle instanceof SpawnEggItem) {
            return asType(CraftItemMetas.SPAWN_EGG_META_DATA);
        }
        if (itemType == ItemType.ARMOR_STAND) {
            return asType(CraftItemMetas.ARMOR_STAND_META_DATA);
        }
        if (itemType == ItemType.KNOWLEDGE_BOOK) {
            return asType(CraftItemMetas.KNOWLEDGE_BOOK_META_DATA);
        }
        if (blockHandle instanceof EntityBlock) {
            return asType(CraftItemMetas.BLOCK_STATE_META_DATA);
        }
        if (itemType == ItemType.SHIELD) {
            return asType(CraftItemMetas.SHIELD_META_DATA);
        }
        if (itemType == ItemType.TROPICAL_FISH_BUCKET) {
            return asType(CraftItemMetas.TROPICAL_FISH_BUCKET_META_DATA);
        }
        if (itemType == ItemType.AXOLOTL_BUCKET) {
            return asType(CraftItemMetas.AXOLOTL_BUCKET_META_DATA);
        }
        if (itemType == ItemType.CROSSBOW) {
            return asType(CraftItemMetas.CROSSBOW_META_DATA);
        }
        if (itemType == ItemType.SUSPICIOUS_STEW) {
            return asType(CraftItemMetas.SUSPICIOUS_STEW_META_DATA);
        }
        if (itemType == ItemType.COD_BUCKET || itemType == ItemType.PUFFERFISH_BUCKET || itemType == ItemType.TADPOLE_BUCKET || itemType == ItemType.SALMON_BUCKET || itemType == ItemType.ITEM_FRAME || itemType == ItemType.GLOW_ITEM_FRAME || itemType == ItemType.PAINTING) {
            return asType(CraftItemMetas.ENTITY_TAG_META_DATA);
        }
        if (itemType == ItemType.COMPASS) {
            return asType(CraftItemMetas.COMPASS_META_DATA);
        }
        if (itemHandle instanceof BundleItem) {
            return asType(CraftItemMetas.BUNDLE_META_DATA);
        }
        if (itemType == ItemType.GOAT_HORN) {
            return asType(CraftItemMetas.MUSIC_INSTRUMENT_META_DATA);
        }
        if (itemType == ItemType.OMINOUS_BOTTLE) {
            return asType(CraftItemMetas.OMINOUS_BOTTLE_META_DATA);
        }
        return asType(CraftItemMetas.ITEM_META_DATA);
    }
    
    private static <I extends ItemMeta> ItemMetaData<I> asType(final ItemMetaData<?> metaData) {
        return (ItemMetaData<I>)metaData;
    }
    
    private CraftItemMetas() {
    }
    
    static {
        EMPTY_META_DATA = new ItemMetaData<ItemMeta>(ItemMeta.class, (item, extras) -> null, (type, meta) -> null);
        ITEM_META_DATA = new ItemMetaData<ItemMeta>(ItemMeta.class, (item, extras) -> new CraftMetaItem(item.getComponentsPatch(), extras), (type, meta) -> new CraftMetaItem(meta));
        SIGNED_BOOK_META_DATA = new ItemMetaData<BookMeta>(BookMeta.class, (item, extras) -> new CraftMetaBookSigned(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem4 = null;
            if (meta instanceof CraftMetaBookSigned) {
                final CraftMetaItem signed = craftMetaItem4 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaBookSigned.class)();
                new CraftMetaBookSigned(meta);
            }
            return craftMetaItem4;
        });
        WRITABLE_BOOK_META_DATA = new ItemMetaData<BookMeta>(BookMeta.class, (item, extras) -> new CraftMetaBook(item.getComponentsPatch(), extras), (type, meta) -> {
            BookMeta bookMeta = null;
            if (meta != null && meta.getClass().equals(CraftMetaBook.class)) {
                bookMeta = (BookMeta)meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaBook.class)();
                new CraftMetaBook(meta);
            }
            return bookMeta;
        });
        SKULL_META_DATA = new ItemMetaData<SkullMeta>(SkullMeta.class, (item, extras) -> new CraftMetaSkull(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem7 = null;
            if (meta instanceof CraftMetaSkull) {
                final CraftMetaItem skull = craftMetaItem7 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaSkull.class)();
                new CraftMetaSkull(meta);
            }
            return craftMetaItem7;
        });
        ARMOR_META_DATA = new ItemMetaData<ArmorMeta>(ArmorMeta.class, (item, extras) -> new CraftMetaArmor(item.getComponentsPatch(), extras), (type, meta) -> {
            ArmorMeta armorMeta = null;
            if (meta != null && meta.getClass().equals(CraftMetaArmor.class)) {
                armorMeta = (ArmorMeta)meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaArmor.class)();
                new CraftMetaArmor(meta);
            }
            return armorMeta;
        });
        COLORABLE_ARMOR_META_DATA = new ItemMetaData<ColorableArmorMeta>(ColorableArmorMeta.class, (item, extras) -> new CraftMetaColorableArmor(item.getComponentsPatch(), extras), (type, meta) -> {
            ColorableArmorMeta colorableArmorMeta = null;
            if (meta instanceof final ColorableArmorMeta colorableArmorMeta) {
                final ColorableArmorMeta colorable = colorableArmorMeta = colorableArmorMeta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaColorableArmor.class)();
                new CraftMetaColorableArmor(meta);
            }
            return colorableArmorMeta;
        });
        LEATHER_ARMOR_META_DATA = new ItemMetaData<LeatherArmorMeta>(LeatherArmorMeta.class, (item, extras) -> new CraftMetaLeatherArmor(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem11 = null;
            if (meta instanceof CraftMetaLeatherArmor) {
                final CraftMetaItem leather = craftMetaItem11 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaLeatherArmor.class)();
                new CraftMetaLeatherArmor(meta);
            }
            return craftMetaItem11;
        });
        POTION_META_DATA = new ItemMetaData<PotionMeta>(PotionMeta.class, (item, extras) -> new CraftMetaPotion(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem13 = null;
            if (meta instanceof CraftMetaPotion) {
                final CraftMetaItem potion = craftMetaItem13 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaPotion.class)();
                new CraftMetaPotion(meta);
            }
            return craftMetaItem13;
        });
        MAP_META_DATA = new ItemMetaData<MapMeta>(MapMeta.class, (item, extras) -> new CraftMetaMap(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem15 = null;
            if (meta instanceof CraftMetaMap) {
                final CraftMetaItem map = craftMetaItem15 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaMap.class)();
                new CraftMetaMap(meta);
            }
            return craftMetaItem15;
        });
        FIREWORK_META_DATA = new ItemMetaData<FireworkMeta>(FireworkMeta.class, (item, extras) -> new CraftMetaFirework(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem17 = null;
            if (meta instanceof CraftMetaFirework) {
                final CraftMetaItem firework = craftMetaItem17 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaFirework.class)();
                new CraftMetaFirework(meta);
            }
            return craftMetaItem17;
        });
        CHARGE_META_DATA = new ItemMetaData<FireworkEffectMeta>(FireworkEffectMeta.class, (item, extras) -> new CraftMetaCharge(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem19 = null;
            if (meta instanceof CraftMetaCharge) {
                final CraftMetaItem charge = craftMetaItem19 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaCharge.class)();
                new CraftMetaCharge(meta);
            }
            return craftMetaItem19;
        });
        ENCHANTED_BOOK_META_DATA = new ItemMetaData<EnchantmentStorageMeta>(EnchantmentStorageMeta.class, (item, extras) -> new CraftMetaEnchantedBook(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem21 = null;
            if (meta instanceof CraftMetaEnchantedBook) {
                final CraftMetaItem enchantedBook = craftMetaItem21 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaEnchantedBook.class)();
                new CraftMetaEnchantedBook(meta);
            }
            return craftMetaItem21;
        });
        BANNER_META_DATA = new ItemMetaData<BannerMeta>(BannerMeta.class, (item, extras) -> new CraftMetaBanner(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem23 = null;
            if (meta instanceof CraftMetaBanner) {
                final CraftMetaItem banner = craftMetaItem23 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaBanner.class)();
                new CraftMetaBanner(meta);
            }
            return craftMetaItem23;
        });
        SPAWN_EGG_META_DATA = new ItemMetaData<SpawnEggMeta>(SpawnEggMeta.class, (item, extras) -> new CraftMetaSpawnEgg(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem25 = null;
            if (meta instanceof CraftMetaSpawnEgg) {
                final CraftMetaItem spawnEgg = craftMetaItem25 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaSpawnEgg.class)();
                new CraftMetaSpawnEgg(meta);
            }
            return craftMetaItem25;
        });
        ARMOR_STAND_META_DATA = new ItemMetaData<ArmorStandMeta>(ArmorStandMeta.class, (item, extras) -> new CraftMetaArmorStand(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem27 = null;
            if (meta instanceof CraftMetaArmorStand) {
                final CraftMetaItem armorStand = craftMetaItem27 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaArmorStand.class)();
                new CraftMetaArmorStand(meta);
            }
            return craftMetaItem27;
        });
        KNOWLEDGE_BOOK_META_DATA = new ItemMetaData<KnowledgeBookMeta>(KnowledgeBookMeta.class, (item, extras) -> new CraftMetaKnowledgeBook(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem29 = null;
            if (meta instanceof CraftMetaKnowledgeBook) {
                final CraftMetaItem knowledgeBook = craftMetaItem29 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaKnowledgeBook.class)();
                new CraftMetaKnowledgeBook(meta);
            }
            return craftMetaItem29;
        });
        BLOCK_STATE_META_DATA = new ItemMetaData<BlockStateMeta>(BlockStateMeta.class, (item, extras) -> new CraftMetaBlockState(item.getComponentsPatch(), CraftItemType.minecraftToBukkit(item.getItem()), extras), (type, meta) -> new CraftMetaBlockState(meta, type.asMaterial()));
        SHIELD_META_DATA = new ItemMetaData<ShieldMeta>(ShieldMeta.class, (item, extras) -> new CraftMetaShield(item.getComponentsPatch(), extras), (type, meta) -> new CraftMetaShield(meta));
        TROPICAL_FISH_BUCKET_META_DATA = new ItemMetaData<TropicalFishBucketMeta>(TropicalFishBucketMeta.class, (item, extras) -> new CraftMetaTropicalFishBucket(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem33 = null;
            if (meta instanceof CraftMetaTropicalFishBucket) {
                final CraftMetaItem tropicalFishBucket = craftMetaItem33 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaTropicalFishBucket.class)();
                new CraftMetaTropicalFishBucket(meta);
            }
            return craftMetaItem33;
        });
        AXOLOTL_BUCKET_META_DATA = new ItemMetaData<AxolotlBucketMeta>(AxolotlBucketMeta.class, (item, extras) -> new CraftMetaAxolotlBucket(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem35 = null;
            if (meta instanceof CraftMetaAxolotlBucket) {
                final CraftMetaItem axolotlBucket = craftMetaItem35 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaAxolotlBucket.class)();
                new CraftMetaAxolotlBucket(meta);
            }
            return craftMetaItem35;
        });
        CROSSBOW_META_DATA = new ItemMetaData<CrossbowMeta>(CrossbowMeta.class, (item, extras) -> new CraftMetaCrossbow(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem37 = null;
            if (meta instanceof CraftMetaCrossbow) {
                final CraftMetaItem crossbow = craftMetaItem37 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaCrossbow.class)();
                new CraftMetaCrossbow(meta);
            }
            return craftMetaItem37;
        });
        SUSPICIOUS_STEW_META_DATA = new ItemMetaData<SuspiciousStewMeta>(SuspiciousStewMeta.class, (item, extras) -> new CraftMetaSuspiciousStew(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem39 = null;
            if (meta instanceof CraftMetaSuspiciousStew) {
                final CraftMetaItem suspiciousStew = craftMetaItem39 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaSuspiciousStew.class)();
                new CraftMetaSuspiciousStew(meta);
            }
            return craftMetaItem39;
        });
        ENTITY_TAG_META_DATA = new ItemMetaData<ItemMeta>(ItemMeta.class, (item, extras) -> new CraftMetaEntityTag(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem41 = null;
            if (meta instanceof CraftMetaEntityTag) {
                final CraftMetaItem entityTag = craftMetaItem41 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaEntityTag.class)();
                new CraftMetaEntityTag(meta);
            }
            return craftMetaItem41;
        });
        COMPASS_META_DATA = new ItemMetaData<CompassMeta>(CompassMeta.class, (item, extras) -> new CraftMetaCompass(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem43 = null;
            if (meta instanceof CraftMetaCompass) {
                final CraftMetaItem compass = craftMetaItem43 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaCompass.class)();
                new CraftMetaCompass(meta);
            }
            return craftMetaItem43;
        });
        BUNDLE_META_DATA = new ItemMetaData<BundleMeta>(BundleMeta.class, (item, extras) -> new CraftMetaBundle(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem45 = null;
            if (meta instanceof CraftMetaBundle) {
                final CraftMetaItem bundle = craftMetaItem45 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaBundle.class)();
                new CraftMetaBundle(meta);
            }
            return craftMetaItem45;
        });
        MUSIC_INSTRUMENT_META_DATA = new ItemMetaData<MusicInstrumentMeta>(MusicInstrumentMeta.class, (item, extras) -> new CraftMetaMusicInstrument(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem47 = null;
            if (meta instanceof CraftMetaMusicInstrument) {
                final CraftMetaItem musicInstrument = craftMetaItem47 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaMusicInstrument.class)();
                new CraftMetaMusicInstrument(meta);
            }
            return craftMetaItem47;
        });
        OMINOUS_BOTTLE_META_DATA = new ItemMetaData<OminousBottleMeta>(OminousBottleMeta.class, (item, extras) -> new CraftMetaOminousBottle(item.getComponentsPatch(), extras), (type, meta) -> {
            CraftMetaItem craftMetaItem49 = null;
            if (meta instanceof CraftMetaOminousBottle) {
                final CraftMetaItem musicInstrument2 = craftMetaItem49 = meta;
            }
            else {
                new(org.bukkit.craftbukkit.inventory.CraftMetaOminousBottle.class)();
                new CraftMetaOminousBottle(meta);
            }
            return craftMetaItem49;
        });
    }
    
    record ItemMetaData<I extends ItemMeta>(Class<I> metaClass, BiFunction<ItemStack, Set<DataComponentType<?>>, I> fromItemStack, BiFunction<ItemType.Typed<I>, CraftMetaItem, I> fromItemMeta) {}
}
