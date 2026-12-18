/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.metadata;

import org.bukkit.OfflinePlayer;
import org.bukkit.metadata.MetadataStore;
import org.bukkit.metadata.MetadataStoreBase;

public class PlayerMetadataStore
extends MetadataStoreBase<OfflinePlayer>
implements MetadataStore<OfflinePlayer> {
    private static transient /* synthetic */ String YyswWqTXTC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    protected String disambiguate(OfflinePlayer player, String metadataKey) {
        return String.valueOf(player.getUniqueId()) + ":" + metadataKey;
    }
}

