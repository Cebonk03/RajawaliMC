// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.tags.DialogTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.server.dialog.Dialog;

public class DialogTagsProvider extends KeyTagProvider<Dialog>
{
    public DialogTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.DIALOG, lookupProvider);
    }
    
    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        this.tag(DialogTags.PAUSE_SCREEN_ADDITIONS);
        this.tag(DialogTags.QUICK_ACTIONS);
    }
}
