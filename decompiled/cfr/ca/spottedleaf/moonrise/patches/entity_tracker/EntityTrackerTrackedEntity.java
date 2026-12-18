/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.entity_tracker;

import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;

public interface EntityTrackerTrackedEntity {
    public void moonrise$tick(NearbyPlayers.TrackedChunk var1);

    public void moonrise$removeNonTickThreadPlayers();

    public void moonrise$clearPlayers();

    public boolean moonrise$hasPlayers();
}

