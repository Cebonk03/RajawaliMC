// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.item.Items;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import java.util.Map;
import net.minecraft.resources.ResourceKey;

public class DecoratedPotPatterns
{
    public static final ResourceKey<DecoratedPotPattern> BLANK;
    public static final ResourceKey<DecoratedPotPattern> ANGLER;
    public static final ResourceKey<DecoratedPotPattern> ARCHER;
    public static final ResourceKey<DecoratedPotPattern> ARMS_UP;
    public static final ResourceKey<DecoratedPotPattern> BLADE;
    public static final ResourceKey<DecoratedPotPattern> BREWER;
    public static final ResourceKey<DecoratedPotPattern> BURN;
    public static final ResourceKey<DecoratedPotPattern> DANGER;
    public static final ResourceKey<DecoratedPotPattern> EXPLORER;
    public static final ResourceKey<DecoratedPotPattern> FLOW;
    public static final ResourceKey<DecoratedPotPattern> FRIEND;
    public static final ResourceKey<DecoratedPotPattern> GUSTER;
    public static final ResourceKey<DecoratedPotPattern> HEART;
    public static final ResourceKey<DecoratedPotPattern> HEARTBREAK;
    public static final ResourceKey<DecoratedPotPattern> HOWL;
    public static final ResourceKey<DecoratedPotPattern> MINER;
    public static final ResourceKey<DecoratedPotPattern> MOURNER;
    public static final ResourceKey<DecoratedPotPattern> PLENTY;
    public static final ResourceKey<DecoratedPotPattern> PRIZE;
    public static final ResourceKey<DecoratedPotPattern> SCRAPE;
    public static final ResourceKey<DecoratedPotPattern> SHEAF;
    public static final ResourceKey<DecoratedPotPattern> SHELTER;
    public static final ResourceKey<DecoratedPotPattern> SKULL;
    public static final ResourceKey<DecoratedPotPattern> SNORT;
    private static final Map<Item, ResourceKey<DecoratedPotPattern>> ITEM_TO_POT_TEXTURE;
    
    public static ResourceKey<DecoratedPotPattern> getPatternFromItem(final Item item) {
        return DecoratedPotPatterns.ITEM_TO_POT_TEXTURE.get(item);
    }
    
