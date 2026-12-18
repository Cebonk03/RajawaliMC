// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.base.Preconditions;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.ParticleBuilder;
import org.jetbrains.annotations.NotNull;

public enum Particle implements Keyed
{
    POOF("poof"), 
    EXPLOSION("explosion"), 
    EXPLOSION_EMITTER("explosion_emitter"), 
    FIREWORK("firework"), 
    BUBBLE("bubble"), 
    SPLASH("splash"), 
    FISHING("fishing"), 
    UNDERWATER("underwater"), 
    CRIT("crit"), 
    ENCHANTED_HIT("enchanted_hit"), 
    SMOKE("smoke"), 
    LARGE_SMOKE("large_smoke"), 
    EFFECT("effect", (Class<?>)Spell.class), 
    INSTANT_EFFECT("instant_effect", (Class<?>)Spell.class), 
    ENTITY_EFFECT("entity_effect", (Class<?>)Color.class), 
    WITCH("witch"), 
    DRIPPING_WATER("dripping_water"), 
    DRIPPING_LAVA("dripping_lava"), 
    ANGRY_VILLAGER("angry_villager"), 
    HAPPY_VILLAGER("happy_villager"), 
    MYCELIUM("mycelium"), 
    NOTE("note"), 
    PORTAL("portal"), 
    ENCHANT("enchant"), 
    FLAME("flame"), 
    LAVA("lava"), 
    CLOUD("cloud"), 
    DUST("dust", (Class<?>)DustOptions.class), 
    ITEM_SNOWBALL("item_snowball"), 
    ITEM_SLIME("item_slime"), 
    HEART("heart"), 
    ITEM("item", (Class<?>)ItemStack.class), 
    BLOCK("block", (Class<?>)BlockData.class), 
    RAIN("rain"), 
    ELDER_GUARDIAN("elder_guardian"), 
    DRAGON_BREATH("dragon_breath", (Class<?>)Float.class), 
    END_ROD("end_rod"), 
    DAMAGE_INDICATOR("damage_indicator"), 
    SWEEP_ATTACK("sweep_attack"), 
    FALLING_DUST("falling_dust", (Class<?>)BlockData.class), 
    TOTEM_OF_UNDYING("totem_of_undying"), 
    SPIT("spit"), 
    SQUID_INK("squid_ink"), 
    BUBBLE_POP("bubble_pop"), 
    CURRENT_DOWN("current_down"), 
    BUBBLE_COLUMN_UP("bubble_column_up"), 
    NAUTILUS("nautilus"), 
    DOLPHIN("dolphin"), 
    SNEEZE("sneeze"), 
    CAMPFIRE_COSY_SMOKE("campfire_cosy_smoke"), 
    CAMPFIRE_SIGNAL_SMOKE("campfire_signal_smoke"), 
    COMPOSTER("composter"), 
    FLASH("flash", (Class<?>)Color.class), 
    FALLING_LAVA("falling_lava"), 
    LANDING_LAVA("landing_lava"), 
    FALLING_WATER("falling_water"), 
    DRIPPING_HONEY("dripping_honey"), 
    FALLING_HONEY("falling_honey"), 
    LANDING_HONEY("landing_honey"), 
    FALLING_NECTAR("falling_nectar"), 
    SOUL_FIRE_FLAME("soul_fire_flame"), 
    ASH("ash"), 
    CRIMSON_SPORE("crimson_spore"), 
    WARPED_SPORE("warped_spore"), 
    SOUL("soul"), 
    DRIPPING_OBSIDIAN_TEAR("dripping_obsidian_tear"), 
    FALLING_OBSIDIAN_TEAR("falling_obsidian_tear"), 
    LANDING_OBSIDIAN_TEAR("landing_obsidian_tear"), 
    REVERSE_PORTAL("reverse_portal"), 
    WHITE_ASH("white_ash"), 
    DUST_COLOR_TRANSITION("dust_color_transition", (Class<?>)DustTransition.class), 
    VIBRATION("vibration", (Class<?>)Vibration.class), 
    FALLING_SPORE_BLOSSOM("falling_spore_blossom"), 
    SPORE_BLOSSOM_AIR("spore_blossom_air"), 
    SMALL_FLAME("small_flame"), 
    SNOWFLAKE("snowflake"), 
    DRIPPING_DRIPSTONE_LAVA("dripping_dripstone_lava"), 
    FALLING_DRIPSTONE_LAVA("falling_dripstone_lava"), 
    DRIPPING_DRIPSTONE_WATER("dripping_dripstone_water"), 
    FALLING_DRIPSTONE_WATER("falling_dripstone_water"), 
    GLOW_SQUID_INK("glow_squid_ink"), 
    GLOW("glow"), 
    WAX_ON("wax_on"), 
    WAX_OFF("wax_off"), 
    ELECTRIC_SPARK("electric_spark"), 
    SCRAPE("scrape"), 
    SONIC_BOOM("sonic_boom"), 
    SCULK_SOUL("sculk_soul"), 
    SCULK_CHARGE("sculk_charge", (Class<?>)Float.class), 
    SCULK_CHARGE_POP("sculk_charge_pop"), 
    SHRIEK("shriek", (Class<?>)Integer.class), 
    CHERRY_LEAVES("cherry_leaves"), 
    PALE_OAK_LEAVES("pale_oak_leaves"), 
    TINTED_LEAVES("tinted_leaves", (Class<?>)Color.class), 
    EGG_CRACK("egg_crack"), 
    DUST_PLUME("dust_plume"), 
    WHITE_SMOKE("white_smoke"), 
    GUST("gust"), 
    SMALL_GUST("small_gust"), 
    GUST_EMITTER_LARGE("gust_emitter_large"), 
    GUST_EMITTER_SMALL("gust_emitter_small"), 
    TRIAL_SPAWNER_DETECTION("trial_spawner_detection"), 
    TRIAL_SPAWNER_DETECTION_OMINOUS("trial_spawner_detection_ominous"), 
    VAULT_CONNECTION("vault_connection"), 
    INFESTED("infested"), 
    ITEM_COBWEB("item_cobweb"), 
    DUST_PILLAR("dust_pillar", (Class<?>)BlockData.class), 
    BLOCK_CRUMBLE("block_crumble", (Class<?>)BlockData.class), 
    FIREFLY("firefly"), 
    TRAIL("trail", (Class<?>)Trail.class), 
    OMINOUS_SPAWNING("ominous_spawning"), 
    RAID_OMEN("raid_omen"), 
    TRIAL_OMEN("trial_omen"), 
    BLOCK_MARKER("block_marker", (Class<?>)BlockData.class), 
    COPPER_FIRE_FLAME("copper_fire_flame");
    
