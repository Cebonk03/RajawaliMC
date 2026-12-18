// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.ServiceLoader;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemType;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.util.TriState;
import org.bukkit.block.BlockType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.JukeboxSong;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import io.papermc.paper.text.Filtered;
import net.kyori.adventure.key.Key;
import org.bukkit.map.MapCursor;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface ItemComponentTypesBridge
{
    public static final Optional<ItemComponentTypesBridge> BRIDGE = ServiceLoader.load(ItemComponentTypesBridge.class, ItemComponentTypesBridge.class.getClassLoader()).findFirst();
    
    default ItemComponentTypesBridge bridge() {
        return ItemComponentTypesBridge.BRIDGE.orElseThrow();
    }
    
    ChargedProjectiles.Builder chargedProjectiles();
    
    PotDecorations.Builder potDecorations();
    
    ItemLore.Builder lore();
    
    ItemEnchantments.Builder enchantments();
    
    ItemAttributeModifiers.Builder modifiers();
    
    FoodProperties.Builder food();
    
    DyedItemColor.Builder dyedItemColor();
    
    PotionContents.Builder potionContents();
    
    BundleContents.Builder bundleContents();
    
    SuspiciousStewEffects.Builder suspiciousStewEffects();
    
    MapItemColor.Builder mapItemColor();
    
    MapDecorations.Builder mapDecorations();
    
    MapDecorations.DecorationEntry decorationEntry(final MapCursor.Type p0, final double p1, final double p2, final float p3);
    
    SeededContainerLoot.Builder seededContainerLoot(final Key p0);
    
    WrittenBookContent.Builder writtenBookContent(final Filtered<String> p0, final String p1);
    
    WritableBookContent.Builder writeableBookContent();
    
    ItemArmorTrim.Builder itemArmorTrim(final ArmorTrim p0);
    
    LodestoneTracker.Builder lodestoneTracker();
    
    Fireworks.Builder fireworks();
    
    ResolvableProfile.Builder resolvableProfile();
    
    ResolvableProfile.SkinPatchBuilder skinPatch();
    
    ResolvableProfile.SkinPatch emptySkinPatch();
    
    ResolvableProfile resolvableProfile(final PlayerProfile p0);
    
    BannerPatternLayers.Builder bannerPatternLayers();
    
    BlockItemDataProperties.Builder blockItemStateProperties();
    
    ItemContainerContents.Builder itemContainerContents();
    
    JukeboxPlayable.Builder jukeboxPlayable(final JukeboxSong p0);
    
    Tool.Builder tool();
    
    Tool.Rule rule(final RegistryKeySet<BlockType> p0, final Float p1, final TriState p2);
    
    ItemAdventurePredicate.Builder itemAdventurePredicate();
    
    CustomModelData.Builder customModelData();
    
    MapId mapId(final int p0);
    
    UseRemainder useRemainder(final ItemStack p0);
    
    Consumable.Builder consumable();
    
    UseCooldown.Builder useCooldown(final float p0);
    
    DamageResistant damageResistant(final TagKey<DamageType> p0);
    
    Enchantable enchantable(final int p0);
    
    Repairable repairable(final RegistryKeySet<ItemType> p0);
    
    Equippable.Builder equippable(final EquipmentSlot p0);
    
    DeathProtection.Builder deathProtection();
    
    OminousBottleAmplifier ominousBottleAmplifier(final int p0);
    
    BlocksAttacks.Builder blocksAttacks();
    
    TooltipDisplay.Builder tooltipDisplay();
    
    Weapon.Builder weapon();
    
    KineticWeapon.Builder kineticWeapon();
    
    UseEffects.Builder useEffects();
    
    PiercingWeapon.Builder piercingWeapon();
    
    AttackRange.Builder attackRange();
    
    SwingAnimation.Builder swingAnimation();
    
    KineticWeapon.Condition kineticWeaponCondition(final int p0, final float p1, final float p2);
}
