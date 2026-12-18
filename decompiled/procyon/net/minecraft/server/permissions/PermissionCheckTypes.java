// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;

public class PermissionCheckTypes
{
    public static MapCodec<? extends PermissionCheck> bootstrap(final Registry<MapCodec<? extends PermissionCheck>> registry) {
        Registry.register(registry, Identifier.withDefaultNamespace("always_pass"), PermissionCheck.AlwaysPass.MAP_CODEC);
        return Registry.register(registry, Identifier.withDefaultNamespace("require"), PermissionCheck.Require.MAP_CODEC);
    }
}
