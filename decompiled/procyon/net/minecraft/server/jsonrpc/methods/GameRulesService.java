// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.gamerules.GameRuleType;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.world.level.gamerules.GameRule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class GameRulesService
{
    public static List<GameRuleUpdate<?>> get(final MinecraftApi api) {
        final List<GameRuleUpdate<?>> list = new ArrayList<GameRuleUpdate<?>>();
        api.gameRuleService().getAvailableGameRules().forEach(gameRule -> addGameRule(api, (GameRule<Object>)gameRule, list));
        return list;
    }
    
    private static <T> void addGameRule(final MinecraftApi api, final GameRule<T> rule, final List<GameRuleUpdate<?>> updates) {
        final T ruleValue = api.gameRuleService().getRuleValue(rule);
        updates.add(getTypedRule(api, (GameRule<?>)rule, Objects.requireNonNull((T)ruleValue)));
    }
    
    public static <T> GameRuleUpdate<T> getTypedRule(final MinecraftApi api, final GameRule<T> rule, final T value) {
        return api.gameRuleService().getTypedRule(rule, value);
    }
    
    public static <T> GameRuleUpdate<T> update(final MinecraftApi api, final GameRuleUpdate<T> update, final ClientInfo client) {
        return api.gameRuleService().updateGameRule(update, client);
    }
    
    record GameRuleUpdate<T>(GameRule<T> gameRule, T value) {
        public static final Codec<GameRuleUpdate<?>> TYPED_CODEC;
        public static final Codec<GameRuleUpdate<?>> CODEC;
        
        private static <T> MapCodec<? extends GameRuleUpdate<T>> getValueCodec(final GameRule<T> gameRule) {
            return gameRule.valueCodec().fieldOf("value").xmap(object -> new GameRuleUpdate(gameRule, object), (Function<? super GameRuleUpdate<T>, ? extends T>)GameRuleUpdate::value);
        }
        
        private static <T> MapCodec<? extends GameRuleUpdate<T>> getValueAndTypeCodec(final GameRule<T> gameRule) {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(StringRepresentable.fromEnum(GameRuleType::values).fieldOf("type").forGetter(gameRuleUpdate -> gameRuleUpdate.gameRule.gameRuleType()), gameRule.valueCodec().fieldOf("value").forGetter(GameRuleUpdate::value)).apply(instance, (gameRuleType, object) -> getUntypedRule(gameRule, gameRuleType, object)));
        }
        
        private static <T> GameRuleUpdate<T> getUntypedRule(final GameRule<T> gameRule, final GameRuleType type, final T value) {
            if (gameRule.gameRuleType() != type) {
                throw new InvalidParameterJsonRpcException("Stated type \"" + String.valueOf(type) + "\" mismatches with actual type \"" + String.valueOf(gameRule.gameRuleType()) + "\" of gamerule \"" + gameRule.id());
            }
            return new GameRuleUpdate<T>(gameRule, value);
        }
        
        static {
            TYPED_CODEC = BuiltInRegistries.GAME_RULE.byNameCodec().dispatch("key", (Function<? super GameRuleUpdate<?>, ? extends GameRule<?>>)GameRuleUpdate::gameRule, (Function<? super GameRule<?>, ? extends MapCodec<? extends GameRuleUpdate<?>>>)GameRuleUpdate::getValueAndTypeCodec);
            CODEC = BuiltInRegistries.GAME_RULE.byNameCodec().dispatch("key", (Function<? super GameRuleUpdate<?>, ? extends GameRule<?>>)GameRuleUpdate::gameRule, (Function<? super GameRule<?>, ? extends MapCodec<? extends GameRuleUpdate<?>>>)GameRuleUpdate::getValueCodec);
        }
    }
}
