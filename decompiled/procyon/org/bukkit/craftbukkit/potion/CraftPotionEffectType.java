// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.potion;

import net.minecraft.world.effect.MobEffectCategory;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import java.util.HashMap;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.NamespacedKey;
import com.google.common.base.Suppliers;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import net.minecraft.world.effect.MobEffect;
import io.papermc.paper.util.Holderable;
import org.bukkit.potion.PotionEffectType;

@NullMarked
public class CraftPotionEffectType extends PotionEffectType implements Holderable<MobEffect>, PaperFeatureDependent<MobEffect>
{
    private final Holder<MobEffect> holder;
    private final Supplier<Integer> id;
    
    public static PotionEffectType minecraftHolderToBukkit(final Holder<MobEffect> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.MOB_EFFECT);
    }
    
    public static PotionEffectType minecraftToBukkit(final MobEffect minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.MOB_EFFECT);
    }
    
    public static MobEffect bukkitToMinecraft(final PotionEffectType bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public static Holder<MobEffect> bukkitToMinecraftHolder(final PotionEffectType bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftPotionEffectType(final Holder<MobEffect> holder) {
        this.holder = holder;
        this.id = Suppliers.memoize(() -> CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<MobEffect>>)Registries.MOB_EFFECT).getId(this.getHandle()) + 1);
    }
    
    @Override
    public Holder<MobEffect> getHolder() {
        return this.holder;
    }
    
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @Override
    public double getDurationModifier() {
        return 1.0;
    }
    
    @Override
    public int getId() {
        return this.id.get();
    }
    
    @Override
    public String getName() {
        return switch (this.getId()) {
            case 1 -> "SPEED";
            case 2 -> "SLOW";
            case 3 -> "FAST_DIGGING";
            case 4 -> "SLOW_DIGGING";
            case 5 -> "INCREASE_DAMAGE";
            case 6 -> "HEAL";
            case 7 -> "HARM";
            case 8 -> "JUMP";
            case 9 -> "CONFUSION";
            case 10 -> "REGENERATION";
            case 11 -> "DAMAGE_RESISTANCE";
            case 12 -> "FIRE_RESISTANCE";
            case 13 -> "WATER_BREATHING";
            case 14 -> "INVISIBILITY";
            case 15 -> "BLINDNESS";
            case 16 -> "NIGHT_VISION";
            case 17 -> "HUNGER";
            case 18 -> "WEAKNESS";
            case 19 -> "POISON";
            case 20 -> "WITHER";
            case 21 -> "HEALTH_BOOST";
            case 22 -> "ABSORPTION";
            case 23 -> "SATURATION";
            case 24 -> "GLOWING";
            case 25 -> "LEVITATION";
            case 26 -> "LUCK";
            case 27 -> "UNLUCK";
            case 28 -> "SLOW_FALLING";
            case 29 -> "CONDUIT_POWER";
            case 30 -> "DOLPHINS_GRACE";
            case 31 -> "BAD_OMEN";
            case 32 -> "HERO_OF_THE_VILLAGE";
            case 33 -> "DARKNESS";
            default -> this.getKey().toString();
        };
    }
    
    @Override
    public PotionEffect createEffect(final int duration, final int amplifier) {
        return new PotionEffect(this, this.isInstant() ? 1 : ((int)(duration * this.getDurationModifier())), amplifier);
    }
    
    @Override
    public boolean isInstant() {
        return this.getHandle().isInstantenous();
    }
    
    @Override
    public PotionEffectTypeCategory getCategory() {
        return CraftPotionEffectTypeCategory.minecraftToBukkit(this.getHandle().getCategory());
    }
    
    @Override
    public Color getColor() {
        return Color.fromRGB(this.getHandle().getColor());
    }
    
    @Override
    public String getTranslationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    @Override
    public Map<Attribute, AttributeModifier> getEffectAttributes() {
        final Map<Attribute, AttributeModifier> attributeMap = new HashMap<Attribute, AttributeModifier>();
        this.getHandle().attributeModifiers.forEach((attribute, attributeModifier) -> attributeMap.put(CraftAttribute.minecraftHolderToBukkit(attribute), CraftAttributeInstance.convert(attributeModifier.create(0))));
        return Map.copyOf((Map<? extends Attribute, ? extends AttributeModifier>)attributeMap);
    }
    
    @Override
    public double getAttributeModifierAmount(final Attribute attribute, final int effectAmplifier) {
        Preconditions.checkArgument(effectAmplifier >= 0, (Object)"effectAmplifier must be greater than or equal to 0");
        final Holder<net.minecraft.world.entity.ai.attributes.Attribute> nmsAttribute = CraftAttribute.bukkitToMinecraftHolder(attribute);
        Preconditions.checkArgument(this.getHandle().attributeModifiers.containsKey(nmsAttribute), String.valueOf(attribute) + " is not present on " + String.valueOf(this.getKey()));
        return this.getHandle().attributeModifiers.get(nmsAttribute).create(effectAmplifier).amount();
    }
    
    @Override
    public Category getEffectCategory() {
        return fromNMS(this.getHandle().getCategory());
    }
    
    @Override
    public String translationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    public static Category fromNMS(final MobEffectCategory mobEffectInfo) {
        return switch (mobEffectInfo) {
            default -> throw new MatchException(null, null);
            case BENEFICIAL -> Category.BENEFICIAL;
            case HARMFUL -> Category.HARMFUL;
            case NEUTRAL -> Category.NEUTRAL;
        };
    }
    
    @Override
    public boolean equals(final Object other) {
        return super.implEquals(other);
    }
    
    @Override
    public int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
}
