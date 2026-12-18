/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.SkinParts;
import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Pose;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.MainHand;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Mannequin
extends LivingEntity {
    public static Set<Pose> validPoses() {
        return InternalAPIBridge.get().validMannequinPoses();
    }

    public static ResolvableProfile defaultProfile() {
        return InternalAPIBridge.get().defaultMannequinProfile();
    }

    public static Component defaultDescription() {
        return InternalAPIBridge.get().defaultMannequinDescription();
    }

    public ResolvableProfile getProfile();

    public void setProfile(ResolvableProfile var1);

    public SkinParts.Mutable getSkinParts();

    public void setSkinParts(SkinParts var1);

    public boolean isImmovable();

    public void setImmovable(boolean var1);

    public @Nullable Component getDescription();

    public void setDescription(@Nullable Component var1);

    public MainHand getMainHand();

    public void setMainHand(MainHand var1);

    @Override
    public EntityEquipment getEquipment();
}

