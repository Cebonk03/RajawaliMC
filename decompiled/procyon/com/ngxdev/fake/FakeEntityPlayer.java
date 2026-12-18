// 
// Decompiled by Procyon v0.6.0
// 

package com.ngxdev.fake;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;

public class FakeEntityPlayer extends ServerPlayer
{
    public FakeEntityPlayer(final GameProfile profile) {
        this(profile, MinecraftServer.getServer().getLevel(Level.SPOOF));
    }
    
    public FakeEntityPlayer(final GameProfile profile, final ServerLevel level) {
        super(MinecraftServer.getServer(), level, profile, ClientInformation.createDefault());
        this.connection = new FakePlayerConnection(MinecraftServer.getServer(), new FakeNetworkManager(), this);
    }
}
