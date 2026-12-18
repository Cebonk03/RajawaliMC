// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.bossbar;

import java.util.Collections;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface BossBarImplementation
{
    @ApiStatus.Internal
    @NotNull
    default <I extends BossBarImplementation> I get(@NotNull final BossBar bar, @NotNull final Class<I> type) {
        return (I)BossBarImpl.ImplementationAccessor.get(bar, (Class)type);
    }
    
    @ApiStatus.Internal
    @NotNull
    default Iterable<? extends BossBarViewer> viewers() {
        return (Iterable<? extends BossBarViewer>)Collections.emptyList();
    }
    
    @ApiStatus.Internal
    public interface Provider
    {
        @ApiStatus.Internal
        @NotNull
        BossBarImplementation create(@NotNull final BossBar bar);
    }
}
