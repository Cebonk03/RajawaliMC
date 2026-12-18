/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;

public class PotentialCalculator {
    private final List<PointCharge> charges = Lists.newArrayList();
    private static transient /* synthetic */ String zSdjqhjthQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void addCharge(BlockPos pos, double charge) {
        if (charge != 0.0) {
            this.charges.add(new PointCharge(pos, charge));
        }
    }

    public double getPotentialEnergyChange(BlockPos pos, double charge) {
        if (charge == 0.0) {
            return 0.0;
        }
        double d = 0.0;
        for (PointCharge pointCharge : this.charges) {
            d += pointCharge.getPotentialChange(pos);
        }
        return d * charge;
    }

    static class PointCharge {
        private final BlockPos pos;
        private final double charge;
        private static transient /* synthetic */ String ClMwJIPCEJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PointCharge(BlockPos pos, double charge) {
            this.pos = pos;
            this.charge = charge;
        }

        public double getPotentialChange(BlockPos pos) {
            double d = this.pos.distSqr(pos);
            return d == 0.0 ? Double.POSITIVE_INFINITY : this.charge / Math.sqrt(d);
        }
    }
}

