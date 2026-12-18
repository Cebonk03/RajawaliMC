// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.timers;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.MinecraftServer;

public class TimerCallbacks<C>
{
    public static final TimerCallbacks<MinecraftServer> SERVER_CALLBACKS;
    private final ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends TimerCallback<C>>> idMapper;
    private final Codec<TimerCallback<C>> codec;
    
    public TimerCallbacks() {
        this.idMapper = new ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends TimerCallback<C>>>();
        this.codec = this.idMapper.codec(Identifier.CODEC).dispatch("Type", (Function<? super TimerCallback<C>, ? extends MapCodec<? extends TimerCallback<C>>>)TimerCallback::codec, (Function<? super MapCodec<? extends TimerCallback<C>>, ? extends MapCodec<? extends TimerCallback<C>>>)Function.identity());
    }
    
    public TimerCallbacks<C> register(final Identifier name, final MapCodec<? extends TimerCallback<C>> codec) {
        this.idMapper.put(name, codec);
        return this;
    }
    
    public Codec<TimerCallback<C>> codec() {
        return this.codec;
    }
    
    static {
        SERVER_CALLBACKS = new TimerCallbacks<MinecraftServer>().register(Identifier.withDefaultNamespace("function"), FunctionCallback.CODEC).register(Identifier.withDefaultNamespace("function_tag"), FunctionTagCallback.CODEC);
    }
}
