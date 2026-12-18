// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.Nullable;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.ArrayList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.block.sign.Side;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class SignChangeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final List<Component> adventure$lines;
    private final Side side;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public SignChangeEvent(@NotNull final Block sign, @NotNull final Player player, @NotNull final List<Component> adventure$lines, @NotNull final Side side) {
        super(sign);
        this.player = player;
        this.adventure$lines = adventure$lines;
        this.side = side;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public SignChangeEvent(@NotNull final Block sign, @NotNull final Player player, @NotNull final List<Component> adventure$lines) {
        this(sign, player, adventure$lines, Side.FRONT);
    }
    
    @Deprecated(since = "1.19.4", forRemoval = true)
    @ApiStatus.Internal
    public SignChangeEvent(@NotNull final Block sign, @NotNull final Player thePlayer, @NotNull final String[] theLines) {
        this(sign, thePlayer, theLines, Side.FRONT);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public SignChangeEvent(@NotNull final Block sign, @NotNull final Player thePlayer, @NotNull final String[] theLines, @NotNull final Side side) {
        super(sign);
        this.player = thePlayer;
        this.adventure$lines = new ArrayList<Component>();
        for (final String theLine : theLines) {
            this.adventure$lines.add(LegacyComponentSerializer.legacySection().deserialize(theLine));
        }
        this.side = side;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public List<Component> lines() {
        return this.adventure$lines;
    }
    
    public Component line(final int index) throws IndexOutOfBoundsException {
        return this.adventure$lines.get(index);
    }
    
    public void line(final int index, final Component line) throws IndexOutOfBoundsException {
        this.adventure$lines.set(index, line);
    }
    
    @Deprecated
    @NotNull
    public String[] getLines() {
        final Stream<Object> stream = this.adventure$lines.stream();
        final LegacyComponentSerializer legacySection = LegacyComponentSerializer.legacySection();
        Objects.requireNonNull(legacySection);
        return stream.map((Function<? super Object, ?>)legacySection::serialize).toArray(String[]::new);
    }
    
    @Deprecated
    @Nullable
    public String getLine(final int index) throws IndexOutOfBoundsException {
        return LegacyComponentSerializer.legacySection().serialize((Component)this.adventure$lines.get(index));
    }
    
    @Deprecated
    public void setLine(final int index, @Nullable final String line) throws IndexOutOfBoundsException {
        this.adventure$lines.set(index, (line != null) ? LegacyComponentSerializer.legacySection().deserialize(line) : null);
    }
    
    @NotNull
    public Side getSide() {
        return this.side;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return SignChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return SignChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
