// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface Permission
{
    public static final Codec<Permission> FULL_CODEC = BuiltInRegistries.PERMISSION_TYPE.byNameCodec().dispatch((Function<? super Permission, ? extends MapCodec<? extends Permission>>)Permission::codec, mapCodec -> mapCodec);
    public static final Codec<Permission> CODEC = Codec.either(Permission.FULL_CODEC, Identifier.CODEC).xmap(either -> either.map(permission -> permission, Atom::create), permission -> {
        App<Either.Mu<R>, L> app;
        if (permission instanceof final Atom atom) {
            app = (App<Either.Mu<R>, L>)Either.right(atom.id());
        }
        else {
            app = (App<Either.Mu<R>, L>)Either.left(permission);
        }
        return app;
    });
    
    MapCodec<? extends Permission> codec();
    
    record Atom(Identifier id) implements Permission {
        public static final MapCodec<Atom> MAP_CODEC;
        
        @Override
        public MapCodec<Atom> codec() {
            return Atom.MAP_CODEC;
        }
        
        public static Atom create(final String name) {
            return create(Identifier.withDefaultNamespace(name));
        }
        
        public static Atom create(final Identifier id) {
            return new Atom(id);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(Atom::id)).apply(instance, Atom::new));
        }
    }
    
    record HasCommandLevel(PermissionLevel level) implements Permission {
        public static final MapCodec<HasCommandLevel> MAP_CODEC;
        
        @Override
        public MapCodec<HasCommandLevel> codec() {
            return HasCommandLevel.MAP_CODEC;
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PermissionLevel.CODEC.fieldOf("level").forGetter(HasCommandLevel::level)).apply(instance, HasCommandLevel::new));
        }
    }
}
