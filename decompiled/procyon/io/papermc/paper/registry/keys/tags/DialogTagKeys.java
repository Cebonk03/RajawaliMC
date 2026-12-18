// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DialogTagKeys
{
    public static final TagKey<Dialog> PAUSE_SCREEN_ADDITIONS;
    public static final TagKey<Dialog> QUICK_ACTIONS;
    
    private DialogTagKeys() {
    }
    
    public static TagKey<Dialog> create(final Key key) {
        return TagKey.create(RegistryKey.DIALOG, key);
    }
    
    static {
        PAUSE_SCREEN_ADDITIONS = create(Key.key("pause_screen_additions"));
        QUICK_ACTIONS = create(Key.key("quick_actions"));
    }
}
