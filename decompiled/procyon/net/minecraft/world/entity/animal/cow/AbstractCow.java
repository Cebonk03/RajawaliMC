// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.cow;

import net.minecraft.world.entity.Pose;
import org.bukkit.event.player.PlayerBucketFillEvent;
import net.minecraft.world.item.ItemUtils;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.animal.Animal;

public abstract class AbstractCow extends Animal
{
    private static final EntityDimensions BABY_DIMENSIONS;
    
    public AbstractCow(final EntityType<? extends AbstractCow> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        super.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.25, GlobalTemptationLookup.COW_FOOD, false));
        super.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.COW_FOOD);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.COW_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.COW_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public float getSoundVolume() {
        return 0.4f;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.BUCKET) || this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        final PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(player.level(), player, this.blockPosition(), this.blockPosition(), null, itemInHand, Items.MILK_BUCKET, hand);
        if (event.isCancelled()) {
            player.containerMenu.sendAllDataToRemote();
            return InteractionResult.PASS;
        }
        player.playSound(SoundEvents.COW_MILK, 1.0f, 1.0f);
        final ItemStack itemStack = ItemUtils.createFilledResult(itemInHand, player, CraftItemStack.asNMSCopy(event.getItemStack()));
        player.setItemInHand(hand, itemStack);
        return InteractionResult.SUCCESS;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? AbstractCow.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    static {
        BABY_DIMENSIONS = EntityType.COW.getDimensions().scale(0.5f).withEyeHeight(0.665f);
    }
}
