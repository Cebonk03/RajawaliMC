// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum PermissionLevel implements StringRepresentable
{
    ALL("all", 0), 
    MODERATORS("moderators", 1), 
    GAMEMASTERS("gamemasters", 2), 
    ADMINS("admins", 3), 
    OWNERS("owners", 4);
    
    public static final Codec<PermissionLevel> CODEC;
    private static final IntFunction<PermissionLevel> BY_ID;
    public static final Codec<PermissionLevel> INT_CODEC;
    private final String name;
    private final int id;
    
    private PermissionLevel(final String name, final int id) {
        this.name = name;
        this.id = id;
    }
    
    public boolean isEqualOrHigherThan(final PermissionLevel level) {
        return this.id >= level.id;
    }
    
    public static PermissionLevel byId(final int id) {
        return PermissionLevel.BY_ID.apply(id);
    }
    
    public int id() {
        return this.id;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(PermissionLevel::values);
        BY_ID = ByIdMap.continuous(permissionLevel -> permissionLevel.id, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
        final PrimitiveCodec<Integer> int1 = Codec.INT;
        final IntFunction<PermissionLevel> by_ID = PermissionLevel.BY_ID;
        Objects.requireNonNull(by_ID);
        INT_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, permissionLevel -> permissionLevel.id);
    }
}
