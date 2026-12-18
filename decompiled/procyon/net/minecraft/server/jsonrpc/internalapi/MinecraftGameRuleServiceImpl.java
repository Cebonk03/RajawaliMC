// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import java.util.stream.Stream;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.dedicated.DedicatedServer;

public class MinecraftGameRuleServiceImpl implements MinecraftGameRuleService
{
    private final DedicatedServer server;
    private final GameRules gameRules;
    private final JsonRpcLogger jsonrpcLogger;
    
    public MinecraftGameRuleServiceImpl(final DedicatedServer server, final JsonRpcLogger jsonrpcLogger) {
        this.server = server;
        this.gameRules = server.getWorldData().getGameRules();
        this.jsonrpcLogger = jsonrpcLogger;
    }
    
    @Override
    public <T> GameRulesService.GameRuleUpdate<T> updateGameRule(final GameRulesService.GameRuleUpdate<T> update, final ClientInfo client) {
        final GameRule<T> gameRule = update.gameRule();
        final T object = this.gameRules.get(gameRule);
        final T object2 = update.value();
        this.gameRules.set(gameRule, object2, this.server.overworld());
        this.jsonrpcLogger.log(client, "Game rule '{}' updated from '{}' to '{}'", gameRule.id(), gameRule.serialize(object), gameRule.serialize(object2));
        return update;
    }
    
    @Override
    public <T> GameRulesService.GameRuleUpdate<T> getTypedRule(final GameRule<T> rule, final T value) {
        return new GameRulesService.GameRuleUpdate<T>(rule, value);
    }
    
    @Override
    public Stream<GameRule<?>> getAvailableGameRules() {
        return this.gameRules.availableRules();
    }
    
    @Override
    public <T> T getRuleValue(final GameRule<T> rule) {
        return this.gameRules.get(rule);
    }
}
