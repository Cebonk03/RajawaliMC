// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.io.Serializable;
import org.bukkit.NamespacedKey;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import com.mojang.serialization.DataResult;
import java.util.function.BiFunction;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.util.Holderable;
import org.bukkit.GameRule;

@NullMarked
public class CraftGameRule<T> extends GameRule<T> implements Holderable<net.minecraft.world.level.gamerules.GameRule<T>>
{
    public static final BiFunction<String, DataResult.Error<?>, IllegalArgumentException> INVALID_VALUE;
    private final Holder<net.minecraft.world.level.gamerules.GameRule<T>> holder;
    
    public static <T> GameRule<T> minecraftToBukkit(final net.minecraft.world.level.gamerules.GameRule<T> minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, (ResourceKey<? extends Registry<net.minecraft.world.level.gamerules.GameRule<T>>>)Registries.GAME_RULE);
    }
    
    public static <T> net.minecraft.world.level.gamerules.GameRule<T> bukkitToMinecraft(final GameRule<T> bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public CraftGameRule(final Holder<net.minecraft.world.level.gamerules.GameRule<?>> holder) {
        this.holder = (Holder<net.minecraft.world.level.gamerules.GameRule<T>>)holder;
    }
    
    public static <LEGACY, MODERN> GameRule<LEGACY> wrap(final GameRule<MODERN> rule, final Function<LEGACY, MODERN> fromLegacyToModern, final Function<MODERN, LEGACY> toLegacyFromModern, final Class<LEGACY> legacyClass) {
        return (GameRule<LEGACY>)new LegacyGameRuleWrapper(((CraftGameRule)rule).getHolder(), (Function<Object, Object>)fromLegacyToModern, (Function<Object, Object>)toLegacyFromModern, (Class<Object>)legacyClass);
    }
    
    @Override
    public Holder<net.minecraft.world.level.gamerules.GameRule<T>> getHolder() {
        return this.holder;
    }
    
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @Override
    public int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return super.implEquals(obj);
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
    
    @Override
    public String getName() {
        return this.holder.getRegisteredName();
    }
    
    @Override
    public Class<T> getType() {
        return switch (this.getHandle().gameRuleType()) {
            default -> throw new MatchException(null, null);
            case INT -> Integer.class;
            case BOOL -> Boolean.class;
        };
    }
    
    @Override
    public String translationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    static {
        INVALID_VALUE = ((value, error) -> {
            new IllegalArgumentException("Invalid value: %s (%s)".formatted(value, error.message()));
            return;
        });
    }
    
    public static class LegacyGameRuleWrapper<LEGACY, MODERN> extends CraftGameRule<LEGACY>
    {
        private final Class<LEGACY> typeOverride;
        private final Function<LEGACY, MODERN> fromLegacyToModern;
        private final Function<MODERN, LEGACY> toLegacyFromModern;
        
        public LegacyGameRuleWrapper(final Holder<net.minecraft.world.level.gamerules.GameRule<?>> holder, final Function<LEGACY, MODERN> fromLegacyToModern, final Function<MODERN, LEGACY> toLegacyFromModern, final Class<LEGACY> typeOverride) {
            super(holder);
            this.fromLegacyToModern = fromLegacyToModern;
            this.toLegacyFromModern = toLegacyFromModern;
            this.typeOverride = typeOverride;
        }
        
        public Function<LEGACY, MODERN> getFromLegacyToModern() {
            return this.fromLegacyToModern;
        }
        
        public Function<MODERN, LEGACY> getToLegacyFromModern() {
            return this.toLegacyFromModern;
        }
        
        @Override
        public Class<LEGACY> getType() {
            return this.typeOverride;
        }
    }
}
