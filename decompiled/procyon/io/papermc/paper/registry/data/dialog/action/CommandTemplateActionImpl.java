// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.action;

import net.minecraft.commands.functions.StringTemplate;

record CommandTemplateActionImpl(String template) implements DialogAction.CommandTemplateAction {
    public CommandTemplateActionImpl {
        StringTemplate.fromString(template);
    }
}
