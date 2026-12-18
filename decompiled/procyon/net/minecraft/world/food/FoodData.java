// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.food;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.world.Difficulty;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;

public class FoodData
{
    private static final int DEFAULT_TICK_TIMER = 0;
    private static final float DEFAULT_EXHAUSTION_LEVEL = 0.0f;
    public int foodLevel;
    public float saturationLevel;
    public float exhaustionLevel;
    private int tickTimer;
    public int saturatedRegenRate;
    public int unsaturatedRegenRate;
    public int starvationRate;
    
    public FoodData() {
        this.foodLevel = 20;
        this.saturationLevel = 5.0f;
        this.saturatedRegenRate = 10;
        this.unsaturatedRegenRate = 80;
        this.starvationRate = 80;
    }
    
    private void add(final int nutrition, final float saturationLevel) {
        this.foodLevel = Mth.clamp(nutrition + this.foodLevel, 0, 20);
        this.saturationLevel = Mth.clamp(saturationLevel + this.saturationLevel, 0.0f, (float)this.foodLevel);
    }
    
    public void eat(final int nutrition, final float saturationModifier) {
        this.add(nutrition, FoodConstants.saturationByModifier(nutrition, saturationModifier));
    }
    
    public void eat(final FoodProperties foodProperties) {
        this.add(foodProperties.nutrition(), foodProperties.saturation());
    }
    
    public void eat(final FoodProperties foodProperties, final ItemStack stack, final ServerPlayer serverPlayer) {
        final int oldFoodLevel = this.foodLevel;
        final FoodLevelChangeEvent event = CraftEventFactory.callFoodLevelChangeEvent(serverPlayer, foodProperties.nutrition() + oldFoodLevel, stack);
        if (!event.isCancelled()) {
            this.add(event.getFoodLevel() - oldFoodLevel, foodProperties.saturation());
        }
        serverPlayer.getBukkitEntity().sendHealthUpdate();
    }
    
    public void tick(final ServerPlayer player) {
        final ServerLevel serverLevel = player.level();
        final Difficulty difficulty = serverLevel.getDifficulty();
        if (this.exhaustionLevel > 4.0f) {
            this.exhaustionLevel -= 4.0f;
            if (this.saturationLevel > 0.0f) {
                this.saturationLevel = Math.max(this.saturationLevel - 1.0f, 0.0f);
            }
            else if (difficulty != Difficulty.PEACEFUL) {
                final FoodLevelChangeEvent event = CraftEventFactory.callFoodLevelChangeEvent(player, Math.max(this.foodLevel - 1, 0));
                if (!event.isCancelled()) {
                    this.foodLevel = event.getFoodLevel();
                }
                player.connection.send(new ClientboundSetHealthPacket(player.getBukkitEntity().getScaledHealth(), this.foodLevel, this.saturationLevel));
            }
        }
        final boolean flag = serverLevel.getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION);
        if (flag && !UniverseConfig.revertFoodRegeneration && this.saturationLevel > 0.0f && player.isHurt() && this.foodLevel >= 20) {
            ++this.tickTimer;
            if (this.tickTimer >= this.saturatedRegenRate) {
                final float min = Math.min(this.saturationLevel, 6.0f);
                player.heal(min / 6.0f, EntityRegainHealthEvent.RegainReason.SATIATED, true);
                player.causeFoodExhaustion(min, EntityExhaustionEvent.ExhaustionReason.REGEN);
                this.tickTimer = 0;
            }
        }
        else if (flag && this.foodLevel >= 18 && player.isHurt()) {
            ++this.tickTimer;
            if (this.tickTimer >= this.unsaturatedRegenRate) {
                player.heal(1.0f, EntityRegainHealthEvent.RegainReason.SATIATED);
                player.causeFoodExhaustion(player.level().spigotConfig.regenExhaustion, EntityExhaustionEvent.ExhaustionReason.REGEN);
                this.tickTimer = 0;
            }
        }
        else if (this.foodLevel <= 0) {
            ++this.tickTimer;
            if (this.tickTimer >= this.starvationRate) {
                if (player.getHealth() > 10.0f || difficulty == Difficulty.HARD || (player.getHealth() > 1.0f && difficulty == Difficulty.NORMAL)) {
                    player.hurtServer(serverLevel, player.damageSources().starve(), 1.0f);
                }
                this.tickTimer = 0;
            }
        }
        else {
            this.tickTimer = 0;
        }
    }
    
    public void readAdditionalSaveData(final ValueInput input) {
        this.foodLevel = input.getIntOr("foodLevel", 20);
        this.tickTimer = input.getIntOr("foodTickTimer", 0);
        this.saturationLevel = input.getFloatOr("foodSaturationLevel", 5.0f);
        this.exhaustionLevel = input.getFloatOr("foodExhaustionLevel", 0.0f);
    }
    
    public void addAdditionalSaveData(final ValueOutput output) {
        output.putInt("foodLevel", this.foodLevel);
        output.putInt("foodTickTimer", this.tickTimer);
        output.putFloat("foodSaturationLevel", this.saturationLevel);
        output.putFloat("foodExhaustionLevel", this.exhaustionLevel);
    }
    
    public int getFoodLevel() {
        return this.foodLevel;
    }
    
    public boolean hasEnoughFood() {
        return this.getFoodLevel() > 6.0f;
    }
    
    public boolean needsFood() {
        return this.foodLevel < 20;
    }
    
    public void addExhaustion(final float exhaustion) {
        this.exhaustionLevel = Math.min(this.exhaustionLevel + exhaustion, 40.0f);
    }
    
    public float getSaturationLevel() {
        return this.saturationLevel;
    }
    
    public void setFoodLevel(final int foodLevel) {
        this.foodLevel = foodLevel;
    }
    
    public void setSaturation(final float saturationLevel) {
        this.saturationLevel = saturationLevel;
    }
}
