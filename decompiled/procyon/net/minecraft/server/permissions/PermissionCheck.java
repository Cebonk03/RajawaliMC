// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface PermissionCheck
{
    public static final Codec<PermissionCheck> CODEC = BuiltInRegistries.PERMISSION_CHECK_TYPE.byNameCodec().dispatch((Function<? super PermissionCheck, ? extends MapCodec<? extends PermissionCheck>>)PermissionCheck::codec, mapCodec -> mapCodec);
    
    boolean check(final PermissionSet p0);
    
    MapCodec<? extends PermissionCheck> codec();
    
    public static class AlwaysPass implements PermissionCheck
    {
        public static final AlwaysPass INSTANCE;
        public static final MapCodec<AlwaysPass> MAP_CODEC;
        
        private AlwaysPass() {
        }
        
        @Override
        public boolean check(final PermissionSet permissions) {
            return true;
        }
        
        @Override
        public MapCodec<AlwaysPass> codec() {
            return AlwaysPass.MAP_CODEC;
        }
        
        static {
            INSTANCE = new AlwaysPass();
            MAP_CODEC = MapCodec.unit(AlwaysPass.INSTANCE);
        }
    }
    
    record Require(Permission permission) implements PermissionCheck {
        public static final MapCodec<Require> MAP_CODEC;
        
        @Override
        public MapCodec<Require> codec() {
            return Require.MAP_CODEC;
        }
        
        @Override
        public boolean check(final PermissionSet permissions) {
            return permissions.hasPermission(this.permission);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Permission.CODEC.fieldOf("permission").forGetter(Require::permission)).apply(instance, Require::new));
        }
    }
}
