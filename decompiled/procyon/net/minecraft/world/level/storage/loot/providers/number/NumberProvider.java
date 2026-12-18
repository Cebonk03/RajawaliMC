// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;

public interface NumberProvider extends LootContextUser
{
    float getFloat(final LootContext p0);
    
    default int getInt(final LootContext lootContext) {
        return Math.round(this.getFloat(lootContext));
    }
    
    LootNumberProviderType getType();
}
