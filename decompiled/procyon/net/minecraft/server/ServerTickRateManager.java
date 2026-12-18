// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import net.minecraft.util.TimeUtil;
import net.minecraft.network.protocol.game.ClientboundTickingStepPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.world.TickRateManager;

public class ServerTickRateManager extends TickRateManager
{
    private long remainingSprintTicks;
    private long sprintTickStartTime;
    private long sprintTimeSpend;
    private long scheduledCurrentSprintTicks;
    private boolean previousIsFrozen;
    private final MinecraftServer server;
    private boolean silent;
    
    public ServerTickRateManager(final MinecraftServer server) {
        this.remainingSprintTicks = 0L;
        this.sprintTickStartTime = 0L;
        this.sprintTimeSpend = 0L;
        this.scheduledCurrentSprintTicks = 0L;
        this.previousIsFrozen = false;
        this.server = server;
    }
    
    public boolean isSprinting() {
        return this.scheduledCurrentSprintTicks > 0L;
    }
    
    @Override
    public void setFrozen(final boolean frozen) {
        super.setFrozen(frozen);
        this.updateStateToClients();
    }
    
    private void updateStateToClients() {
        this.server.getPlayerList().broadcastAll(ClientboundTickingStatePacket.from(this));
    }
    
    private void updateStepTicks() {
        this.server.getPlayerList().broadcastAll(ClientboundTickingStepPacket.from(this));
    }
    
    public boolean stepGameIfPaused(final int ticks) {
        if (!this.isFrozen()) {
            return false;
        }
        super.frozenTicksToRun = ticks;
        this.updateStepTicks();
        return true;
    }
    
    public boolean stopStepping() {
        if (super.frozenTicksToRun > 0) {
            super.frozenTicksToRun = 0;
            this.updateStepTicks();
            return true;
        }
        return false;
    }
    
    public boolean stopSprinting() {
        if (this.remainingSprintTicks > 0L) {
            this.finishTickSprint();
            return true;
        }
        return false;
    }
    
    public boolean requestGameToSprint(final int sprintTime) {
        return this.requestGameToSprint(sprintTime, false);
    }
    
    public boolean requestGameToSprint(final int sprintTime, final boolean silent) {
        if (!this.isSprinting()) {
            this.silent = silent;
        }
        final boolean flag = this.remainingSprintTicks > 0L;
        this.sprintTimeSpend = 0L;
        this.scheduledCurrentSprintTicks = sprintTime;
        this.remainingSprintTicks = sprintTime;
        this.previousIsFrozen = this.isFrozen();
        this.setFrozen(false);
        return flag;
    }
    
    private void finishTickSprint() {
        final long l = this.scheduledCurrentSprintTicks - this.remainingSprintTicks;
        final double d = Math.max(1.0, (double)this.sprintTimeSpend) / TimeUtil.NANOSECONDS_PER_MILLISECOND;
        final int i = (int)(TimeUtil.MILLISECONDS_PER_SECOND * l / d);
        final String string = String.format(Locale.ROOT, "%.2f", (l == 0L) ? this.millisecondsPerTick() : (d / l));
        this.scheduledCurrentSprintTicks = 0L;
        this.sprintTimeSpend = 0L;
        if (!this.silent) {
            this.server.createCommandSourceStack().sendSuccess(() -> Component.translatable("commands.tick.sprint.report", i, string), true);
        }
        this.silent = false;
        this.remainingSprintTicks = 0L;
        this.setFrozen(this.previousIsFrozen);
        this.server.onTickRateChanged();
    }
    
    public boolean checkShouldSprintThisTick() {
        if (!super.runGameElements) {
            return false;
        }
        if (this.remainingSprintTicks > 0L) {
            this.sprintTickStartTime = System.nanoTime();
            --this.remainingSprintTicks;
            return true;
        }
        this.finishTickSprint();
        return false;
    }
    
    public void endTickWork() {
        this.sprintTimeSpend += System.nanoTime() - this.sprintTickStartTime;
    }
    
    @Override
    public void setTickRate(final float tickRate) {
        super.setTickRate(tickRate);
        this.server.onTickRateChanged();
        this.updateStateToClients();
    }
    
    public void updateJoiningPlayer(final ServerPlayer player) {
        player.connection.send(ClientboundTickingStatePacket.from(this));
        player.connection.send(ClientboundTickingStepPacket.from(this));
    }
}
