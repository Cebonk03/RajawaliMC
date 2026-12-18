// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.core.Vec3i;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import com.google.common.collect.Lists;
import java.util.List;

public class PotentialCalculator
{
    private final List<PointCharge> charges;
    
    public PotentialCalculator() {
        this.charges = (List<PointCharge>)Lists.newArrayList();
    }
    
    public void addCharge(final BlockPos pos, final double charge) {
        if (charge != 0.0) {
            this.charges.add(new PointCharge(pos, charge));
        }
    }
    
    public double getPotentialEnergyChange(final BlockPos pos, final double charge) {
        if (charge == 0.0) {
            return 0.0;
        }
        double d = 0.0;
        for (final PointCharge pointCharge : this.charges) {
            d += pointCharge.getPotentialChange(pos);
        }
        return d * charge;
    }
    
    static class PointCharge
    {
        private final BlockPos pos;
        private final double charge;
        
        public PointCharge(final BlockPos pos, final double charge) {
            this.pos = pos;
            this.charge = charge;
        }
        
        public double getPotentialChange(final BlockPos pos) {
            final double d = this.pos.distSqr(pos);
            return (d == 0.0) ? Double.POSITIVE_INFINITY : (this.charge / Math.sqrt(d));
        }
    }
}
