// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;

record LootItemConditionType(MapCodec<? extends LootItemCondition> codec) {}
