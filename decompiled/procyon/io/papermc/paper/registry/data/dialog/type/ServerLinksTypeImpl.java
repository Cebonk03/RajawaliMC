// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.ActionButton;

record ServerLinksTypeImpl(ActionButton exitAction, int columns, int buttonWidth) implements ServerLinksType {
    public ServerLinksTypeImpl {
        Preconditions.checkArgument(columns > 0, (Object)"columns must be greater than 0");
        Preconditions.checkArgument(buttonWidth >= 1 && buttonWidth <= 1024, (Object)"buttonWidth must be between 1 and 1024");
    }
}
