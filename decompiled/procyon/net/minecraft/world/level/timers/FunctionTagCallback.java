// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.timers;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

record FunctionTagCallback(Identifier tagId) implements TimerCallback<MinecraftServer> {
    public static final MapCodec<FunctionTagCallback> CODEC;
    
    @Override
    public void handle(final MinecraftServer server, final TimerQueue<MinecraftServer> manager, final long gameTime) {
        final ServerFunctionManager functions = server.getFunctions();
        for (final CommandFunction<CommandSourceStack> commandFunction : functions.getTag(this.tagId)) {
            functions.execute(commandFunction, functions.getGameLoopSender());
        }
    }
    
    @Override
    public MapCodec<FunctionTagCallback> codec() {
        return FunctionTagCallback.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("Name").forGetter(FunctionTagCallback::tagId)).apply(instance, FunctionTagCallback::new));
    }
}
