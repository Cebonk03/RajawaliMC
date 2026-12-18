// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.player.PlayerSignOpenEvent;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.DyeColor;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;
import org.bukkit.block.sign.SignSide;
import org.bukkit.block.sign.Side;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.block.sign.CraftSignSide;
import org.bukkit.block.Sign;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class CraftSign<T extends SignBlockEntity> extends CraftBlockEntityState<T> implements Sign
{
    private CraftSignSide front;
    private CraftSignSide back;
    
    public CraftSign(final World world, final T blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSign(final CraftSign<T> state, final Location location) {
        super(state, location);
    }
    
    @Override
    protected void load(final T blockEntity) {
        super.load(blockEntity);
        this.front = new CraftSignSide(blockEntity.getFrontText());
        this.back = new CraftSignSide(blockEntity.getBackText());
    }
    
    @Override
    public List<Component> lines() {
        return this.front.lines();
    }
    
    @Override
    public Component line(final int index) {
        return this.front.line(index);
    }
    
    @Override
    public void line(final int index, final Component line) {
        this.front.line(index, line);
    }
    
    @Override
    public String[] getLines() {
        return this.front.getLines();
    }
    
    @Override
    public String getLine(final int index) throws IndexOutOfBoundsException {
        return this.front.getLine(index);
    }
    
    @Override
    public void setLine(final int index, final String line) throws IndexOutOfBoundsException {
        this.front.setLine(index, line);
    }
    
    @Override
    public boolean isEditable() {
        return !this.isWaxed();
    }
    
    @Override
    public void setEditable(final boolean editable) {
        this.setWaxed(!editable);
    }
    
    @Override
    public boolean isWaxed() {
        return this.getSnapshot().isWaxed();
    }
    
    @Override
    public void setWaxed(final boolean waxed) {
        this.getSnapshot().setWaxed(waxed);
    }
    
    @Override
    public boolean isGlowingText() {
        return this.front.isGlowingText();
    }
    
    @Override
    public void setGlowingText(final boolean glowing) {
        this.front.setGlowingText(glowing);
    }
    
    @NotNull
    @Override
    public SignSide getSide(final Side side) {
        Preconditions.checkArgument(side != null, (Object)"side == null");
        switch (side) {
            case FRONT: {
                return this.front;
            }
            case BACK: {
                return this.back;
            }
            default: {
                throw new IllegalArgumentException();
            }
        }
    }
    
    @Override
    public SignSide getTargetSide(final Player player) {
        this.ensureNoWorldGeneration();
        Preconditions.checkArgument(player != null, (Object)"player cannot be null");
        if (this.getSnapshot().isFacingFrontText(((CraftPlayer)player).getHandle())) {
            return this.front;
        }
        return this.back;
    }
    
    @Override
    public Player getAllowedEditor() {
        this.ensureNoWorldGeneration();
        final UUID id = this.getBlockEntity().getPlayerWhoMayEdit();
        return (id == null) ? null : Bukkit.getPlayer(id);
    }
    
    @Override
    public DyeColor getColor() {
        return this.front.getColor();
    }
    
    @Override
    public void setColor(final DyeColor color) {
        this.front.setColor(color);
    }
    
    public void applyTo(final T blockEntity) {
        this.getSnapshot().setText(this.front.applyLegacyStringToSignSide(), true);
        this.getSnapshot().setText(this.back.applyLegacyStringToSignSide(), false);
        super.applyTo(blockEntity);
    }
    
    @Override
    public CraftSign<T> copy() {
        return new CraftSign<T>(this, null);
    }
    
    @Override
    public CraftSign<T> copy(final Location location) {
        return new CraftSign<T>(this, location);
    }
    
    public static void openSign(final Sign sign, final Player player, final Side side) {
        Preconditions.checkArgument(sign != null, (Object)"sign == null");
        Preconditions.checkArgument(side != null, (Object)"side == null");
        Preconditions.checkArgument(sign.isPlaced(), (Object)"Sign must be placed");
        Preconditions.checkArgument(sign.getWorld() == player.getWorld(), (Object)"Sign must be in same world as Player");
        final PlayerOpenSignEvent event = new PlayerOpenSignEvent(player, sign, side, PlayerOpenSignEvent.Cause.PLUGIN);
        if (!event.callEvent()) {
            return;
        }
        if (PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length > 0 && !CraftEventFactory.callPlayerSignOpenEvent(player, sign, side, PlayerSignOpenEvent.Cause.PLUGIN)) {
            return;
        }
        final SignBlockEntity blockEntity = (SignBlockEntity)((CraftSign)sign).getBlockEntity();
        blockEntity.setAllowedPlayerEditor(player.getUniqueId());
        ((CraftPlayer)player).getHandle().openTextEdit(blockEntity, Side.FRONT == side);
    }
    
    public static net.minecraft.network.chat.Component[] sanitizeLines(final List<? extends Component> lines) {
        final net.minecraft.network.chat.Component[] components = new net.minecraft.network.chat.Component[4];
        for (int i = 0; i < 4; ++i) {
            if (i < lines.size() && lines.get(i) != null) {
                components[i] = PaperAdventure.asVanilla((Component)lines.get(i));
            }
            else {
                components[i] = net.minecraft.network.chat.Component.literal("");
            }
        }
        return components;
    }
    
    @Override
    public UUID getAllowedEditorUniqueId() {
        this.ensureNoWorldGeneration();
        return this.getBlockEntity().getPlayerWhoMayEdit();
    }
    
    @Override
    public void setAllowedEditorUniqueId(final UUID uuid) {
        this.ensureNoWorldGeneration();
        this.getBlockEntity().setAllowedPlayerEditor(uuid);
    }
    
    @Override
    public Side getInteractableSideFor(final double x, final double z) {
        this.requirePlaced();
        return this.getSnapshot().isFacingFrontText(x, z) ? Side.FRONT : Side.BACK;
    }
    
    public static net.minecraft.network.chat.Component[] sanitizeLines(final String[] lines) {
        final net.minecraft.network.chat.Component[] components = new net.minecraft.network.chat.Component[4];
        for (int i = 0; i < 4; ++i) {
            if (i < lines.length && lines[i] != null) {
                components[i] = CraftChatMessage.fromString(lines[i])[0];
            }
            else {
                components[i] = net.minecraft.network.chat.Component.empty();
            }
        }
        return components;
    }
    
    public static String[] revertComponents(final net.minecraft.network.chat.Component[] components) {
        final String[] lines = new String[components.length];
        for (int i = 0; i < lines.length; ++i) {
            lines[i] = revertComponent(components[i]);
        }
        return lines;
    }
    
    private static String revertComponent(final net.minecraft.network.chat.Component component) {
        return CraftChatMessage.fromComponent(component);
    }
}
