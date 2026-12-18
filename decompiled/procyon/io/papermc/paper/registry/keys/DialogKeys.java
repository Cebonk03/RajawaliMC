// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class DialogKeys
{
    public static final TypedKey<Dialog> CUSTOM_OPTIONS;
    public static final TypedKey<Dialog> QUICK_ACTIONS;
    public static final TypedKey<Dialog> SERVER_LINKS;
    
    private DialogKeys() {
    }
    
    public static TypedKey<Dialog> create(final Key key) {
        return TypedKey.create(RegistryKey.DIALOG, key);
    }
    
    static {
        CUSTOM_OPTIONS = create(Key.key("custom_options"));
        QUICK_ACTIONS = create(Key.key("quick_actions"));
        SERVER_LINKS = create(Key.key("server_links"));
    }
}
