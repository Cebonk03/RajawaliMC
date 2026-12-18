// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.MainHand;
import com.destroystokyo.paper.SkinParts;
import net.kyori.adventure.text.Component;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.InternalAPIBridge;
import java.util.Set;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Mannequin extends LivingEntity
{
    default Set<Pose> validPoses() {
        return InternalAPIBridge.get().validMannequinPoses();
    }
    
    default ResolvableProfile defaultProfile() {
        return InternalAPIBridge.get().defaultMannequinProfile();
    }
    
    default Component defaultDescription() {
        return InternalAPIBridge.get().defaultMannequinDescription();
    }
    
    ResolvableProfile getProfile();
    
    void setProfile(final ResolvableProfile p0);
    
    SkinParts.Mutable getSkinParts();
    
    void setSkinParts(final SkinParts p0);
    
    boolean isImmovable();
    
    void setImmovable(final boolean p0);
    
    Component getDescription();
    
    void setDescription(final Component p0);
    
    MainHand getMainHand();
    
    void setMainHand(final MainHand p0);
    
    EntityEquipment getEquipment();
}
