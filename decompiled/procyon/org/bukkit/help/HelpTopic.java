// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.help;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;

public abstract class HelpTopic
{
    protected String name;
    protected String shortText;
    protected String fullText;
    protected String amendedPermission;
    
    public HelpTopic() {
        this.name = "";
        this.shortText = "";
        this.fullText = "";
        this.amendedPermission = null;
    }
    
    public abstract boolean canSee(@NotNull final CommandSender p0);
    
    public void amendCanSee(@Nullable final String amendedPermission) {
        this.amendedPermission = amendedPermission;
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    @NotNull
    public String getShortText() {
        return this.shortText;
    }
    
    @NotNull
    public String getFullText(@NotNull final CommandSender forWho) {
        return this.fullText;
    }
    
    public void amendTopic(@Nullable final String amendedShortText, @Nullable final String amendedFullText) {
        this.shortText = this.applyAmendment(this.shortText, amendedShortText);
        this.fullText = this.applyAmendment(this.fullText, amendedFullText);
    }
    
    @NotNull
    protected String applyAmendment(@NotNull final String baseText, @Nullable final String amendment) {
        if (amendment == null) {
            return baseText;
        }
        return amendment.replaceAll("<text>", baseText);
    }
}
