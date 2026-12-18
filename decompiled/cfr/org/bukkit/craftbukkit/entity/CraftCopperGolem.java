/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperShearable;
import io.papermc.paper.world.WeatheringCopperState;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.minecraft.world.level.block.WeatheringCopper;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftGolem;
import org.bukkit.entity.CopperGolem;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftCopperGolem
extends CraftGolem
implements CopperGolem,
PaperShearable {
    private static transient /* synthetic */ String QDXCIPLHhU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCopperGolem(CraftServer server, net.minecraft.world.entity.animal.golem.CopperGolem entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.golem.CopperGolem getHandle() {
        return (net.minecraft.world.entity.animal.golem.CopperGolem)this.entity;
    }

    @Override
    public WeatheringCopperState getWeatheringState() {
        return WeatheringCopperState.valueOf(this.getHandle().getWeatherState().name());
    }

    @Override
    public void setWeatheringState(WeatheringCopperState state) {
        Preconditions.checkArgument(state != null, "state cannot be null");
        this.getHandle().setWeatherState(WeatheringCopper.WeatherState.valueOf(state.name()));
    }

    @Override
    public CopperGolem.Oxidizing getOxidizing() {
        long value = this.getHandle().nextWeatheringTick;
        if (value == -1L) {
            return CopperGolem.Oxidizing.unset();
        }
        if (value == -2L) {
            return CopperGolem.Oxidizing.waxed();
        }
        if (value < 0L) {
            value = 0L;
        }
        return CopperGolem.Oxidizing.atTime(value);
    }

    @Override
    public void setOxidizing(CopperGolem.Oxidizing oxidizing) {
        Preconditions.checkArgument(oxidizing != null, "oxidizing cannot be null");
        CopperGolem.Oxidizing oxidizing2 = oxidizing;
        Objects.requireNonNull(oxidizing2);
        CopperGolem.Oxidizing oxidizing3 = oxidizing2;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{CopperGolem.Oxidizing.Waxed.class, CopperGolem.Oxidizing.Unset.class, CopperGolem.Oxidizing.AtTime.class}, (Object)oxidizing3, n)) {
            case 0: {
                CopperGolem.Oxidizing.Waxed waxed = (CopperGolem.Oxidizing.Waxed)oxidizing3;
                this.getHandle().nextWeatheringTick = -2L;
                break;
            }
            case 1: {
                CopperGolem.Oxidizing.Unset unset = (CopperGolem.Oxidizing.Unset)oxidizing3;
                this.getHandle().nextWeatheringTick = -1L;
                break;
            }
            case 2: {
                CopperGolem.Oxidizing.AtTime atTime = (CopperGolem.Oxidizing.AtTime)oxidizing3;
                this.getHandle().nextWeatheringTick = atTime.time();
                break;
            }
            default: {
                throw new IllegalStateException("Unexpected value: " + String.valueOf(oxidizing));
            }
        }
    }
}

