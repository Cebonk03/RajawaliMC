// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;

public enum ChatVisiblity
{
    FULL(0, "options.chat.visibility.full"), 
    SYSTEM(1, "options.chat.visibility.system"), 
    HIDDEN(2, "options.chat.visibility.hidden");
    
    private static final IntFunction<ChatVisiblity> BY_ID;
    public static final Codec<ChatVisiblity> LEGACY_CODEC;
    private final int id;
    private final Component caption;
    
    private ChatVisiblity(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }
    
    public Component caption() {
        return this.caption;
    }
    
    static {
        BY_ID = ByIdMap.continuous(chatVisiblity -> chatVisiblity.id, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        final PrimitiveCodec<Integer> int1 = Codec.INT;
        final IntFunction<ChatVisiblity> by_ID = ChatVisiblity.BY_ID;
        Objects.requireNonNull(by_ID);
        LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, chatVisiblity -> chatVisiblity.id);
    }
}
