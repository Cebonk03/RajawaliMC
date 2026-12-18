// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gamerules;

import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.util.Locale;
import java.util.List;
import net.minecraft.resources.Identifier;

record GameRuleCategory(Identifier id) {
    private static final List<GameRuleCategory> SORT_ORDER;
    public static final GameRuleCategory PLAYER;
    public static final GameRuleCategory MOBS;
    public static final GameRuleCategory SPAWNING;
    public static final GameRuleCategory DROPS;
    public static final GameRuleCategory UPDATES;
    public static final GameRuleCategory CHAT;
    public static final GameRuleCategory MISC;
    
    public Identifier getDescriptionId() {
        return this.id;
    }
    
    private static GameRuleCategory register(final String name) {
        return register(Identifier.withDefaultNamespace(name));
    }
    
    public static GameRuleCategory register(final Identifier id) {
        final GameRuleCategory gameRuleCategory = new GameRuleCategory(id);
        if (GameRuleCategory.SORT_ORDER.contains(gameRuleCategory)) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Category '%s' is already registered.", id));
        }
        GameRuleCategory.SORT_ORDER.add(gameRuleCategory);
        return gameRuleCategory;
    }
    
    public MutableComponent label() {
        return Component.translatable(this.id.toLanguageKey("gamerule.category"));
    }
    
    static {
        SORT_ORDER = new ArrayList<GameRuleCategory>();
        PLAYER = register("player");
        MOBS = register("mobs");
        SPAWNING = register("spawning");
        DROPS = register("drops");
        UPDATES = register("updates");
        CHAT = register("chat");
        MISC = register("misc");
    }
}
