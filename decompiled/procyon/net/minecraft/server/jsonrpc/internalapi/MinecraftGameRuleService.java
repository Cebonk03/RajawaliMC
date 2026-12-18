// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import java.util.stream.Stream;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.GameRulesService;

public interface MinecraftGameRuleService
{
     <T> GameRulesService.GameRuleUpdate<T> updateGameRule(final GameRulesService.GameRuleUpdate<T> p0, final ClientInfo p1);
    
     <T> T getRuleValue(final GameRule<T> p0);
    
     <T> GameRulesService.GameRuleUpdate<T> getTypedRule(final GameRule<T> p0, final T p1);
    
    Stream<GameRule<?>> getAvailableGameRules();
}
