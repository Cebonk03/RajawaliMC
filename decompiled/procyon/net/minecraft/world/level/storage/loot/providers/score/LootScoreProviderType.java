// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.score;

import com.mojang.serialization.MapCodec;

record LootScoreProviderType(MapCodec<? extends ScoreboardNameProvider> codec) {}