    private static ResourceKey<DecoratedPotPattern> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<DecoratedPotPattern>>)Registries.DECORATED_POT_PATTERN, Identifier.withDefaultNamespace(name));
    }
    
    public static DecoratedPotPattern bootstrap(final Registry<DecoratedPotPattern> registry) {
        register(registry, DecoratedPotPatterns.ANGLER, "angler_pottery_pattern");
        register(registry, DecoratedPotPatterns.ARCHER, "archer_pottery_pattern");
        register(registry, DecoratedPotPatterns.ARMS_UP, "arms_up_pottery_pattern");
        register(registry, DecoratedPotPatterns.BLADE, "blade_pottery_pattern");
        register(registry, DecoratedPotPatterns.BREWER, "brewer_pottery_pattern");
        register(registry, DecoratedPotPatterns.BURN, "burn_pottery_pattern");
        register(registry, DecoratedPotPatterns.DANGER, "danger_pottery_pattern");
        register(registry, DecoratedPotPatterns.EXPLORER, "explorer_pottery_pattern");
        register(registry, DecoratedPotPatterns.FLOW, "flow_pottery_pattern");
        register(registry, DecoratedPotPatterns.FRIEND, "friend_pottery_pattern");
        register(registry, DecoratedPotPatterns.GUSTER, "guster_pottery_pattern");
        register(registry, DecoratedPotPatterns.HEART, "heart_pottery_pattern");
        register(registry, DecoratedPotPatterns.HEARTBREAK, "heartbreak_pottery_pattern");
        register(registry, DecoratedPotPatterns.HOWL, "howl_pottery_pattern");
        register(registry, DecoratedPotPatterns.MINER, "miner_pottery_pattern");
        register(registry, DecoratedPotPatterns.MOURNER, "mourner_pottery_pattern");
        register(registry, DecoratedPotPatterns.PLENTY, "plenty_pottery_pattern");
        register(registry, DecoratedPotPatterns.PRIZE, "prize_pottery_pattern");
        register(registry, DecoratedPotPatterns.SCRAPE, "scrape_pottery_pattern");
        register(registry, DecoratedPotPatterns.SHEAF, "sheaf_pottery_pattern");
        register(registry, DecoratedPotPatterns.SHELTER, "shelter_pottery_pattern");
        register(registry, DecoratedPotPatterns.SKULL, "skull_pottery_pattern");
        register(registry, DecoratedPotPatterns.SNORT, "snort_pottery_pattern");
        return register(registry, DecoratedPotPatterns.BLANK, "decorated_pot_side");
    }
    
    private static DecoratedPotPattern register(final Registry<DecoratedPotPattern> registry, final ResourceKey<DecoratedPotPattern> key, final String assetId) {
        return Registry.register(registry, key, new DecoratedPotPattern(Identifier.withDefaultNamespace(assetId)));
    }
    
    static {
        BLANK = create("blank");
        ANGLER = create("angler");
        ARCHER = create("archer");
        ARMS_UP = create("arms_up");
        BLADE = create("blade");
        BREWER = create("brewer");
        BURN = create("burn");
        DANGER = create("danger");
        EXPLORER = create("explorer");
        FLOW = create("flow");
        FRIEND = create("friend");
        GUSTER = create("guster");
        HEART = create("heart");
        HEARTBREAK = create("heartbreak");
        HOWL = create("howl");
        MINER = create("miner");
        MOURNER = create("mourner");
        PLENTY = create("plenty");
        PRIZE = create("prize");
        SCRAPE = create("scrape");
        SHEAF = create("sheaf");
        SHELTER = create("shelter");
        SKULL = create("skull");
        SNORT = create("snort");
        ITEM_TO_POT_TEXTURE = Map.ofEntries(Map.entry(Items.BRICK, DecoratedPotPatterns.BLANK), Map.entry(Items.ANGLER_POTTERY_SHERD, DecoratedPotPatterns.ANGLER), Map.entry(Items.ARCHER_POTTERY_SHERD, DecoratedPotPatterns.ARCHER), Map.entry(Items.ARMS_UP_POTTERY_SHERD, DecoratedPotPatterns.ARMS_UP), Map.entry(Items.BLADE_POTTERY_SHERD, DecoratedPotPatterns.BLADE), Map.entry(Items.BREWER_POTTERY_SHERD, DecoratedPotPatterns.BREWER), Map.entry(Items.BURN_POTTERY_SHERD, DecoratedPotPatterns.BURN), Map.entry(Items.DANGER_POTTERY_SHERD, DecoratedPotPatterns.DANGER), Map.entry(Items.EXPLORER_POTTERY_SHERD, DecoratedPotPatterns.EXPLORER), Map.entry(Items.FLOW_POTTERY_SHERD, DecoratedPotPatterns.FLOW), Map.entry(Items.FRIEND_POTTERY_SHERD, DecoratedPotPatterns.FRIEND), Map.entry(Items.GUSTER_POTTERY_SHERD, DecoratedPotPatterns.GUSTER), Map.entry(Items.HEART_POTTERY_SHERD, DecoratedPotPatterns.HEART), Map.entry(Items.HEARTBREAK_POTTERY_SHERD, DecoratedPotPatterns.HEARTBREAK), Map.entry(Items.HOWL_POTTERY_SHERD, DecoratedPotPatterns.HOWL), Map.entry(Items.MINER_POTTERY_SHERD, DecoratedPotPatterns.MINER), Map.entry(Items.MOURNER_POTTERY_SHERD, DecoratedPotPatterns.MOURNER), Map.entry(Items.PLENTY_POTTERY_SHERD, DecoratedPotPatterns.PLENTY), Map.entry(Items.PRIZE_POTTERY_SHERD, DecoratedPotPatterns.PRIZE), Map.entry(Items.SCRAPE_POTTERY_SHERD, DecoratedPotPatterns.SCRAPE), Map.entry(Items.SHEAF_POTTERY_SHERD, DecoratedPotPatterns.SHEAF), Map.entry(Items.SHELTER_POTTERY_SHERD, DecoratedPotPatterns.SHELTER), Map.entry(Items.SKULL_POTTERY_SHERD, DecoratedPotPatterns.SKULL), Map.entry(Items.SNORT_POTTERY_SHERD, DecoratedPotPatterns.SNORT));
    }
}
