// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import io.papermc.paper.math.Position;
import org.bukkit.entity.Entity;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.block.sign.SignSide;
import org.bukkit.block.sign.Side;
import org.bukkit.DyeColor;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.material.Colorable;

public interface Sign extends TileState, Colorable
{
    @Deprecated
    @NotNull
    List<Component> lines();
    
    @Deprecated
    @NotNull
    Component line(final int p0) throws IndexOutOfBoundsException;
    
    @Deprecated
    void line(final int p0, final Component p1) throws IndexOutOfBoundsException;
    
    @Deprecated(since = "1.20")
    @NotNull
    String[] getLines();
    
    @Deprecated(since = "1.20")
    @NotNull
    String getLine(final int p0) throws IndexOutOfBoundsException;
    
    @Deprecated(since = "1.20")
    void setLine(final int p0, @NotNull final String p1) throws IndexOutOfBoundsException;
    
    @Deprecated(since = "1.20.1")
    boolean isEditable();
    
    @Deprecated(since = "1.20.1")
    void setEditable(final boolean p0);
    
    boolean isWaxed();
    
    void setWaxed(final boolean p0);
    
    @Deprecated(since = "1.20")
    boolean isGlowingText();
    
    @Deprecated(since = "1.20")
    void setGlowingText(final boolean p0);
    
    @Deprecated(since = "1.20")
    @NotNull
    DyeColor getColor();
    
    @Deprecated(since = "1.20")
    void setColor(@NotNull final DyeColor p0);
    
    @NotNull
    SignSide getSide(@NotNull final Side p0);
    
    @NotNull
    SignSide getTargetSide(@NotNull final Player p0);
    
    @Nullable
    Player getAllowedEditor();
    
    @Nullable
    UUID getAllowedEditorUniqueId();
    
    void setAllowedEditorUniqueId(@Nullable final UUID p0);
    
    @NotNull
    default Side getInteractableSideFor(final Entity entity) {
        return this.getInteractableSideFor(entity.getLocation());
    }
    
    @NotNull
    default Side getInteractableSideFor(final Position position) {
        return this.getInteractableSideFor(position.x(), position.z());
    }
    
    @NotNull
    Side getInteractableSideFor(final double p0, final double p1);
}
