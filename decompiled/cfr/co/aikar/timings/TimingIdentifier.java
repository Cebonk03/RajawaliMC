/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.Timing;
import co.aikar.timings.TimingHandler;
import co.aikar.util.LoadingMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class TimingIdentifier {
    static final Map<String, TimingGroup> GROUP_MAP = LoadingMap.of(new ConcurrentHashMap(64, 0.5f), TimingGroup::new);
    private static final TimingGroup DEFAULT_GROUP = TimingIdentifier.getGroup("Minecraft");
    final String group;
    final String name;
    final TimingHandler groupHandler;
    private final int hashCode;
    private static transient /* synthetic */ String pqCSlvvvxY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    TimingIdentifier(@Nullable String group, @NotNull String name, @Nullable Timing groupHandler) {
        this.group = group != null ? group : TimingIdentifier.DEFAULT_GROUP.name;
        this.name = name;
        this.groupHandler = groupHandler != null ? groupHandler.getTimingHandler() : null;
        this.hashCode = 31 * this.group.hashCode() + this.name.hashCode();
    }

    @NotNull
    static TimingGroup getGroup(@Nullable String groupName) {
        if (groupName == null) {
            return DEFAULT_GROUP;
        }
        return GROUP_MAP.get(groupName);
    }

    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        TimingIdentifier that = (TimingIdentifier)o;
        return Objects.equals(this.group, that.group) && Objects.equals(this.name, that.name);
    }

    public int hashCode() {
        return this.hashCode;
    }

    public String toString() {
        return "TimingIdentifier{id=" + this.group + ":" + this.name + "}";
    }

    static class TimingGroup {
        private static AtomicInteger idPool = new AtomicInteger(1);
        final int id = idPool.getAndIncrement();
        final String name;
        final List<TimingHandler> handlers = Collections.synchronizedList(new ArrayList(64));
        private static transient /* synthetic */ String kiXWVyWFld = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private TimingGroup(String name) {
            this.name = name;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            TimingGroup that = (TimingGroup)o;
            return this.id == that.id;
        }

        public int hashCode() {
            return this.id;
        }
    }
}

