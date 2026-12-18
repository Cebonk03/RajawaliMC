/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.world;

import com.mojang.serialization.DataResult;
import io.papermc.paper.event.world.WorldGameRuleChangeEvent;
import net.minecraft.world.level.gamerules.GameRule;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftGameRule;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class PaperWorldGameRuleChangeEvent
extends WorldGameRuleChangeEvent {
    private static transient /* synthetic */ String TWTmeRIMFJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperWorldGameRuleChangeEvent(World world, @Nullable CommandSender commandSender, org.bukkit.GameRule<?> gameRule, String value) {
        super(world, commandSender, gameRule, value);
    }

    @Override
    public void setValue(String value) {
        ((GameRule)((CraftGameRule)this.gameRule).getHandle()).deserialize(value).ifError(error -> {
            throw CraftGameRule.INVALID_VALUE.apply(value, (DataResult.Error<?>)error);
        });
        super.setValue(value);
    }
}

