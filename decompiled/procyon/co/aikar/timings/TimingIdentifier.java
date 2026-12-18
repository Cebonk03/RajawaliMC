// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import co.aikar.util.LoadingMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Map;

final class TimingIdentifier
{
    static final Map<String, TimingGroup> GROUP_MAP;
    private static final TimingGroup DEFAULT_GROUP;
    final String group;
    final String name;
    final TimingHandler groupHandler;
    private final int hashCode;
    
    TimingIdentifier(@Nullable final String group, @NotNull final String name, @Nullable final Timing groupHandler) {
        this.group = ((group != null) ? group : TimingIdentifier.DEFAULT_GROUP.name);
        this.name = name;
        this.groupHandler = ((groupHandler != null) ? groupHandler.getTimingHandler() : null);
        this.hashCode = 31 * this.group.hashCode() + this.name.hashCode();
    }
    
    @NotNull
    static TimingGroup getGroup(@Nullable final String groupName) {
        if (groupName == null) {
            return TimingIdentifier.DEFAULT_GROUP;
        }
        return TimingIdentifier.GROUP_MAP.get(groupName);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == null) {
            return false;
        }
        final TimingIdentifier that = (TimingIdentifier)o;
        return Objects.equals(this.group, that.group) && Objects.equals(this.name, that.name);
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    @Override
    public String toString() {
        return "TimingIdentifier{id=" + this.group + ":" + this.name;
    }
    
    static {
        GROUP_MAP = LoadingMap.of((Map<String, TimingGroup>)new ConcurrentHashMap<String, TimingGroup>(64, 0.5f), TimingGroup::new);
        DEFAULT_GROUP = getGroup("Minecraft");
    }
    
    static class TimingGroup
    {
        private static AtomicInteger idPool;
        final int id;
        final String name;
        final List<TimingHandler> handlers;
        
        private TimingGroup(final String name) {
            this.id = TimingGroup.idPool.getAndIncrement();
            this.handlers = Collections.synchronizedList(new ArrayList<TimingHandler>(64));
            this.name = name;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final TimingGroup that = (TimingGroup)o;
            return this.id == that.id;
        }
        
        @Override
        public int hashCode() {
            return this.id;
        }
        
        static {
            TimingGroup.idPool = new AtomicInteger(1);
        }
    }
}
