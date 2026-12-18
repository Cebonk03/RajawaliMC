// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.serialization.MapCodec;

record LootNumberProviderType(MapCodec<? extends NumberProvider> codec) {}
