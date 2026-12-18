/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function11;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;

final class PlayerTeam$Packed$$Lambda
implements Function11 {
    private static transient /* synthetic */ String cthhikXtoM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerTeam$Packed$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10, Object object11) {
        return new PlayerTeam.Packed((String)object, (Optional)object2, (Optional)object3, (Boolean)object4, (Boolean)object5, (Component)object6, (Component)object7, (Team.Visibility)object8, (Team.Visibility)object9, (Team.CollisionRule)object10, (List)object11);
    }
}

