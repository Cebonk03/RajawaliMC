/*
 * Decompiled with CFR 0.152.
 */
package com.ngxdev.fake;

import com.mojang.authlib.GameProfile;
import com.ngxdev.fake.FakeNetworkManager;
import com.ngxdev.fake.FakePlayerConnection;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class FakeEntityPlayer
extends ServerPlayer {
    private static transient /* synthetic */ String ZIwVACctQM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FakeEntityPlayer(GameProfile profile) {
        this(profile, MinecraftServer.getServer().getLevel(Level.SPOOF));
    }

    public FakeEntityPlayer(GameProfile profile, ServerLevel level) {
        super(MinecraftServer.getServer(), level, profile, ClientInformation.createDefault());
        this.connection = new FakePlayerConnection(MinecraftServer.getServer(), (Connection)new FakeNetworkManager(), this);
    }
}

