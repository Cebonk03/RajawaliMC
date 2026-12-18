// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.Directional;

public interface Switch extends Directional, FaceAttachable, Powerable
{
    @NotNull
    AttachedFace getAttachedFace();
    
    void setAttachedFace(@NotNull final AttachedFace p0);
    
    @Deprecated(since = "1.15.2")
    @NotNull
    default Face getFace() {
        return Face.valueOf(this.getAttachedFace().name());
    }
    
    @Deprecated(since = "1.15.2")
    default void setFace(@NotNull final Face face) {
        this.setAttachedFace(AttachedFace.valueOf(face.name()));
    }
    
    @Deprecated(since = "1.15.2")
    public enum Face
    {
        FLOOR, 
        WALL, 
        CEILING;
    }
}
