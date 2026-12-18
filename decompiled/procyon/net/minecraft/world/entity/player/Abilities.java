// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class Abilities
{
    private static final boolean DEFAULT_INVULNERABLE = false;
    private static final boolean DEFAULY_FLYING = false;
    private static final boolean DEFAULT_MAY_FLY = false;
    private static final boolean DEFAULT_INSTABUILD = false;
    private static final boolean DEFAULT_MAY_BUILD = true;
    private static final float DEFAULT_FLYING_SPEED = 0.05f;
    private static final float DEFAULT_WALKING_SPEED = 0.1f;
    public boolean invulnerable;
    public boolean flying;
    public boolean mayfly;
    public boolean instabuild;
    public boolean mayBuild;
    public float flyingSpeed;
    public float walkingSpeed;
    
    public Abilities() {
        this.mayBuild = true;
        this.flyingSpeed = 0.05f;
        this.walkingSpeed = 0.1f;
    }
    
    public float getFlyingSpeed() {
        return this.flyingSpeed;
    }
    
    public void setFlyingSpeed(final float flyingSpeed) {
        this.flyingSpeed = flyingSpeed;
    }
    
    public float getWalkingSpeed() {
        return this.walkingSpeed;
    }
    
    public void setWalkingSpeed(final float walkingSpeed) {
        this.walkingSpeed = walkingSpeed;
    }
    
    public Packed pack() {
        return new Packed(this.invulnerable, this.flying, this.mayfly, this.instabuild, this.mayBuild, this.flyingSpeed, this.walkingSpeed);
    }
    
    public void apply(final Packed abilities) {
        this.invulnerable = abilities.invulnerable;
        this.flying = abilities.flying;
        this.mayfly = abilities.mayFly;
        this.instabuild = abilities.instabuild;
        this.mayBuild = abilities.mayBuild;
        this.flyingSpeed = abilities.flyingSpeed;
        this.walkingSpeed = abilities.walkingSpeed;
    }
    
    record Packed(boolean invulnerable, boolean flying, boolean mayFly, boolean instabuild, boolean mayBuild, float flyingSpeed, float walkingSpeed) {
        public static final Codec<Packed> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.fieldOf("invulnerable").orElse(false).forGetter(Packed::invulnerable), Codec.BOOL.fieldOf("flying").orElse(false).forGetter(Packed::flying), Codec.BOOL.fieldOf("mayfly").orElse(false).forGetter(Packed::mayFly), Codec.BOOL.fieldOf("instabuild").orElse(false).forGetter(Packed::instabuild), Codec.BOOL.fieldOf("mayBuild").orElse(true).forGetter(Packed::mayBuild), Codec.FLOAT.fieldOf("flySpeed").orElse(0.05f).forGetter(Packed::flyingSpeed), Codec.FLOAT.fieldOf("walkSpeed").orElse(0.1f).forGetter(Packed::walkingSpeed)).apply(instance, Packed::new));
        }
    }
}
