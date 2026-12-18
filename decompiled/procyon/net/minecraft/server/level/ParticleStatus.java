// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;

public enum ParticleStatus
{
    ALL(0, "options.particles.all"), 
    DECREASED(1, "options.particles.decreased"), 
    MINIMAL(2, "options.particles.minimal");
    
    private static final IntFunction<ParticleStatus> BY_ID;
    public static final Codec<ParticleStatus> LEGACY_CODEC;
    private final int id;
    private final Component caption;
    
    private ParticleStatus(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }
    
    public Component caption() {
        return this.caption;
    }
    
    static {
        BY_ID = ByIdMap.continuous(particleStatus -> particleStatus.id, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        final PrimitiveCodec<Integer> int1 = Codec.INT;
        final IntFunction<ParticleStatus> by_ID = ParticleStatus.BY_ID;
        Objects.requireNonNull(by_ID);
        LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, particleStatus -> particleStatus.id);
    }
}
