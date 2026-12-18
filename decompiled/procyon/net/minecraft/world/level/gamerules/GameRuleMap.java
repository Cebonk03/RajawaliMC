// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gamerules;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Objects;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.Set;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import com.mojang.serialization.Codec;

public final class GameRuleMap
{
    public static final Codec<GameRuleMap> CODEC;
    private final Reference2ObjectMap<GameRule<?>, Object> map;
    private final Object[] idAccess;
    
    GameRuleMap(final Reference2ObjectMap<GameRule<?>, Object> map) {
        this.map = map;
        this.idAccess = new Object[GameRule.LAST_GAMERULE_INDEX];
        for (final Map.Entry<GameRule<?>, Object> entry : map.entrySet()) {
            this.idAccess[entry.getKey().gameRuleIndex] = entry.getValue();
        }
    }
    
    private static GameRuleMap ofTrusted(final Map<GameRule<?>, Object> rules) {
        return new GameRuleMap(new Reference2ObjectOpenHashMap<GameRule<?>, Object>(rules));
    }
    
    public static GameRuleMap of() {
        return new GameRuleMap(new Reference2ObjectOpenHashMap<GameRule<?>, Object>());
    }
    
    public static GameRuleMap of(final Stream<GameRule<?>> rules) {
        final Reference2ObjectOpenHashMap<GameRule<?>, Object> map = new Reference2ObjectOpenHashMap<GameRule<?>, Object>();
        rules.forEach(gameRule -> map.put(gameRule, gameRule.defaultValue()));
        return new GameRuleMap(map);
    }
    
    public static GameRuleMap copyOf(final GameRuleMap rules) {
        return new GameRuleMap(new Reference2ObjectOpenHashMap<GameRule<?>, Object>(rules.map));
    }
    
    public boolean has(final GameRule<?> rule) {
        return this.idAccess[rule.gameRuleIndex] != null;
    }
    
    public <T> T get(final GameRule<T> rule) {
        return (T)this.idAccess[rule.gameRuleIndex];
    }
    
    public <T> void set(final GameRule<T> rule, final T value) {
        this.map.put(rule, value);
        this.idAccess[rule.gameRuleIndex] = value;
    }
    
    public <T> T remove(final GameRule<T> rule) {
        this.idAccess[rule.gameRuleIndex] = null;
        return (T)this.map.remove(rule);
    }
    
    public Set<GameRule<?>> keySet() {
        return this.map.keySet();
    }
    
    public int size() {
        return this.map.size();
    }
    
    @Override
    public String toString() {
        return this.map.toString();
    }
    
    public GameRuleMap withOther(final GameRuleMap rules) {
        final GameRuleMap gameRuleMap = copyOf(this);
        gameRuleMap.setFromIf(rules, gameRule -> true);
        return gameRuleMap;
    }
    
    public void setFromIf(final GameRuleMap rules, final Predicate<GameRule<?>> predicate) {
        for (final GameRule<?> gameRule : rules.keySet()) {
            if (predicate.test(gameRule)) {
                setGameRule(rules, gameRule, this);
            }
        }
    }
    
    private static <T> void setGameRule(final GameRuleMap from, final GameRule<T> rule, final GameRuleMap to) {
        to.set(rule, (T)Objects.requireNonNull((T)from.get((GameRule<T>)rule)));
    }
    
    private Reference2ObjectMap<GameRule<?>, Object> map() {
        return this.map;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other == this) {
            return true;
        }
        if (other != null && other.getClass() == this.getClass()) {
            final GameRuleMap gameRuleMap = (GameRuleMap)other;
            return Objects.equals(this.map, gameRuleMap.map);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.map);
    }
    
    static {
        CODEC = Codec.dispatchedMap(BuiltInRegistries.GAME_RULE.byNameCodec(), GameRule::valueCodec).xmap((Function<? super Map<GameRule<?>, Object>, ? extends GameRuleMap>)GameRuleMap::ofTrusted, (Function<? super GameRuleMap, ? extends Map<GameRule<?>, Object>>)GameRuleMap::map);
    }
    
    public static class Builder
    {
        final Reference2ObjectMap<GameRule<?>, Object> map;
        
        public Builder() {
            this.map = new Reference2ObjectOpenHashMap<GameRule<?>, Object>();
        }
        
        public <T> Builder set(final GameRule<T> rule, final T value) {
            this.map.put(rule, value);
            return this;
        }
        
        public GameRuleMap build() {
            return new GameRuleMap(this.map);
        }
    }
}
