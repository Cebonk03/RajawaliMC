// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.blocksattacks;

import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
interface BlocksAttacksBridge
{
    public static final Optional<BlocksAttacksBridge> BRIDGE = ServiceLoader.load(BlocksAttacksBridge.class, BlocksAttacksBridge.class.getClassLoader()).findFirst();
    
    default BlocksAttacksBridge bridge() {
        return BlocksAttacksBridge.BRIDGE.orElseThrow();
    }
    
    DamageReduction.Builder blocksAttacksDamageReduction();
    
    ItemDamageFunction.Builder blocksAttacksItemDamageFunction();
}
