/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.monster.Shulker;
import org.bukkit.DyeColor;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftEnemy;
import org.bukkit.craftbukkit.entity.CraftGolem;

public class CraftShulker
extends CraftGolem
implements org.bukkit.entity.Shulker,
CraftEnemy {
    private static transient /* synthetic */ String DapciQxBVm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftShulker(CraftServer server, Shulker entity) {
        super(server, entity);
    }

    @Override
    public Shulker getHandle() {
        return (Shulker)this.entity;
    }

    @Override
    public DyeColor getColor() {
        return DyeColor.getByWoolData(this.getHandle().getEntityData().get(Shulker.DATA_COLOR_ID));
    }

    @Override
    public void setColor(DyeColor color) {
        this.getHandle().getEntityData().set(Shulker.DATA_COLOR_ID, color == null ? (byte)16 : (byte)color.getWoolData());
    }

    @Override
    public float getPeek() {
        return (float)this.getHandle().getRawPeekAmount() / 100.0f;
    }

    @Override
    public void setPeek(float value) {
        Preconditions.checkArgument(value >= 0.0f && value <= 1.0f, "value needs to be in between or equal to 0 and 1");
        this.getHandle().setRawPeekAmount((int)(value * 100.0f));
    }

    @Override
    public BlockFace getAttachedFace() {
        return CraftBlock.notchToBlockFace(this.getHandle().getAttachFace());
    }

    @Override
    public void setAttachedFace(BlockFace face) {
        Preconditions.checkNotNull(face, "face cannot be null");
        Preconditions.checkArgument(face.isCartesian(), "%s is not a valid block face to attach a shulker to, a cartesian block face is expected", (Object)face);
        this.getHandle().setAttachFace(CraftBlock.blockFaceToNotch(face));
    }
}

