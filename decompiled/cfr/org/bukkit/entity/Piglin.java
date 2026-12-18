/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.PiglinAbstract;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public interface Piglin
extends PiglinAbstract,
InventoryHolder,
RangedEntity {
    public boolean isAbleToHunt();

    public void setIsAbleToHunt(boolean var1);

    public boolean addBarterMaterial(@NotNull Material var1);

    public boolean removeBarterMaterial(@NotNull Material var1);

    public boolean addMaterialOfInterest(@NotNull Material var1);

    public boolean removeMaterialOfInterest(@NotNull Material var1);

    @NotNull
    public Set<Material> getInterestList();

    @NotNull
    public Set<Material> getBarterList();

    public void setChargingCrossbow(boolean var1);

    public boolean isChargingCrossbow();

    public void setDancing(boolean var1);

    public void setDancing(long var1);

    public boolean isDancing();
}

