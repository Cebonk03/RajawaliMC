// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;

record LootPoolEntryType(MapCodec<? extends LootPoolEntryContainer> codec) {}
