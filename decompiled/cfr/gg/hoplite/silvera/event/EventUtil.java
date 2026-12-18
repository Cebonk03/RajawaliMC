/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.event;

import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.jetbrains.annotations.NotNull;

public final class EventUtil {
    private static transient /* synthetic */ String LKRAkJOCMi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EventUtil() {
    }

    public static boolean shouldCancelBotEvent(@NotNull Event event) {
        Event event2 = event;
        Objects.requireNonNull(event2);
        Event event3 = event2;
        int n = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{PlayerBucketFillEvent.class, PlayerBucketEmptyEvent.class, BlockBreakEvent.class, BlockPlaceEvent.class}, (Object)event3, n)) {
            case 0 -> {
                PlayerBucketFillEvent playerBucketFillEvent = (PlayerBucketFillEvent)event3;
                yield playerBucketFillEvent.getPlayer().isHopliteBot();
            }
            case 1 -> {
                PlayerBucketEmptyEvent playerBucketEmptyEvent = (PlayerBucketEmptyEvent)event3;
                yield playerBucketEmptyEvent.getPlayer().isHopliteBot();
            }
            case 2 -> {
                BlockBreakEvent blockBreakEvent = (BlockBreakEvent)event3;
                yield blockBreakEvent.getPlayer().isHopliteBot();
            }
            case 3 -> {
                BlockPlaceEvent blockPlaceEvent = (BlockPlaceEvent)event3;
                yield blockPlaceEvent.getPlayer().isHopliteBot();
            }
            default -> false;
        };
    }
}

