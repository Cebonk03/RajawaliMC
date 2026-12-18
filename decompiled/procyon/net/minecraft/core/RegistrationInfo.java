// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.Optional;

record RegistrationInfo(Optional<KnownPack> knownPackInfo, Lifecycle lifecycle) {
    public static final RegistrationInfo BUILT_IN;
    
    static {
        BUILT_IN = new RegistrationInfo(Optional.empty(), Lifecycle.stable());
    }
}
