// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import com.google.common.base.Preconditions;
import net.minecraft.commands.functions.StringTemplate;
import java.util.Collection;
import net.kyori.adventure.text.Component;
import java.util.List;

record SingleOptionDialogInputImpl(String key, int width, List<OptionEntry> entries, Component label, boolean labelVisible) implements SingleOptionDialogInput {
    public SingleOptionDialogInputImpl {
        entries = List.copyOf((Collection<? extends OptionEntry>)entries);
    }
    
    record SingleOptionEntryImpl(String id, Component display, boolean initial) implements OptionEntry {}
    
    public static final class BuilderImpl implements Builder
    {
        private final String key;
        private int width;
        private final List<OptionEntry> entries;
        private final Component label;
        private boolean labelVisible;
        
        public BuilderImpl(final String key, final List<OptionEntry> entries, final Component label) {
            this.width = 200;
            this.labelVisible = true;
            Preconditions.checkArgument(StringTemplate.isValidVariableName(key), (Object)"key must be a valid input name");
            Preconditions.checkArgument(!entries.isEmpty(), (Object)"entries must not be empty");
            Preconditions.checkArgument(entries.stream().filter(OptionEntry::initial).count() <= 1L, (Object)"only 1 option can be initially selected");
            this.key = key;
            this.entries = entries;
            this.label = label;
        }
        
        @Override
        public BuilderImpl width(final int width) {
            Preconditions.checkArgument(width >= 1 && width <= 1024, (Object)"width must be between 1 and 1024");
            this.width = width;
            return this;
        }
        
        @Override
        public BuilderImpl labelVisible(final boolean labelVisible) {
            this.labelVisible = labelVisible;
            return this;
        }
        
        @Override
        public SingleOptionDialogInput build() {
            return new SingleOptionDialogInputImpl(this.key, this.width, this.entries, this.label, this.labelVisible);
        }
    }
}
