/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.datacomponent.item.AttackRange;
import io.papermc.paper.datacomponent.item.BannerPatternLayers;
import io.papermc.paper.datacomponent.item.BlockItemDataProperties;
import io.papermc.paper.datacomponent.item.BlocksAttacks;
import io.papermc.paper.datacomponent.item.BundleContents;
import io.papermc.paper.datacomponent.item.ChargedProjectiles;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.DamageResistant;
import io.papermc.paper.datacomponent.item.DeathProtection;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.Enchantable;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.Fireworks;
import io.papermc.paper.datacomponent.item.FoodProperties;
import io.papermc.paper.datacomponent.item.ItemAdventurePredicate;
import io.papermc.paper.datacomponent.item.ItemArmorTrim;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.ItemContainerContents;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.JukeboxPlayable;
import io.papermc.paper.datacomponent.item.KineticWeapon;
import io.papermc.paper.datacomponent.item.LodestoneTracker;
import io.papermc.paper.datacomponent.item.MapDecorations;
import io.papermc.paper.datacomponent.item.MapId;
import io.papermc.paper.datacomponent.item.MapItemColor;
import io.papermc.paper.datacomponent.item.OminousBottleAmplifier;
import io.papermc.paper.datacomponent.item.PiercingWeapon;
import io.papermc.paper.datacomponent.item.PotDecorations;
import io.papermc.paper.datacomponent.item.PotionContents;
import io.papermc.paper.datacomponent.item.Repairable;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.SeededContainerLoot;
import io.papermc.paper.datacomponent.item.SuspiciousStewEffects;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.datacomponent.item.UseCooldown;
import io.papermc.paper.datacomponent.item.UseEffects;
import io.papermc.paper.datacomponent.item.UseRemainder;
import io.papermc.paper.datacomponent.item.Weapon;
import io.papermc.paper.datacomponent.item.WritableBookContent;
import io.papermc.paper.datacomponent.item.WrittenBookContent;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.text.Filtered;
import java.util.Optional;
import java.util.ServiceLoader;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.TriState;
import org.bukkit.JukeboxSong;
import org.bukkit.block.BlockType;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.map.MapCursor;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Internal
interface ItemComponentTypesBridge {
    public static final Optional<ItemComponentTypesBridge> BRIDGE = ServiceLoader.load(ItemComponentTypesBridge.class, ItemComponentTypesBridge.class.getClassLoader()).findFirst();

    public static ItemComponentTypesBridge bridge() {
        return BRIDGE.orElseThrow();
    }

    public ChargedProjectiles.Builder chargedProjectiles();

    public PotDecorations.Builder potDecorations();

    public ItemLore.Builder lore();

    public ItemEnchantments.Builder enchantments();

    public ItemAttributeModifiers.Builder modifiers();

    public FoodProperties.Builder food();

    public DyedItemColor.Builder dyedItemColor();

    public PotionContents.Builder potionContents();

    public BundleContents.Builder bundleContents();

    public SuspiciousStewEffects.Builder suspiciousStewEffects();

    public MapItemColor.Builder mapItemColor();

    public MapDecorations.Builder mapDecorations();

    public MapDecorations.DecorationEntry decorationEntry(MapCursor.Type var1, double var2, double var4, float var6);

    public SeededContainerLoot.Builder seededContainerLoot(Key var1);

    public WrittenBookContent.Builder writtenBookContent(Filtered<String> var1, String var2);

    public WritableBookContent.Builder writeableBookContent();

    public ItemArmorTrim.Builder itemArmorTrim(ArmorTrim var1);

    public LodestoneTracker.Builder lodestoneTracker();

    public Fireworks.Builder fireworks();

    public ResolvableProfile.Builder resolvableProfile();

    public ResolvableProfile.SkinPatchBuilder skinPatch();

    public ResolvableProfile.SkinPatch emptySkinPatch();

    public ResolvableProfile resolvableProfile(PlayerProfile var1);

    public BannerPatternLayers.Builder bannerPatternLayers();

    public BlockItemDataProperties.Builder blockItemStateProperties();

    public ItemContainerContents.Builder itemContainerContents();

    public JukeboxPlayable.Builder jukeboxPlayable(JukeboxSong var1);

    public Tool.Builder tool();

    public Tool.Rule rule(RegistryKeySet<BlockType> var1, @Nullable Float var2, TriState var3);

    public ItemAdventurePredicate.Builder itemAdventurePredicate();

    public CustomModelData.Builder customModelData();

    public MapId mapId(int var1);

    public UseRemainder useRemainder(ItemStack var1);

    public Consumable.Builder consumable();

    public UseCooldown.Builder useCooldown(float var1);

    public DamageResistant damageResistant(TagKey<DamageType> var1);

    public Enchantable enchantable(int var1);

    public Repairable repairable(RegistryKeySet<ItemType> var1);

    public Equippable.Builder equippable(EquipmentSlot var1);

    public DeathProtection.Builder deathProtection();

    public OminousBottleAmplifier ominousBottleAmplifier(int var1);

    public BlocksAttacks.Builder blocksAttacks();

    public TooltipDisplay.Builder tooltipDisplay();

    public Weapon.Builder weapon();

    public KineticWeapon.Builder kineticWeapon();

    public UseEffects.Builder useEffects();

    public PiercingWeapon.Builder piercingWeapon();

    public AttackRange.Builder attackRange();

    public SwingAnimation.Builder swingAnimation();

    public KineticWeapon.Condition kineticWeaponCondition(int var1, float var2, float var3);
}

