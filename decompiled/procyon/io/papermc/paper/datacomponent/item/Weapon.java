// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Weapon
{
    default Builder weapon() {
        return ItemComponentTypesBridge.bridge().weapon();
    }
    
    int itemDamagePerAttack();
    
    float disableBlockingForSeconds();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<Weapon>
    {
        Builder itemDamagePerAttack(final int p0);
        
        Builder disableBlockingForSeconds(final float p0);
    }
}
