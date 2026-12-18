// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import net.kyori.examination.string.StringExaminer;
import java.util.Objects;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import net.kyori.examination.Examinable;
import java.util.Iterator;
import net.kyori.adventure.text.Component;
import com.google.common.base.Preconditions;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import java.util.function.Function;
import io.papermc.paper.util.TransformingRandomAccessList;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

@NullMarked
public class AsyncTabCompleteEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSender sender;
    private final String buffer;
    private final boolean isCommand;
    private final Location location;
    private final List<Completion> completions;
    private final List<String> stringCompletions;
    private boolean handled;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AsyncTabCompleteEvent(final CommandSender sender, final String buffer, final boolean isCommand, final Location loc) {
        super(true);
        this.completions = new ArrayList<Completion>();
        this.stringCompletions = (List<String>)new TransformingRandomAccessList((List<Object>)this.completions, Completion::suggestion, (Function<? super Object, ?>)Completion::completion);
        this.sender = sender;
        this.buffer = buffer;
        this.isCommand = isCommand;
        this.location = loc;
    }
    
    @Deprecated
    @ApiStatus.Internal
    public AsyncTabCompleteEvent(final CommandSender sender, final List<String> completions, final String buffer, final boolean isCommand, final Location loc) {
        super(true);
        this.completions = new ArrayList<Completion>();
        this.stringCompletions = (List<String>)new TransformingRandomAccessList((List<Object>)this.completions, Completion::suggestion, (Function<? super Object, ?>)Completion::completion);
        this.sender = sender;
        this.completions.addAll(fromStrings(completions));
        this.buffer = buffer;
        this.isCommand = isCommand;
        this.location = loc;
    }
    
    public CommandSender getSender() {
        return this.sender;
    }
    
    public List<String> getCompletions() {
        return this.stringCompletions;
    }
    
    public void setCompletions(final List<String> completions) {
        Preconditions.checkArgument(completions != null, (Object)"Completions list cannot be null");
        if (completions == this.stringCompletions) {
            return;
        }
        this.completions.clear();
        this.completions.addAll(fromStrings(completions));
    }
    
    public List<Completion> completions() {
        return this.completions;
    }
    
    public void completions(final List<Completion> newCompletions) {
        Preconditions.checkArgument(newCompletions != null, (Object)"new completions cannot be null");
        this.completions.clear();
        this.completions.addAll(newCompletions);
    }
    
    public String getBuffer() {
        return this.buffer;
    }
    
    public boolean isCommand() {
        return this.isCommand;
    }
    
    public Location getLocation() {
        return (this.location != null) ? this.location.clone() : null;
    }
    
    public boolean isHandled() {
        return !this.completions.isEmpty() || this.handled;
    }
    
    public void setHandled(final boolean handled) {
        this.handled = handled;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncTabCompleteEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncTabCompleteEvent.HANDLER_LIST;
    }
    
    private static List<Completion> fromStrings(final List<String> suggestions) {
        final List<Completion> list = new ArrayList<Completion>(suggestions.size());
        for (final String suggestion : suggestions) {
            list.add(new CompletionImpl(suggestion, null));
        }
        return list;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public interface Completion extends Examinable
    {
        String suggestion();
        
        Component tooltip();
        
        default Stream<? extends ExaminableProperty> examinableProperties() {
            return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("suggestion", this.suggestion()), ExaminableProperty.of("tooltip", (Object)this.tooltip()) });
        }
        
        default Completion completion(final String suggestion) {
            return new CompletionImpl(suggestion, null);
        }
        
        default Completion completion(final String suggestion, final Component tooltip) {
            return new CompletionImpl(suggestion, tooltip);
        }
    }
    
    @ApiStatus.Internal
    static final class CompletionImpl implements Completion
    {
        private final String suggestion;
        private final Component tooltip;
        
        CompletionImpl(final String suggestion, final Component tooltip) {
            this.suggestion = suggestion;
            this.tooltip = tooltip;
        }
        
        @Override
        public String suggestion() {
            return this.suggestion;
        }
        
        @Override
        public Component tooltip() {
            return this.tooltip;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final CompletionImpl that = (CompletionImpl)o;
            return this.suggestion.equals(that.suggestion) && Objects.equals(this.tooltip, that.tooltip);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.suggestion, this.tooltip);
        }
        
        @Override
        public String toString() {
            return (String)StringExaminer.simpleEscaping().examine((Examinable)this);
        }
    }
}
