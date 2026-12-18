// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.bed;

import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface BedEnterActionBridge
{
    default BedEnterActionBridge instance() {
        final class Holder
        {
            static final Optional<BedEnterActionBridge> INSTANCE;
            
            static {
                INSTANCE = ServiceLoader.load(BedEnterActionBridge.class, BedEnterActionBridge.class.getClassLoader()).findFirst();
            }
        }
        
        return Holder.INSTANCE.orElseThrow();
    }
    
    BedEnterProblem createTooFarAwayProblem();
    
    BedEnterProblem createObstructedProblem();
    
    BedEnterProblem createNotSafeProblem();
    
    BedEnterProblem createExplosionProblem();
    
    BedEnterProblem createOtherProblem();
}
