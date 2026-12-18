package com.ngxdev.fake;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class FakeEntityPlayer extends ServerPlayer {
   public FakeEntityPlayer(GameProfile profile) {
      this(profile, MinecraftServer.getServer().getLevel(Level.SPOOF));
   }

   public FakeEntityPlayer(GameProfile profile, ServerLevel level) {
      super(MinecraftServer.getServer(), level, profile, ClientInformation.createDefault());
      this.connection = new FakePlayerConnection(MinecraftServer.getServer(), new FakeNetworkManager(), this);
   }
}
