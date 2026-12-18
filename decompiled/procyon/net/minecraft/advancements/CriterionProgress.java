// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import net.minecraft.network.FriendlyByteBuf;
import java.time.Instant;

public class CriterionProgress
{
    private Instant obtained;
    
    public CriterionProgress() {
    }
    
    public CriterionProgress(final Instant obtained) {
        this.obtained = obtained;
    }
    
    public boolean isDone() {
        return this.obtained != null;
    }
    
    public void grant() {
        this.obtained = Instant.now();
    }
    
    public void revoke() {
        this.obtained = null;
    }
    
    public Instant getObtained() {
        return this.obtained;
    }
    
    @Override
    public String toString() {
        return "CriterionProgress{obtained=" + String.valueOf((this.obtained == null) ? "false" : this.obtained);
    }
    
    public void serializeToNetwork(final FriendlyByteBuf buffer) {
        buffer.writeNullable(this.obtained, FriendlyByteBuf::writeInstant);
    }
    
    public static CriterionProgress fromNetwork(final FriendlyByteBuf buffer) {
        final CriterionProgress criterionProgress = new CriterionProgress();
        criterionProgress.obtained = buffer.readNullable(FriendlyByteBuf::readInstant);
        return criterionProgress;
    }
}
