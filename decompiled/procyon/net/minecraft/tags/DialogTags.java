// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.dialog.Dialog;

public class DialogTags
{
    public static final TagKey<Dialog> PAUSE_SCREEN_ADDITIONS;
    public static final TagKey<Dialog> QUICK_ACTIONS;
    
    private DialogTags() {
    }
    
    private static TagKey<Dialog> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<Dialog>>)Registries.DIALOG, Identifier.withDefaultNamespace(name));
    }
    
    static {
        PAUSE_SCREEN_ADDITIONS = create("pause_screen_additions");
        QUICK_ACTIONS = create("quick_actions");
    }
}
