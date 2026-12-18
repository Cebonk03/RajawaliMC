/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.action;

import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.minecraft.commands.functions.StringTemplate;

public record CommandTemplateActionImpl(String template) implements DialogAction.CommandTemplateAction
{
    private static transient /* synthetic */ String RDfZrnAfjb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CommandTemplateActionImpl {
        StringTemplate.fromString(template);
    }
}

