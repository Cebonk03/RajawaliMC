// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import com.google.common.base.Preconditions;
import org.bukkit.Color;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.minecraft.world.entity.Display;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.TextDisplay;

public class CraftTextDisplay extends CraftDisplay implements TextDisplay
{
    public CraftTextDisplay(final CraftServer server, final net.minecraft.world.entity.Display.TextDisplay entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.Display.TextDisplay getHandle() {
        return (net.minecraft.world.entity.Display.TextDisplay)super.entity;
    }
    
    @Override
    public String getText() {
        return CraftChatMessage.fromComponent(this.getHandle().getText());
    }
    
    @Override
    public void setText(final String text) {
        this.getHandle().setText(CraftChatMessage.fromString(text, true)[0]);
    }
    
    @Override
    public Component text() {
        return PaperAdventure.asAdventure(this.getHandle().getText());
    }
    
    @Override
    public void text(final Component text) {
        this.getHandle().setText((text == null) ? net.minecraft.network.chat.Component.empty() : PaperAdventure.asVanilla(text));
    }
    
    @Override
    public int getLineWidth() {
        return this.getHandle().getLineWidth();
    }
    
    @Override
    public void setLineWidth(final int width) {
        this.getHandle().getEntityData().set(net.minecraft.world.entity.Display.TextDisplay.DATA_LINE_WIDTH_ID, width);
    }
    
    @Override
    public Color getBackgroundColor() {
        final int color = this.getHandle().getBackgroundColor();
        return (color == 1073741824) ? null : Color.fromARGB(color);
    }
    
    @Override
    public void setBackgroundColor(final Color color) {
        if (color == null) {
            this.getHandle().getEntityData().set(net.minecraft.world.entity.Display.TextDisplay.DATA_BACKGROUND_COLOR_ID, 1073741824);
        }
        else {
            this.getHandle().getEntityData().set(net.minecraft.world.entity.Display.TextDisplay.DATA_BACKGROUND_COLOR_ID, color.asARGB());
        }
    }
    
    @Override
    public byte getTextOpacity() {
        return this.getHandle().getTextOpacity();
    }
    
    @Override
    public void setTextOpacity(final byte opacity) {
        this.getHandle().setTextOpacity(opacity);
    }
    
    @Override
    public boolean isShadowed() {
        return this.getFlag(1);
    }
    
    @Override
    public void setShadowed(final boolean shadow) {
        this.setFlag(1, shadow);
    }
    
    @Override
    public boolean isSeeThrough() {
        return this.getFlag(2);
    }
    
    @Override
    public void setSeeThrough(final boolean seeThrough) {
        this.setFlag(2, seeThrough);
    }
    
    @Override
    public boolean isDefaultBackground() {
        return this.getFlag(4);
    }
    
    @Override
    public void setDefaultBackground(final boolean defaultBackground) {
        this.setFlag(4, defaultBackground);
    }
    
    @Override
    public TextAlignment getAlignment() {
        final net.minecraft.world.entity.Display.TextDisplay.Align nms = net.minecraft.world.entity.Display.TextDisplay.getAlign(this.getHandle().getFlags());
        return TextAlignment.valueOf(nms.name());
    }
    
    @Override
    public void setAlignment(final TextAlignment alignment) {
        Preconditions.checkArgument(alignment != null, (Object)"Alignment cannot be null");
        switch (alignment) {
            case LEFT: {
                this.setFlag(8, true);
                this.setFlag(16, false);
                break;
            }
            case RIGHT: {
                this.setFlag(8, false);
                this.setFlag(16, true);
                break;
            }
            case CENTER: {
                this.setFlag(8, false);
                this.setFlag(16, false);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown alignment " + String.valueOf(alignment));
            }
        }
    }
    
    private boolean getFlag(final int flag) {
        return (this.getHandle().getFlags() & flag) != 0x0;
    }
    
    private void setFlag(final int flag, final boolean set) {
        byte flagBits = this.getHandle().getFlags();
        if (set) {
            flagBits |= (byte)flag;
        }
        else {
            flagBits &= (byte)~flag;
        }
        this.getHandle().setFlags(flagBits);
    }
}
