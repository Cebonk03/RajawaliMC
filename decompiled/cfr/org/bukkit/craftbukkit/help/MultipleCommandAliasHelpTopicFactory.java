/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.help;

import org.bukkit.command.MultipleCommandAlias;
import org.bukkit.craftbukkit.help.MultipleCommandAliasHelpTopic;
import org.bukkit.help.HelpTopic;
import org.bukkit.help.HelpTopicFactory;

public class MultipleCommandAliasHelpTopicFactory
implements HelpTopicFactory<MultipleCommandAlias> {
    private static transient /* synthetic */ String bjscdjqOFs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public HelpTopic createTopic(MultipleCommandAlias multipleCommandAlias) {
        return new MultipleCommandAliasHelpTopic(multipleCommandAlias);
    }
}