    private final NamespacedKey key;
    private final Class<?> dataType;
    
    private Particle(final String key) {
        this(key, Void.class);
    }
    
    private Particle(final String key, final Class<?> data) {
        if (key != null) {
            this.key = NamespacedKey.minecraft(key);
        }
        else {
            this.key = null;
        }
        this.dataType = data;
    }
    
    @NotNull
    public Class<?> getDataType() {
        return this.dataType;
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        if (this.key == null) {
            throw new UnsupportedOperationException("Cannot get key from legacy particle");
        }
        return this.key;
    }
    
    @NotNull
    public ParticleBuilder builder() {
        return new ParticleBuilder(this);
    }
    
    public static class DustOptions
    {
        private final Color color;
        private final float size;
        
        public DustOptions(@NotNull final Color color, final float size) {
            Preconditions.checkArgument(color != null, (Object)"color");
            this.color = color;
            this.size = size;
        }
        
        @NotNull
        public Color getColor() {
            return this.color;
        }
        
        public float getSize() {
            return this.size;
        }
    }
    
    public static class DustTransition extends DustOptions
    {
        private final Color toColor;
        
        public DustTransition(@NotNull final Color fromColor, @NotNull final Color toColor, final float size) {
            super(fromColor, size);
            Preconditions.checkArgument(toColor != null, (Object)"toColor");
            this.toColor = toColor;
        }
        
        @NotNull
        public Color getToColor() {
            return this.toColor;
        }
    }
    
    public static class Trail
    {
        private final Location target;
        private final Color color;
        private final int duration;
        
        public Trail(@NotNull final Location target, @NotNull final Color color, final int duration) {
            this.target = target;
            this.color = color;
            this.duration = duration;
        }
        
        @NotNull
        public Location getTarget() {
            return this.target;
        }
        
        @NotNull
        public Color getColor() {
            return this.color;
        }
        
        public int getDuration() {
            return this.duration;
        }
    }
    
    public static class Spell
    {
        private final Color color;
        private final float power;
        
        public Spell(@NotNull final Color color, final float power) {
            this.color = color;
            this.power = power;
        }
        
        @NotNull
        public Color getColor() {
            return this.color;
        }
        
        public float getPower() {
            return this.power;
        }
    }
}
