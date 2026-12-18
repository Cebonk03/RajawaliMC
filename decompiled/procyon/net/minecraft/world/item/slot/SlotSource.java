// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContextUser;

public interface SlotSource extends LootContextUser
{
    MapCodec<? extends SlotSource> codec();
    
    SlotCollection provide(final LootContext p0);
}
