// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.util.Handleable;

record PaperLodestoneTracker(net.minecraft.world.item.component.LodestoneTracker impl) implements LodestoneTracker, Handleable<net.minecraft.world.item.component.LodestoneTracker> {
    @Override
    public net.minecraft.world.item.component.LodestoneTracker getHandle() {
        return this.impl;
    }
    
    @Override
    public Location location() {
        return this.impl.target().map((Function<? super GlobalPos, ? extends Location>)CraftLocation::fromGlobalPos).orElse(null);
    }
    
    @Override
    public boolean tracked() {
        return this.impl.tracked();
    }
    
    static final class BuilderImpl implements Builder
    {
        private Location location;
        private boolean tracked;
        
        BuilderImpl() {
            this.tracked = true;
        }
        
        @Override
        public Builder location(final Location location) {
            this.location = location;
            return this;
        }
        
        @Override
        public Builder tracked(final boolean tracked) {
            this.tracked = tracked;
            return this;
        }
        
        @Override
        public LodestoneTracker build() {
            return new PaperLodestoneTracker(new net.minecraft.world.item.component.LodestoneTracker(Optional.ofNullable(this.location).map((Function<? super Location, ? extends GlobalPos>)CraftLocation::toGlobalPos), this.tracked));
        }
    }
}
