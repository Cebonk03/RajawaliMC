package org.bukkit.craftbukkit.inventory;

import com.destroystokyo.paper.inventory.meta.ArmorStandMeta;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.AxolotlBucketMeta;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ColorableArmorMeta;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.KnowledgeBookMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.OminousBottleMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.ShieldMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.TropicalFishBucketMeta;

public final class CraftItemMetas {
   private static final CraftItemMetas.ItemMetaData<ItemMeta> EMPTY_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ItemMeta.class, (item, extras) -> null, (type, meta) -> null
   );
   private static final CraftItemMetas.ItemMetaData<ItemMeta> ITEM_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ItemMeta.class, (item, extras) -> new CraftMetaItem(item.getComponentsPatch(), extras), (type, meta) -> new CraftMetaItem(meta)
   );
   private static final CraftItemMetas.ItemMetaData<BookMeta> SIGNED_BOOK_META_DATA = new CraftItemMetas.ItemMetaData<>(
      BookMeta.class,
      (item, extras) -> new CraftMetaBookSigned(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaBookSigned signed ? signed : new CraftMetaBookSigned(meta)
   );
   private static final CraftItemMetas.ItemMetaData<BookMeta> WRITABLE_BOOK_META_DATA = new CraftItemMetas.ItemMetaData<>(
      BookMeta.class,
      (item, extras) -> new CraftMetaBook(item.getComponentsPatch(), extras),
      (type, meta) -> meta != null && meta.getClass().equals(CraftMetaBook.class) ? (BookMeta)meta : new CraftMetaBook(meta)
   );
   private static final CraftItemMetas.ItemMetaData<SkullMeta> SKULL_META_DATA = new CraftItemMetas.ItemMetaData<>(
      SkullMeta.class,
      (item, extras) -> new CraftMetaSkull(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaSkull skull ? skull : new CraftMetaSkull(meta)
   );
   private static final CraftItemMetas.ItemMetaData<ArmorMeta> ARMOR_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ArmorMeta.class,
      (item, extras) -> new CraftMetaArmor(item.getComponentsPatch(), extras),
      (type, meta) -> meta != null && meta.getClass().equals(CraftMetaArmor.class) ? (ArmorMeta)meta : new CraftMetaArmor(meta)
   );
   private static final CraftItemMetas.ItemMetaData<ColorableArmorMeta> COLORABLE_ARMOR_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ColorableArmorMeta.class,
      (item, extras) -> new CraftMetaColorableArmor(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof ColorableArmorMeta colorable ? colorable : new CraftMetaColorableArmor(meta)
   );
   private static final CraftItemMetas.ItemMetaData<LeatherArmorMeta> LEATHER_ARMOR_META_DATA = new CraftItemMetas.ItemMetaData<>(
      LeatherArmorMeta.class,
      (item, extras) -> new CraftMetaLeatherArmor(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaLeatherArmor leather ? leather : new CraftMetaLeatherArmor(meta)
   );
   private static final CraftItemMetas.ItemMetaData<PotionMeta> POTION_META_DATA = new CraftItemMetas.ItemMetaData<>(
      PotionMeta.class,
      (item, extras) -> new CraftMetaPotion(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaPotion potion ? potion : new CraftMetaPotion(meta)
   );
   private static final CraftItemMetas.ItemMetaData<MapMeta> MAP_META_DATA = new CraftItemMetas.ItemMetaData<>(
      MapMeta.class,
      (item, extras) -> new CraftMetaMap(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaMap map ? map : new CraftMetaMap(meta)
   );
   private static final CraftItemMetas.ItemMetaData<FireworkMeta> FIREWORK_META_DATA = new CraftItemMetas.ItemMetaData<>(
      FireworkMeta.class,
      (item, extras) -> new CraftMetaFirework(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaFirework firework ? firework : new CraftMetaFirework(meta)
   );
   private static final CraftItemMetas.ItemMetaData<FireworkEffectMeta> CHARGE_META_DATA = new CraftItemMetas.ItemMetaData<>(
      FireworkEffectMeta.class,
      (item, extras) -> new CraftMetaCharge(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaCharge charge ? charge : new CraftMetaCharge(meta)
   );
   private static final CraftItemMetas.ItemMetaData<EnchantmentStorageMeta> ENCHANTED_BOOK_META_DATA = new CraftItemMetas.ItemMetaData<>(
      EnchantmentStorageMeta.class,
      (item, extras) -> new CraftMetaEnchantedBook(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaEnchantedBook enchantedBook ? enchantedBook : new CraftMetaEnchantedBook(meta)
   );
   private static final CraftItemMetas.ItemMetaData<BannerMeta> BANNER_META_DATA = new CraftItemMetas.ItemMetaData<>(
      BannerMeta.class,
      (item, extras) -> new CraftMetaBanner(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaBanner banner ? banner : new CraftMetaBanner(meta)
   );
   private static final CraftItemMetas.ItemMetaData<SpawnEggMeta> SPAWN_EGG_META_DATA = new CraftItemMetas.ItemMetaData<>(
      SpawnEggMeta.class,
      (item, extras) -> new CraftMetaSpawnEgg(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaSpawnEgg spawnEgg ? spawnEgg : new CraftMetaSpawnEgg(meta)
   );
   private static final CraftItemMetas.ItemMetaData<ArmorStandMeta> ARMOR_STAND_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ArmorStandMeta.class,
      (item, extras) -> new CraftMetaArmorStand(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaArmorStand armorStand ? armorStand : new CraftMetaArmorStand(meta)
   );
   private static final CraftItemMetas.ItemMetaData<KnowledgeBookMeta> KNOWLEDGE_BOOK_META_DATA = new CraftItemMetas.ItemMetaData<>(
      KnowledgeBookMeta.class,
      (item, extras) -> new CraftMetaKnowledgeBook(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaKnowledgeBook knowledgeBook ? knowledgeBook : new CraftMetaKnowledgeBook(meta)
   );
   private static final CraftItemMetas.ItemMetaData<BlockStateMeta> BLOCK_STATE_META_DATA = new CraftItemMetas.ItemMetaData<>(
      BlockStateMeta.class,
      (item, extras) -> new CraftMetaBlockState(item.getComponentsPatch(), CraftItemType.minecraftToBukkit(item.getItem()), extras),
      (type, meta) -> new CraftMetaBlockState(meta, type.asMaterial())
   );
   private static final CraftItemMetas.ItemMetaData<ShieldMeta> SHIELD_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ShieldMeta.class, (item, extras) -> new CraftMetaShield(item.getComponentsPatch(), extras), (type, meta) -> new CraftMetaShield(meta)
   );
   private static final CraftItemMetas.ItemMetaData<TropicalFishBucketMeta> TROPICAL_FISH_BUCKET_META_DATA = new CraftItemMetas.ItemMetaData<>(
      TropicalFishBucketMeta.class,
      (item, extras) -> new CraftMetaTropicalFishBucket(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaTropicalFishBucket tropicalFishBucket ? tropicalFishBucket : new CraftMetaTropicalFishBucket(meta)
   );
   private static final CraftItemMetas.ItemMetaData<AxolotlBucketMeta> AXOLOTL_BUCKET_META_DATA = new CraftItemMetas.ItemMetaData<>(
      AxolotlBucketMeta.class,
      (item, extras) -> new CraftMetaAxolotlBucket(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaAxolotlBucket axolotlBucket ? axolotlBucket : new CraftMetaAxolotlBucket(meta)
   );
   private static final CraftItemMetas.ItemMetaData<CrossbowMeta> CROSSBOW_META_DATA = new CraftItemMetas.ItemMetaData<>(
      CrossbowMeta.class,
      (item, extras) -> new CraftMetaCrossbow(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaCrossbow crossbow ? crossbow : new CraftMetaCrossbow(meta)
   );
   private static final CraftItemMetas.ItemMetaData<SuspiciousStewMeta> SUSPICIOUS_STEW_META_DATA = new CraftItemMetas.ItemMetaData<>(
      SuspiciousStewMeta.class,
      (item, extras) -> new CraftMetaSuspiciousStew(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaSuspiciousStew suspiciousStew ? suspiciousStew : new CraftMetaSuspiciousStew(meta)
   );
   private static final CraftItemMetas.ItemMetaData<ItemMeta> ENTITY_TAG_META_DATA = new CraftItemMetas.ItemMetaData<>(
      ItemMeta.class,
      (item, extras) -> new CraftMetaEntityTag(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaEntityTag entityTag ? entityTag : new CraftMetaEntityTag(meta)
   );
   private static final CraftItemMetas.ItemMetaData<CompassMeta> COMPASS_META_DATA = new CraftItemMetas.ItemMetaData<>(
      CompassMeta.class,
      (item, extras) -> new CraftMetaCompass(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaCompass compass ? compass : new CraftMetaCompass(meta)
   );
   private static final CraftItemMetas.ItemMetaData<BundleMeta> BUNDLE_META_DATA = new CraftItemMetas.ItemMetaData<>(
      BundleMeta.class,
      (item, extras) -> new CraftMetaBundle(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaBundle bundle ? bundle : new CraftMetaBundle(meta)
   );
   private static final CraftItemMetas.ItemMetaData<MusicInstrumentMeta> MUSIC_INSTRUMENT_META_DATA = new CraftItemMetas.ItemMetaData<>(
      MusicInstrumentMeta.class,
      (item, extras) -> new CraftMetaMusicInstrument(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaMusicInstrument musicInstrument ? musicInstrument : new CraftMetaMusicInstrument(meta)
   );
   private static final CraftItemMetas.ItemMetaData<OminousBottleMeta> OMINOUS_BOTTLE_META_DATA = new CraftItemMetas.ItemMetaData<>(
      OminousBottleMeta.class,
      (item, extras) -> new CraftMetaOminousBottle(item.getComponentsPatch(), extras),
      (type, meta) -> meta instanceof CraftMetaOminousBottle musicInstrument ? musicInstrument : new CraftMetaOminousBottle(meta)
   );

   public static <I extends ItemMeta> CraftItemMetas.ItemMetaData<I> getItemMetaData(CraftItemType<?> itemType) {
      Item itemHandle = itemType.getHandle();
      Block blockHandle = itemHandle instanceof BlockItem itemBlock ? itemBlock.getBlock() : null;
      if (itemType == ItemType.AIR) {
         return asType(EMPTY_META_DATA);
      } else if (itemType == ItemType.WRITTEN_BOOK) {
         return asType(SIGNED_BOOK_META_DATA);
      } else if (itemType == ItemType.WRITABLE_BOOK) {
         return asType(WRITABLE_BOOK_META_DATA);
      } else if (itemType == ItemType.CREEPER_HEAD
         || itemType == ItemType.DRAGON_HEAD
         || itemType == ItemType.PIGLIN_HEAD
         || itemType == ItemType.PLAYER_HEAD
         || itemType == ItemType.SKELETON_SKULL
         || itemType == ItemType.WITHER_SKELETON_SKULL
         || itemType == ItemType.ZOMBIE_HEAD) {
         return asType(SKULL_META_DATA);
      } else if (itemType == ItemType.CHAINMAIL_HELMET
         || itemType == ItemType.CHAINMAIL_CHESTPLATE
         || itemType == ItemType.CHAINMAIL_LEGGINGS
         || itemType == ItemType.CHAINMAIL_BOOTS
         || itemType == ItemType.DIAMOND_HELMET
         || itemType == ItemType.DIAMOND_CHESTPLATE
         || itemType == ItemType.DIAMOND_LEGGINGS
         || itemType == ItemType.DIAMOND_BOOTS
         || itemType == ItemType.GOLDEN_HELMET
         || itemType == ItemType.GOLDEN_CHESTPLATE
         || itemType == ItemType.GOLDEN_LEGGINGS
         || itemType == ItemType.GOLDEN_BOOTS
         || itemType == ItemType.IRON_HELMET
         || itemType == ItemType.IRON_CHESTPLATE
         || itemType == ItemType.IRON_LEGGINGS
         || itemType == ItemType.IRON_BOOTS
         || itemType == ItemType.NETHERITE_HELMET
         || itemType == ItemType.NETHERITE_CHESTPLATE
         || itemType == ItemType.NETHERITE_LEGGINGS
         || itemType == ItemType.NETHERITE_BOOTS
         || itemType == ItemType.COPPER_HELMET
         || itemType == ItemType.COPPER_CHESTPLATE
         || itemType == ItemType.COPPER_LEGGINGS
         || itemType == ItemType.COPPER_BOOTS
         || itemType == ItemType.TURTLE_HELMET) {
         return asType(ARMOR_META_DATA);
      } else if (itemType == ItemType.LEATHER_HELMET
         || itemType == ItemType.LEATHER_CHESTPLATE
         || itemType == ItemType.LEATHER_LEGGINGS
         || itemType == ItemType.LEATHER_BOOTS
         || itemType == ItemType.WOLF_ARMOR) {
         return asType(COLORABLE_ARMOR_META_DATA);
      } else if (itemType == ItemType.LEATHER_HORSE_ARMOR) {
         return asType(LEATHER_ARMOR_META_DATA);
      } else if (itemType == ItemType.POTION
         || itemType == ItemType.SPLASH_POTION
         || itemType == ItemType.LINGERING_POTION
         || itemType == ItemType.TIPPED_ARROW) {
         return asType(POTION_META_DATA);
      } else if (itemType == ItemType.FILLED_MAP) {
         return asType(MAP_META_DATA);
      } else if (itemType == ItemType.FIREWORK_ROCKET) {
         return asType(FIREWORK_META_DATA);
      } else if (itemType == ItemType.FIREWORK_STAR) {
         return asType(CHARGE_META_DATA);
      } else if (itemType == ItemType.ENCHANTED_BOOK) {
         return asType(ENCHANTED_BOOK_META_DATA);
      } else if (itemHandle instanceof BannerItem) {
         return asType(BANNER_META_DATA);
      } else if (itemHandle instanceof SpawnEggItem) {
         return asType(SPAWN_EGG_META_DATA);
      } else if (itemType == ItemType.ARMOR_STAND) {
         return asType(ARMOR_STAND_META_DATA);
      } else if (itemType == ItemType.KNOWLEDGE_BOOK) {
         return asType(KNOWLEDGE_BOOK_META_DATA);
      } else if (blockHandle instanceof EntityBlock) {
         return asType(BLOCK_STATE_META_DATA);
      } else if (itemType == ItemType.SHIELD) {
         return asType(SHIELD_META_DATA);
      } else if (itemType == ItemType.TROPICAL_FISH_BUCKET) {
         return asType(TROPICAL_FISH_BUCKET_META_DATA);
      } else if (itemType == ItemType.AXOLOTL_BUCKET) {
         return asType(AXOLOTL_BUCKET_META_DATA);
      } else if (itemType == ItemType.CROSSBOW) {
         return asType(CROSSBOW_META_DATA);
      } else if (itemType == ItemType.SUSPICIOUS_STEW) {
         return asType(SUSPICIOUS_STEW_META_DATA);
      } else if (itemType == ItemType.COD_BUCKET
         || itemType == ItemType.PUFFERFISH_BUCKET
         || itemType == ItemType.TADPOLE_BUCKET
         || itemType == ItemType.SALMON_BUCKET
         || itemType == ItemType.ITEM_FRAME
         || itemType == ItemType.GLOW_ITEM_FRAME
         || itemType == ItemType.PAINTING) {
         return asType(ENTITY_TAG_META_DATA);
      } else if (itemType == ItemType.COMPASS) {
         return asType(COMPASS_META_DATA);
      } else if (itemHandle instanceof BundleItem) {
         return asType(BUNDLE_META_DATA);
      } else if (itemType == ItemType.GOAT_HORN) {
         return asType(MUSIC_INSTRUMENT_META_DATA);
      } else {
         return itemType == ItemType.OMINOUS_BOTTLE ? asType(OMINOUS_BOTTLE_META_DATA) : asType(ITEM_META_DATA);
      }
   }

   private static <I extends ItemMeta> CraftItemMetas.ItemMetaData<I> asType(CraftItemMetas.ItemMetaData<?> metaData) {
      return (CraftItemMetas.ItemMetaData<I>)metaData;
   }

   private CraftItemMetas() {
   }

   public record ItemMetaData<I extends ItemMeta>(
      Class<I> metaClass, BiFunction<ItemStack, Set<DataComponentType<?>>, I> fromItemStack, BiFunction<ItemType.Typed<I>, CraftMetaItem, I> fromItemMeta
   ) {
   }
}
