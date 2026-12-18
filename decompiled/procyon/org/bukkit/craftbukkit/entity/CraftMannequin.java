// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import org.bukkit.inventory.MainHand;
import net.minecraft.Optionull;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import com.destroystokyo.paper.PaperSkinParts;
import net.minecraft.world.entity.Avatar;
import com.destroystokyo.paper.SkinParts;
import io.papermc.paper.datacomponent.item.PaperResolvableProfile;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Pose;
import java.util.Set;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Mannequin;

@NullMarked
public class CraftMannequin extends CraftLivingEntity implements Mannequin
{
    public static final Set<Pose> VALID_POSES;
    
    public CraftMannequin(final CraftServer server, final net.minecraft.world.entity.decoration.Mannequin entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.decoration.Mannequin getHandle() {
        return (net.minecraft.world.entity.decoration.Mannequin)super.entity;
    }
    
    @Override
    public void setPose(final Pose pose, final boolean fixed) {
        Preconditions.checkArgument(pose != null, (Object)"pose cannot be null");
        if (!CraftMannequin.VALID_POSES.contains(pose)) {
            throw new IllegalArgumentException("Invalid pose '%s', expected one of: %s".formatted(pose.name(), CraftMannequin.VALID_POSES));
        }
        this.setPose0(net.minecraft.world.entity.Pose.values()[pose.ordinal()], fixed);
    }
    
    @Override
    public ResolvableProfile getProfile() {
        return new PaperResolvableProfile(this.getHandle().getProfile());
    }
    
    @Override
    public void setProfile(final ResolvableProfile profile) {
        Preconditions.checkArgument(profile != null, (Object)"profile cannot be null");
        this.getHandle().setProfile(((PaperResolvableProfile)profile).getHandle());
    }
    
    @Override
    public SkinParts.Mutable getSkinParts() {
        return new PaperSkinParts.Mutable(this.getHandle().getEntityData().get(Avatar.DATA_PLAYER_MODE_CUSTOMISATION));
    }
    
    @Override
    public void setSkinParts(final SkinParts parts) {
        Preconditions.checkArgument(parts != null, (Object)"parts cannot be null");
        this.getHandle().getEntityData().set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, (byte)parts.getRaw());
    }
    
    @Override
    public boolean isImmovable() {
        return this.getHandle().getImmovable();
    }
    
    @Override
    public void setImmovable(final boolean immovable) {
        this.getHandle().setImmovable(immovable);
    }
    
    @Override
    public Component getDescription() {
        return Optionull.map(this.getHandle().getDescription(), PaperAdventure::asAdventure);
    }
    
    @Override
    public void setDescription(final Component description) {
        if (description == null) {
            this.getHandle().setHideDescription(true);
        }
        else {
            this.getHandle().setDescription(PaperAdventure.asVanilla(description));
            this.getHandle().setHideDescription(false);
        }
    }
    
    @Override
    public MainHand getMainHand() {
        return (this.getHandle().getMainArm() == HumanoidArm.LEFT) ? MainHand.LEFT : MainHand.RIGHT;
    }
    
    @Override
    public void setMainHand(final MainHand hand) {
        Preconditions.checkArgument(hand != null, (Object)"hand cannot be null");
        this.getHandle().setMainArm((hand == MainHand.LEFT) ? HumanoidArm.LEFT : HumanoidArm.RIGHT);
    }
    
    static {
        VALID_POSES = net.minecraft.world.entity.decoration.Mannequin.VALID_POSES.stream().map(pose -> Pose.values()[pose.ordinal()]).collect((Collector<? super Object, ?, Set<Pose>>)Collectors.toUnmodifiableSet());
    }
}
