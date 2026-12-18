// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public enum TriState implements StringRepresentable
{
    TRUE("true"), 
    FALSE("false"), 
    DEFAULT("default");
    
    public static final Codec<TriState> CODEC;
    private final String name;
    
    private TriState(final String name) {
        this.name = name;
    }
    
    public static TriState from(final boolean value) {
        return value ? TriState.TRUE : TriState.FALSE;
    }
    
    public boolean toBoolean(final boolean defaultValue) {
        return switch (this.ordinal()) {
            case 0 -> true;
            case 1 -> false;
            default -> defaultValue;
        };
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        CODEC = Codec.either(Codec.BOOL, StringRepresentable.fromEnum(TriState::values)).xmap(either -> either.map(TriState::from, Function.identity()), triState -> {
            switch (triState.ordinal()) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    Either.left(true);
                    break;
                }
                case 1: {
                    Either.left(false);
                    break;
                }
                case 2: {
                    Either.right(triState);
                    break;
                }
            }
            return;
        });
    }
}
