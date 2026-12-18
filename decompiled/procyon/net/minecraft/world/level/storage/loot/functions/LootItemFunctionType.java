// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;

record LootItemFunctionType<T extends LootItemFunction>(MapCodec<T> codec) {}
