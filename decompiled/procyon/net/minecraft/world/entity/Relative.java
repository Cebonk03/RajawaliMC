// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.Iterator;
import java.util.EnumSet;
import java.util.Collection;
import java.util.HashSet;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Set;

public enum Relative
{
    X(0), 
    Y(1), 
    Z(2), 
    Y_ROT(3), 
    X_ROT(4), 
    DELTA_X(5), 
    DELTA_Y(6), 
    DELTA_Z(7), 
    ROTATE_DELTA(8);
    
    public static final Set<Relative> ALL;
    public static final Set<Relative> ROTATION;
    public static final Set<Relative> DELTA;
    public static final StreamCodec<ByteBuf, Set<Relative>> SET_STREAM_CODEC;
    private final int bit;
    
    @SafeVarargs
    public static Set<Relative> union(final Set<Relative>... sets) {
        final HashSet<Relative> set = new HashSet<Relative>();
        for (final Set<Relative> set2 : sets) {
            set.addAll((Collection<?>)set2);
        }
        return set;
    }
    
    public static Set<Relative> rotation(final boolean yRelative, final boolean xRelative) {
        final Set<Relative> set = EnumSet.noneOf(Relative.class);
        if (yRelative) {
            set.add(Relative.Y_ROT);
        }
        if (xRelative) {
            set.add(Relative.X_ROT);
        }
        return set;
    }
    
    public static Set<Relative> position(final boolean xRelative, final boolean yRelative, final boolean zRelative) {
        final Set<Relative> set = EnumSet.noneOf(Relative.class);
        if (xRelative) {
            set.add(Relative.X);
        }
        if (yRelative) {
            set.add(Relative.Y);
        }
        if (zRelative) {
            set.add(Relative.Z);
        }
        return set;
    }
    
    public static Set<Relative> direction(final boolean xRelative, final boolean yRelative, final boolean zRelative) {
        final Set<Relative> set = EnumSet.noneOf(Relative.class);
        if (xRelative) {
            set.add(Relative.DELTA_X);
        }
        if (yRelative) {
            set.add(Relative.DELTA_Y);
        }
        if (zRelative) {
            set.add(Relative.DELTA_Z);
        }
        return set;
    }
    
    private Relative(final int bit) {
        this.bit = bit;
    }
    
    private int getMask() {
        return 1 << this.bit;
    }
    
    private boolean isSet(final int data) {
        return (data & this.getMask()) == this.getMask();
    }
    
    public static Set<Relative> unpack(final int data) {
        final Set<Relative> set = EnumSet.noneOf(Relative.class);
        for (final Relative relative : values()) {
            if (relative.isSet(data)) {
                set.add(relative);
            }
        }
        return set;
    }
    
    public static int pack(final Set<Relative> relatives) {
        int i = 0;
        for (final Relative relative : relatives) {
            i |= relative.getMask();
        }
        return i;
    }
    
    static {
        ALL = Set.of(values());
        ROTATION = Set.of(Relative.X_ROT, Relative.Y_ROT);
        DELTA = Set.of(Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z, Relative.ROTATE_DELTA);
        SET_STREAM_CODEC = ByteBufCodecs.INT.map((Function<? super Integer, ? extends Set<Relative>>)Relative::unpack, (Function<? super Set<Relative>, ? extends Integer>)Relative::pack);
    }
}
