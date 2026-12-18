/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import io.papermc.paper.util.KeepAlive;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.level.ClientInformation;

public record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation, boolean transferred, @Nullable String brandName, Set<String> channels, KeepAlive keepAlive) {
    private static transient /* synthetic */ String RHgzMJKvSr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static CommonListenerCookie createInitial(GameProfile gameProfile, boolean transferred) {
        return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault(), transferred, null, new HashSet<String>(), new KeepAlive());
    }
}

