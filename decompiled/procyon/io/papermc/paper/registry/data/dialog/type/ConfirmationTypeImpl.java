// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;

record ConfirmationTypeImpl(ActionButton yesButton, ActionButton noButton) implements ConfirmationType {}
