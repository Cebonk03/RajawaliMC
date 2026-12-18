// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.util.HashSet;
import io.papermc.paper.util.KeepAlive;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.level.ClientInformation;
import com.mojang.authlib.GameProfile;

record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation, boolean transferred, @Nullable String brandName, Set<String> channels, KeepAlive keepAlive) {
    public static CommonListenerCookie createInitial(final GameProfile gameProfile, final boolean transferred) {
        return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault(), transferred, null, new HashSet<String>(), new KeepAlive());
    }
    
    @Nullable
    public String brandName() {
        return this.brandName;
    }
}
