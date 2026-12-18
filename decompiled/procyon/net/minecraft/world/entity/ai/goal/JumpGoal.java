// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;

public abstract class JumpGoal extends Goal
{
    public JumpGoal() {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }
}
