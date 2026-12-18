/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.persistence;

import java.io.IOException;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.NonExtendable
public interface PersistentDataContainerView {
    public <P, C> boolean has(NamespacedKey var1, PersistentDataType<P, C> var2);

    public boolean has(NamespacedKey var1);

    public <P, C> @Nullable C get(NamespacedKey var1, PersistentDataType<P, C> var2);

    public <P, C> C getOrDefault(NamespacedKey var1, PersistentDataType<P, C> var2, C var3);

    public Set<NamespacedKey> getKeys();

    public boolean isEmpty();

    public void copyTo(PersistentDataContainer var1, boolean var2);

    public PersistentDataAdapterContext getAdapterContext();

    public byte[] serializeToBytes() throws IOException;

    public int getSize();
}

