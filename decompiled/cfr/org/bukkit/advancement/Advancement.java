/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.advancement;

import io.papermc.paper.advancement.AdvancementDisplay;
import java.util.Collection;
import net.kyori.adventure.text.Component;
import org.bukkit.Keyed;
import org.bukkit.advancement.AdvancementRequirements;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface Advancement
extends Keyed {
    @NotNull
    public Collection<String> getCriteria();

    @NotNull
    public AdvancementRequirements getRequirements();

    @Nullable
    public AdvancementDisplay getDisplay();

    @NotNull
    public Component displayName();

    @Nullable
    public Advancement getParent();

    @NotNull
    public @Unmodifiable Collection<Advancement> getChildren();

    @NotNull
    public Advancement getRoot();
}

