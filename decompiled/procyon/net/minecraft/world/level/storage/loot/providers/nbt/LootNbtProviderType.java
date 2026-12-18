// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.nbt;

import com.mojang.serialization.MapCodec;

record LootNbtProviderType(MapCodec<? extends NbtProvider> codec) {}
