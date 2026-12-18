// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.schedule;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class Activity
{
    public static final Activity CORE;
    public static final Activity IDLE;
    public static final Activity WORK;
    public static final Activity PLAY;
    public static final Activity REST;
    public static final Activity MEET;
    public static final Activity PANIC;
    public static final Activity RAID;
    public static final Activity PRE_RAID;
    public static final Activity HIDE;
    public static final Activity FIGHT;
    public static final Activity CELEBRATE;
    public static final Activity ADMIRE_ITEM;
    public static final Activity AVOID;
    public static final Activity RIDE;
    public static final Activity PLAY_DEAD;
    public static final Activity LONG_JUMP;
    public static final Activity RAM;
    public static final Activity TONGUE;
    public static final Activity SWIM;
    public static final Activity LAY_SPAWN;
    public static final Activity SNIFF;
    public static final Activity INVESTIGATE;
    public static final Activity ROAR;
    public static final Activity EMERGE;
    public static final Activity DIG;
    private final String name;
    private final int hashCode;
    
    private Activity(final String name) {
        this.name = name;
        this.hashCode = name.hashCode();
    }
    
    public String getName() {
        return this.name;
    }
    
    private static Activity register(final String key) {
        return Registry.register(BuiltInRegistries.ACTIVITY, key, new Activity(key));
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final Activity activity = (Activity)other;
            return this.name.equals(activity.name);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    @Override
    public String toString() {
        return this.getName();
    }
    
    static {
        CORE = register("core");
        IDLE = register("idle");
        WORK = register("work");
        PLAY = register("play");
        REST = register("rest");
        MEET = register("meet");
        PANIC = register("panic");
        RAID = register("raid");
        PRE_RAID = register("pre_raid");
        HIDE = register("hide");
        FIGHT = register("fight");
        CELEBRATE = register("celebrate");
        ADMIRE_ITEM = register("admire_item");
        AVOID = register("avoid");
        RIDE = register("ride");
        PLAY_DEAD = register("play_dead");
        LONG_JUMP = register("long_jump");
        RAM = register("ram");
        TONGUE = register("tongue");
        SWIM = register("swim");
        LAY_SPAWN = register("lay_spawn");
        SNIFF = register("sniff");
        INVESTIGATE = register("investigate");
        ROAR = register("roar");
        EMERGE = register("emerge");
        DIG = register("dig");
    }
}
