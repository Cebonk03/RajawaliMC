// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import java.util.Arrays;
import java.lang.reflect.Constructor;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public class EnderDragonPhase<T extends DragonPhaseInstance>
{
    private static EnderDragonPhase<?>[] phases;
    public static final EnderDragonPhase<DragonHoldingPatternPhase> HOLDING_PATTERN;
    public static final EnderDragonPhase<DragonStrafePlayerPhase> STRAFE_PLAYER;
    public static final EnderDragonPhase<DragonLandingApproachPhase> LANDING_APPROACH;
    public static final EnderDragonPhase<DragonLandingPhase> LANDING;
    public static final EnderDragonPhase<DragonTakeoffPhase> TAKEOFF;
    public static final EnderDragonPhase<DragonSittingFlamingPhase> SITTING_FLAMING;
    public static final EnderDragonPhase<DragonSittingScanningPhase> SITTING_SCANNING;
    public static final EnderDragonPhase<DragonSittingAttackingPhase> SITTING_ATTACKING;
    public static final EnderDragonPhase<DragonChargePlayerPhase> CHARGING_PLAYER;
    public static final EnderDragonPhase<DragonDeathPhase> DYING;
    public static final EnderDragonPhase<DragonHoverPhase> HOVERING;
    private final Class<? extends DragonPhaseInstance> instanceClass;
    private final int id;
    private final String name;
    
    private EnderDragonPhase(final int id, final Class<? extends DragonPhaseInstance> instanceClass, final String name) {
        this.id = id;
        this.instanceClass = instanceClass;
        this.name = name;
    }
    
    public DragonPhaseInstance createInstance(final EnderDragon dragon) {
        try {
            final Constructor<? extends DragonPhaseInstance> constructor = this.getConstructor();
            return (DragonPhaseInstance)constructor.newInstance(dragon);
        }
        catch (final Exception var3) {
            throw new Error(var3);
        }
    }
    
    protected Constructor<? extends DragonPhaseInstance> getConstructor() throws NoSuchMethodException {
        return this.instanceClass.getConstructor(EnderDragon.class);
    }
    
    public int getId() {
        return this.id;
    }
    
    @Override
    public String toString() {
        return this.name + " (#" + this.id;
    }
    
    public static EnderDragonPhase<?> getById(final int id) {
        return (id >= 0 && id < EnderDragonPhase.phases.length) ? EnderDragonPhase.phases[id] : EnderDragonPhase.HOLDING_PATTERN;
    }
    
    public static int getCount() {
        return EnderDragonPhase.phases.length;
    }
    
    private static <T extends DragonPhaseInstance> EnderDragonPhase<T> create(final Class<T> phase, final String name) {
        final EnderDragonPhase<T> enderDragonPhase = new EnderDragonPhase<T>(EnderDragonPhase.phases.length, phase, name);
        EnderDragonPhase.phases = Arrays.copyOf(EnderDragonPhase.phases, EnderDragonPhase.phases.length + 1);
        return (EnderDragonPhase<T>)(EnderDragonPhase.phases[enderDragonPhase.getId()] = enderDragonPhase);
    }
    
    static {
        EnderDragonPhase.phases = new EnderDragonPhase[0];
        HOLDING_PATTERN = create(DragonHoldingPatternPhase.class, "HoldingPattern");
        STRAFE_PLAYER = create(DragonStrafePlayerPhase.class, "StrafePlayer");
        LANDING_APPROACH = create(DragonLandingApproachPhase.class, "LandingApproach");
        LANDING = create(DragonLandingPhase.class, "Landing");
        TAKEOFF = create(DragonTakeoffPhase.class, "Takeoff");
        SITTING_FLAMING = create(DragonSittingFlamingPhase.class, "SittingFlaming");
        SITTING_SCANNING = create(DragonSittingScanningPhase.class, "SittingScanning");
        SITTING_ATTACKING = create(DragonSittingAttackingPhase.class, "SittingAttacking");
        CHARGING_PLAYER = create(DragonChargePlayerPhase.class, "ChargingPlayer");
        DYING = create(DragonDeathPhase.class, "Dying");
        HOVERING = create(DragonHoverPhase.class, "Hover");
    }
}
