// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.event;

import com.google.common.base.Functions;
import gg.hoplite.silvera.event.world.EndPortalTargetWorldEvent;
import org.bukkit.Sound;
import net.kyori.adventure.text.ComponentLike;
import net.minecraft.world.LockCode;
import net.minecraft.world.level.block.entity.BlockEntity;
import io.papermc.paper.event.world.PaperWorldGameRuleChangeEvent;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.command.CommandSender;
import net.minecraft.world.level.gamerules.GameRule;
import io.papermc.paper.event.entity.ItemTransportingEntityValidateTargetEvent;
import net.minecraft.world.entity.PathfinderMob;
import io.papermc.paper.connection.HorriblePlayerLoginEventHack;
import org.bukkit.event.player.PlayerLoginEvent;
import io.papermc.paper.event.connection.PlayerConnectionValidateLoginEvent;
import net.minecraft.server.MinecraftServer;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import io.papermc.paper.connection.PlayerConnection;
import net.minecraft.server.players.PlayerList;
import io.papermc.paper.event.entity.EntityFertilizeEggEvent;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.event.block.BlockDispenseEvent;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.BlockSource;
import io.papermc.paper.event.block.BlockPreDispenseEvent;
import io.papermc.paper.event.block.BlockFailedDispenseEvent;
import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
import net.minecraft.world.entity.monster.Witch;
import com.destroystokyo.paper.event.player.PlayerUseUnknownEntityEvent;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.entity.Explosive;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.craftbukkit.CraftExplosionResult;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.PortalType;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.player.PlayerRecipeBookClickEvent;
import org.bukkit.inventory.Recipe;
import org.bukkit.event.block.TNTPrimeEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.Chunk;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.craftbukkit.CraftChunk;
import net.minecraft.world.level.ChunkPos;
import org.bukkit.event.entity.PiglinBarterEvent;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.entity.ArrowBodyCountChangeEvent;
import org.bukkit.event.entity.EntitySpellCastEvent;
import org.bukkit.craftbukkit.entity.CraftSpellcaster;
import org.bukkit.entity.Spellcaster;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.event.entity.StriderTemperatureChangeEvent;
import net.minecraft.world.entity.monster.Strider;
import org.bukkit.craftbukkit.CraftLootTable;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.bukkit.event.world.LootGenerateEvent;
import net.minecraft.world.level.storage.loot.LootContext;
import org.bukkit.event.raid.RaidSpawnWaveEvent;
import net.minecraft.world.entity.raid.Raider;
import org.bukkit.event.raid.RaidStopEvent;
import org.bukkit.event.raid.RaidFinishEvent;
import org.bukkit.World;
import org.bukkit.event.raid.RaidTriggerEvent;
import org.bukkit.craftbukkit.CraftRaid;
import net.minecraft.world.entity.raid.Raid;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.event.player.PlayerRecipeDiscoverEvent;
import org.bukkit.event.entity.BatToggleSleepEvent;
import org.bukkit.entity.Bat;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.potion.PotionEffect;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.entity.EntityToggleSwimEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.block.VaultDisplayItemEvent;
import org.bukkit.event.block.BlockDispenseLootEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import org.bukkit.block.TrialSpawner;
import org.bukkit.event.entity.TrialSpawnerSpawnEvent;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import com.destroystokyo.paper.event.inventory.PrepareResultEvent;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.event.entity.FireworkExplodeEvent;
import org.bukkit.entity.Firework;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.EntityType;
import org.bukkit.event.player.PlayerStatisticIncrementEvent;
import org.bukkit.Statistic;
import org.bukkit.craftbukkit.CraftStatistic;
import net.minecraft.stats.Stat;
import org.bukkit.event.player.PlayerShearEntityEvent;
import com.google.common.collect.Lists;
import org.bukkit.event.block.BlockShearEntityEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import org.bukkit.event.player.PlayerUnleashEntityEvent;
import net.minecraft.world.entity.Leashable;
import org.bukkit.event.player.PlayerRecipeBookSettingsChangeEvent;
import net.minecraft.world.inventory.RecipeBookType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.meta.BookMeta;
import net.minecraft.world.level.Explosion;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.Note;
import org.bukkit.Instrument;
import org.bukkit.event.block.NotePlayEvent;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import com.destroystokyo.paper.event.entity.ProjectileCollideEvent;
import org.bukkit.event.block.CrafterCraftEvent;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.bukkit.event.entity.EntityBreakDoorEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.entity.Creeper;
import org.bukkit.event.entity.CreeperPowerEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import com.destroystokyo.paper.event.entity.EntityZapEvent;
import org.bukkit.event.entity.HorseJumpEvent;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Pig;
import org.bukkit.event.entity.PigZapEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.event.block.FluidLevelChangeEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerItemMendEvent;
import org.bukkit.event.player.PlayerExpCooldownChangeEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import java.util.EnumMap;
import java.util.function.BiConsumer;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import net.minecraft.world.damagesource.DamageTypes;
import org.bukkit.entity.TNTPrimed;
import net.minecraft.tags.DamageTypeTags;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.SoundCategory;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.attribute.Attribute;
import java.util.function.Consumer;
import org.bukkit.event.entity.PlayerDeathEvent;
import io.papermc.paper.util.TransformingRandomAccessList;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import com.google.common.util.concurrent.Runnables;
import org.bukkit.event.entity.EntityDeathEvent;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.event.block.BlockSpreadEvent;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.event.block.MoistureChangeEvent;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.event.block.BlockFadeEvent;
import io.papermc.paper.event.entity.WaterBottleSplashEvent;
import java.util.Set;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.PotionSplashEvent;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.event.entity.EntityTameEvent;
import net.minecraft.world.entity.Mob;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.Cancellable;
import com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent;
import net.minecraft.world.entity.ExperienceOrb;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.VillagerCareerChangeEvent;
import net.minecraft.world.entity.npc.villager.Villager;
import org.bukkit.event.entity.EntityShootBowEvent;
import java.util.Collections;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftVector;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import net.minecraft.world.item.Items;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import net.minecraft.world.item.context.UseOnContext;
import org.bukkit.craftbukkit.entity.CraftItem;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.block.BlockPlaceEvent;
import java.util.Iterator;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.block.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.event.block.BellResonateEvent;
import java.util.stream.Stream;
import org.bukkit.block.BlockFace;
import io.papermc.paper.event.block.BellRingEvent;
import net.minecraft.core.Direction;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.event.inventory.TradeSelectEvent;
import net.minecraft.world.inventory.MerchantMenu;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.player.PlayerBucketFishEvent;
import org.bukkit.entity.Fish;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import java.util.ArrayList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.Collection;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import java.util.List;
import net.minecraft.world.InteractionHand;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Animals;
import org.bukkit.event.entity.EntityEnterLoveModeEvent;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.event.player.PlayerBedEnterEvent;
import net.minecraft.util.Unit;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.attribute.EnvironmentAttributes;
import io.papermc.paper.block.bed.BedRuleResult;
import io.papermc.paper.block.bed.BedEnterActionImpl;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.Component;
import io.papermc.paper.block.bed.BedEnterProblem;
import io.papermc.paper.block.bed.BedEnterAction;
import io.papermc.paper.event.player.PlayerBedFailEnterEvent;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.attribute.BedRule;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.sign.Side;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.block.Sign;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.player.PlayerSignOpenEvent;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import net.minecraft.world.level.Level;
import io.papermc.paper.event.block.BlockLockCheckEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.inventory.ItemStack;
import java.util.function.Function;
import net.minecraft.core.BlockPos;

public class CraftEventFactory
{
    public static BlockPos sourceBlockOverride;
    public static final ThreadLocal<BlockPos> sourceBlockOverrideLocal;
    private static final Function<ItemStack, Entity.DefaultDrop> FROM_FUNCTION;
    private static final com.google.common.base.Function<? super Double, Double> ZERO;
    private static BlockLockCheckEvent LAST_BLOCK_LOCK_CHECK_EVENT;
    
    private static boolean canBuild(final Level world, final Player player, final int x, final int z) {
        return world.mayInteract(((CraftPlayer)player).getHandle(), new BlockPos(x, 0, z));
    }
    
    public static boolean callPlayerSignOpenEvent(final net.minecraft.world.entity.player.Player player, final SignBlockEntity signBlockEntity, final boolean front, final PlayerSignOpenEvent.Cause cause) {
        final Block block = CraftBlock.at(signBlockEntity.getLevel(), signBlockEntity.getBlockPos());
        final Sign sign = (Sign)CraftBlockStates.getBlockState(block);
        final Side side = front ? Side.FRONT : Side.BACK;
        return callPlayerSignOpenEvent((Player)player.getBukkitEntity(), sign, side, cause);
    }
    
    public static boolean callPlayerSignOpenEvent(final Player player, final Sign sign, final Side side, final PlayerSignOpenEvent.Cause cause) {
        final PlayerSignOpenEvent event = new PlayerSignOpenEvent(player, sign, side, cause);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static Pair<PlayerBedFailEnterEvent.FailReason, BedEnterAction> asFailReason(final net.minecraft.world.entity.player.Player player, final BedRule bedRule, final net.minecraft.world.entity.player.Player.BedSleepingProblem sleepingProblem) {
        PlayerBedFailEnterEvent.FailReason failReason = null;
        BedEnterProblem enterProblem = null;
        Component errorMessage = sleepingProblem.message();
        if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM) {
            failReason = PlayerBedFailEnterEvent.FailReason.OTHER_PROBLEM;
            enterProblem = BedEnterProblem.OTHER;
        }
        else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE) {
            failReason = PlayerBedFailEnterEvent.FailReason.NOT_SAFE;
            enterProblem = BedEnterProblem.NOT_SAFE;
        }
        else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.OBSTRUCTED) {
            failReason = PlayerBedFailEnterEvent.FailReason.OBSTRUCTED;
            enterProblem = BedEnterProblem.OBSTRUCTED;
        }
        else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.TOO_FAR_AWAY) {
            failReason = PlayerBedFailEnterEvent.FailReason.TOO_FAR_AWAY;
            enterProblem = BedEnterProblem.TOO_FAR_AWAY;
        }
        else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.EXPLOSION) {
            failReason = PlayerBedFailEnterEvent.FailReason.EXPLOSION;
            enterProblem = BedEnterProblem.EXPLOSION;
            errorMessage = bedRule.errorMessage().orElse(null);
        }
        else if (bedRule.canSleep() == BedRule.Rule.NEVER) {
            failReason = PlayerBedFailEnterEvent.FailReason.NOT_POSSIBLE_HERE;
        }
        else if (bedRule.canSleep() == BedRule.Rule.WHEN_DARK) {
            failReason = PlayerBedFailEnterEvent.FailReason.NOT_POSSIBLE_NOW;
        }
        if (failReason == null) {
            failReason = PlayerBedFailEnterEvent.FailReason.OTHER_PROBLEM;
            enterProblem = BedEnterProblem.OTHER;
        }
        return (Pair<PlayerBedFailEnterEvent.FailReason, BedEnterAction>)Pair.of(failReason, new BedEnterActionImpl(asBedRuleResult(bedRule.canSleep(), bedRule.canSleep().test(player.level())), asBedRuleResult(bedRule.canSetSpawn(), bedRule.canSetSpawn().test(player.level())), enterProblem, (errorMessage == null) ? null : PaperAdventure.asAdventure(errorMessage)));
    }
    
    public static BedRuleResult asBedRuleResult(final BedRule.Rule rule, final boolean value) {
        if (rule == BedRule.Rule.ALWAYS) {
            return BedRuleResult.ALLOWED;
        }
        if (rule == BedRule.Rule.WHEN_DARK) {
            if (value) {
                return BedRuleResult.ALLOWED;
            }
            return BedRuleResult.TOO_MUCH_LIGHT;
        }
        else {
            if (rule == BedRule.Rule.NEVER) {
                return BedRuleResult.NEVER;
            }
            throw new IllegalArgumentException(rule.toString());
        }
    }
    
    public static PlayerBedFailEnterEvent callPlayerBedFailEnterEvent(final net.minecraft.world.entity.player.Player player, final BlockPos bed, final net.minecraft.world.entity.player.Player.BedSleepingProblem bedSleepingProblem) {
        final BedRule bedRule = player.level().environmentAttributes().getDimensionValue(EnvironmentAttributes.BED_RULE);
        final Pair<PlayerBedFailEnterEvent.FailReason, BedEnterAction> actionPair = asFailReason(player, bedRule, bedSleepingProblem);
        final PlayerBedFailEnterEvent event = new PlayerBedFailEnterEvent((Player)player.getBukkitEntity(), actionPair.getFirst(), CraftBlock.at(player.level(), bed), bedSleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.EXPLOSION, actionPair.getSecond().errorMessage(), actionPair.getSecond());
        event.callEvent();
        return event;
    }
    
    public static Either<net.minecraft.world.entity.player.Player.BedSleepingProblem, Unit> callPlayerBedEnterEvent(final net.minecraft.world.entity.player.Player player, final BlockPos bed, final Either<net.minecraft.world.entity.player.Player.BedSleepingProblem, Unit> nmsBedResult) {
        final BedRule bedRule = player.level().environmentAttributes().getDimensionValue(EnvironmentAttributes.BED_RULE);
        final Pair<PlayerBedEnterEvent.BedEnterResult, BedEnterActionImpl> bedEnterResult = nmsBedResult.mapBoth(sleepingProblem -> {
            PlayerBedEnterEvent.BedEnterResult enterResult = null;
            BedEnterProblem enterProblem = null;
            Component errorMessage = sleepingProblem.message();
            if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.OTHER_PROBLEM;
                enterProblem = BedEnterProblem.OTHER;
            }
            else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.NOT_SAFE;
                enterProblem = BedEnterProblem.NOT_SAFE;
            }
            else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.OBSTRUCTED) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.OBSTRUCTED;
                enterProblem = BedEnterProblem.OBSTRUCTED;
            }
            else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.TOO_FAR_AWAY) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.TOO_FAR_AWAY;
                enterProblem = BedEnterProblem.TOO_FAR_AWAY;
            }
            else if (sleepingProblem == net.minecraft.world.entity.player.Player.BedSleepingProblem.EXPLOSION) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.EXPLOSION;
                enterProblem = BedEnterProblem.EXPLOSION;
                errorMessage = bedRule.errorMessage().orElse(null);
            }
            else if (bedRule.canSleep() == BedRule.Rule.NEVER) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.NOT_POSSIBLE_HERE;
            }
            else if (bedRule.canSleep() == BedRule.Rule.WHEN_DARK) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.NOT_POSSIBLE_NOW;
            }
            if (enterResult == null) {
                enterResult = PlayerBedEnterEvent.BedEnterResult.OTHER_PROBLEM;
                enterProblem = BedEnterProblem.OTHER;
            }
            new BedEnterActionImpl(asBedRuleResult(bedRule.canSleep(), bedRule.canSleep().test(player.level())), asBedRuleResult(bedRule.canSetSpawn(), bedRule.canSetSpawn().test(player.level())), enterProblem, (errorMessage == null) ? null : PaperAdventure.asAdventure(errorMessage));
            final BedEnterActionImpl second;
            final PlayerBedEnterEvent.BedEnterResult first;
            return Pair.of(first, second);
        }, t -> Pair.of(PlayerBedEnterEvent.BedEnterResult.OK, new BedEnterActionImpl(asBedRuleResult(bedRule.canSleep(), bedRule.canSleep().test(player.level())), asBedRuleResult(bedRule.canSetSpawn(), bedRule.canSetSpawn().test(player.level())), null, null))).map((Function<? super Object, ? extends Pair<PlayerBedEnterEvent.BedEnterResult, BedEnterActionImpl>>)Function.identity(), (Function<? super Object, ? extends Pair<PlayerBedEnterEvent.BedEnterResult, BedEnterActionImpl>>)Function.identity());
        final PlayerBedEnterEvent event = new PlayerBedEnterEvent((Player)player.getBukkitEntity(), CraftBlock.at(player.level(), bed), bedEnterResult.getFirst(), bedEnterResult.getSecond());
        Bukkit.getServer().getPluginManager().callEvent(event);
        final Event.Result result = event.useBed();
        if (result == Event.Result.ALLOW) {
            return Either.right(Unit.INSTANCE);
        }
        if (result == Event.Result.DENY) {
            return Either.left(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
        }
        return nmsBedResult;
    }
    
    public static EntityEnterLoveModeEvent callEntityEnterLoveModeEvent(final net.minecraft.world.entity.player.Player entityHuman, final Animal entityAnimal, final int loveTicks) {
        final EntityEnterLoveModeEvent entityEnterLoveModeEvent = new EntityEnterLoveModeEvent((Animals)entityAnimal.getBukkitEntity(), (entityHuman != null) ? entityHuman.getBukkitEntity() : null, loveTicks);
        Bukkit.getPluginManager().callEvent(entityEnterLoveModeEvent);
        return entityEnterLoveModeEvent;
    }
    
    public static PlayerHarvestBlockEvent callPlayerHarvestBlockEvent(final Level world, final BlockPos pos, final net.minecraft.world.entity.player.Player player, final InteractionHand hand, final List<net.minecraft.world.item.ItemStack> itemsToHarvest) {
        final List<ItemStack> bukkitItemsToHarvest = new ArrayList<ItemStack>((Collection<? extends ItemStack>)itemsToHarvest.stream().map((Function<? super Object, ?>)CraftItemStack::asBukkitCopy).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        final PlayerHarvestBlockEvent playerHarvestBlockEvent = new PlayerHarvestBlockEvent((Player)player.getBukkitEntity(), CraftBlock.at(world, pos), CraftEquipmentSlot.getHand(hand), bukkitItemsToHarvest);
        Bukkit.getPluginManager().callEvent(playerHarvestBlockEvent);
        return playerHarvestBlockEvent;
    }
    
    public static PlayerBucketEntityEvent callPlayerFishBucketEvent(final LivingEntity fish, final net.minecraft.world.entity.player.Player entityHuman, final net.minecraft.world.item.ItemStack originalBucket, final net.minecraft.world.item.ItemStack entityBucket, final InteractionHand hand) {
        final Player player = (Player)entityHuman.getBukkitEntity();
        final EquipmentSlot handSlot = CraftEquipmentSlot.getHand(hand);
        PlayerBucketEntityEvent event;
        if (fish instanceof AbstractFish) {
            event = new PlayerBucketFishEvent(player, (Fish)fish.getBukkitEntity(), CraftItemStack.asBukkitCopy(originalBucket), CraftItemStack.asBukkitCopy(entityBucket), handSlot);
        }
        else {
            event = new PlayerBucketEntityEvent(player, fish.getBukkitEntity(), CraftItemStack.asBukkitCopy(originalBucket), CraftItemStack.asBukkitCopy(entityBucket), handSlot);
        }
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static TradeSelectEvent callTradeSelectEvent(final int newIndex, final MerchantMenu merchant) {
        final TradeSelectEvent tradeSelectEvent = new TradeSelectEvent(merchant.getBukkitView(), newIndex);
        Bukkit.getPluginManager().callEvent(tradeSelectEvent);
        return tradeSelectEvent;
    }
    
    public static boolean handleBellRingEvent(final Level world, final BlockPos position, final Direction direction, final Entity entity) {
        final Block block = CraftBlock.at(world, position);
        final BlockFace bukkitDirection = CraftBlock.notchToBlockFace(direction);
        final org.bukkit.event.block.BellRingEvent event = new BellRingEvent(block, bukkitDirection, (entity != null) ? entity.getBukkitEntity() : null);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static Stream<LivingEntity> handleBellResonateEvent(final Level world, final BlockPos position, final List<org.bukkit.entity.LivingEntity> bukkitEntities) {
        final Block block = CraftBlock.at(world, position);
        final BellResonateEvent event = new BellResonateEvent(block, bukkitEntities);
        Bukkit.getPluginManager().callEvent(event);
        return event.getResonatedEntities().stream().map(bukkitEntity -> ((CraftLivingEntity)bukkitEntity).getHandle());
    }
    
    public static BlockMultiPlaceEvent callBlockMultiPlaceEvent(final ServerLevel level, final net.minecraft.world.entity.player.Player player, final InteractionHand hand, final List<BlockState> blockStates, final BlockPos clickedPos) {
        final Player cplayer = (Player)player.getBukkitEntity();
        final Block clickedBlock = CraftBlock.at(level, clickedPos);
        boolean canBuild = true;
        for (final BlockState blockState : blockStates) {
            if (!canBuild(level, cplayer, blockState.getX(), blockState.getZ())) {
                canBuild = false;
                break;
            }
        }
        final EquipmentSlot handSlot = CraftEquipmentSlot.getHand(hand);
        final BlockMultiPlaceEvent event = new BlockMultiPlaceEvent(blockStates, clickedBlock, cplayer.getInventory().getItem(handSlot), cplayer, canBuild, handSlot);
        event.callEvent();
        return event;
    }
    
    public static BlockPlaceEvent callBlockPlaceEvent(final ServerLevel level, final net.minecraft.world.entity.player.Player player, final InteractionHand hand, final BlockState replacedSnapshot, final BlockPos clickedPos) {
        final Player cplayer = (Player)player.getBukkitEntity();
        final Block clickedBlock = CraftBlock.at(level, clickedPos);
        final Block placedBlock = replacedSnapshot.getBlock();
        final boolean canBuild = canBuild(level, cplayer, placedBlock.getX(), placedBlock.getZ());
        final EquipmentSlot handSlot = CraftEquipmentSlot.getHand(hand);
        final BlockPlaceEvent event = new BlockPlaceEvent(placedBlock, replacedSnapshot, clickedBlock, cplayer.getInventory().getItem(handSlot), cplayer, canBuild, handSlot);
        event.callEvent();
        return event;
    }
    
    public static void handleBlockDropItemEvent(final Block block, final BlockState state, final ServerPlayer player, final List<ItemEntity> items) {
        final List<Item> list = new ArrayList<Item>();
        for (final ItemEntity item : items) {
            list.add((Item)item.getBukkitEntity());
        }
        final BlockDropItemEvent event = new BlockDropItemEvent(block, state, player.getBukkitEntity(), list);
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            for (final Item bukkit : list) {
                if (!bukkit.isValid()) {
                    final Entity item2 = ((CraftItem)bukkit).getHandle();
                    item2.level().addFreshEntity(item2);
                }
            }
        }
        else {
            for (final Item bukkit : list) {
                if (bukkit.isValid()) {
                    bukkit.remove();
                }
            }
        }
    }
    
    public static EntityPlaceEvent callEntityPlaceEvent(final UseOnContext context, final Entity entity) {
        return callEntityPlaceEvent(context.getLevel(), context.getClickedPos(), context.getClickedFace(), context.getPlayer(), entity, context.getHand());
    }
    
    public static EntityPlaceEvent callEntityPlaceEvent(final Level world, final BlockPos clickedPos, final Direction clickedFace, final net.minecraft.world.entity.player.Player player, final Entity entity, final InteractionHand hand) {
        final Player cplayer = (player == null) ? null : ((Player)player.getBukkitEntity());
        final Block clickedBlock = CraftBlock.at(world, clickedPos);
        final BlockFace blockFace = CraftBlock.notchToBlockFace(clickedFace);
        final EntityPlaceEvent event = new EntityPlaceEvent(entity.getBukkitEntity(), cplayer, clickedBlock, blockFace, CraftEquipmentSlot.getHand(hand));
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static PlayerBucketEmptyEvent callPlayerBucketEmptyEvent(final Level world, final net.minecraft.world.entity.player.Player player, final BlockPos changed, final BlockPos clicked, final Direction clickedFace, final net.minecraft.world.item.ItemStack itemInHand, final InteractionHand hand) {
        return (PlayerBucketEmptyEvent)getPlayerBucketEvent(false, world, player, changed, clicked, clickedFace, itemInHand, Items.BUCKET, hand);
    }
    
    public static PlayerBucketFillEvent callPlayerBucketFillEvent(final Level world, final net.minecraft.world.entity.player.Player player, final BlockPos changed, final BlockPos clicked, final Direction clickedFace, final net.minecraft.world.item.ItemStack itemInHand, final net.minecraft.world.item.Item bucket, final InteractionHand hand) {
        return (PlayerBucketFillEvent)getPlayerBucketEvent(true, world, player, clicked, changed, clickedFace, itemInHand, bucket, hand);
    }
    
    private static PlayerEvent getPlayerBucketEvent(final boolean isFilling, final Level world, final net.minecraft.world.entity.player.Player player, final BlockPos changed, final BlockPos clicked, final Direction clickedFace, final net.minecraft.world.item.ItemStack bucket, final net.minecraft.world.item.Item item, final InteractionHand hand) {
        final Player cplayer = (Player)player.getBukkitEntity();
        final CraftItemStack itemInHand = CraftItemStack.asNewCraftStack(item);
        final Material bucketItem = CraftItemType.minecraftToBukkit(bucket.getItem());
        final Block block = CraftBlock.at(world, changed);
        final Block clickedBlock = CraftBlock.at(world, clicked);
        final BlockFace blockFace = CraftBlock.notchToBlockFace(clickedFace);
        final EquipmentSlot handSlot = CraftEquipmentSlot.getHand(hand);
        PlayerEvent event;
        if (isFilling) {
            event = new PlayerBucketFillEvent(cplayer, block, clickedBlock, blockFace, bucketItem, itemInHand, handSlot);
            ((PlayerBucketFillEvent)event).setCancelled(!canBuild(world, cplayer, changed.getX(), changed.getZ()));
        }
        else {
            event = new PlayerBucketEmptyEvent(cplayer, block, clickedBlock, blockFace, bucketItem, itemInHand, handSlot);
            ((PlayerBucketEmptyEvent)event).setCancelled(!canBuild(world, cplayer, changed.getX(), changed.getZ()));
        }
        event.callEvent();
        return event;
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, final Action action, final net.minecraft.world.item.ItemStack item, final InteractionHand hand) {
        if (action != Action.LEFT_CLICK_AIR && action != Action.RIGHT_CLICK_AIR) {
            throw new AssertionError((Object)String.format("%s performing %s with %s", player, action, item));
        }
        return callPlayerInteractEvent(player, action, null, Direction.SOUTH, item, hand, InteractSource.UNKNOWN);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, final Action action, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final InteractionHand hand) {
        return callPlayerInteractEvent(player, action, pos, direction, item, false, hand, null, InteractSource.UNKNOWN);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, final Action action, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final boolean cancelledBlock, final InteractionHand hand, final Vec3 targetPos) {
        return callPlayerInteractEvent(player, action, pos, direction, item, cancelledBlock, false, hand, targetPos, InteractSource.UNKNOWN);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, final Action action, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final boolean cancelledBlock, final boolean cancelledItem, final InteractionHand hand, final Vec3 targetPos) {
        return callPlayerInteractEvent(player, action, pos, direction, item, cancelledBlock, cancelledItem, hand, targetPos, InteractSource.UNKNOWN);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player who, final Action action, final net.minecraft.world.item.ItemStack itemstack, final InteractionHand hand, final InteractSource source) {
        if (action != Action.LEFT_CLICK_AIR && action != Action.RIGHT_CLICK_AIR) {
            throw new AssertionError((Object)String.format("%s performing %s with %s", who, action, itemstack));
        }
        return callPlayerInteractEvent(who, action, null, Direction.SOUTH, itemstack, hand, source);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player who, final Action action, final BlockPos position, final Direction direction, final net.minecraft.world.item.ItemStack item, final InteractionHand hand, final InteractSource source) {
        return callPlayerInteractEvent(who, action, position, direction, item, false, hand, null, source);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, final Action action, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final boolean cancelledBlock, final InteractionHand hand, final Vec3 targetPos, final InteractSource source) {
        return callPlayerInteractEvent(player, action, pos, direction, item, cancelledBlock, false, hand, targetPos, source);
    }
    
    public static PlayerInteractEvent callPlayerInteractEvent(final net.minecraft.world.entity.player.Player player, Action action, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final boolean cancelledBlock, final boolean cancelledItem, final InteractionHand hand, final Vec3 targetPos, InteractSource source) {
        final Player cplayer = (player == null) ? null : ((Player)player.getBukkitEntity());
        CraftItemStack itemInHand = CraftItemStack.asCraftMirror(item);
        Vector clickedPos = null;
        if (pos != null && targetPos != null) {
            clickedPos = CraftVector.toBukkit(targetPos.subtract(Vec3.atLowerCornerOf(pos)));
        }
        final CraftServer craftServer = (CraftServer)cplayer.getServer();
        Block clickedBlock = null;
        if (pos != null) {
            clickedBlock = CraftBlock.at(player.level(), pos);
        }
        else {
            switch (action) {
                case LEFT_CLICK_BLOCK: {
                    action = Action.LEFT_CLICK_AIR;
                    source = InteractSource.INTERACT_AIR;
                    break;
                }
                case RIGHT_CLICK_BLOCK: {
                    action = Action.RIGHT_CLICK_AIR;
                    source = InteractSource.INTERACT_AIR;
                    break;
                }
            }
        }
        final BlockFace blockFace = CraftBlock.notchToBlockFace(direction);
        if (itemInHand.isEmpty()) {
            itemInHand = null;
        }
        final PlayerInteractEvent event = new PlayerInteractEvent(cplayer, action, itemInHand, clickedBlock, blockFace, (hand == null) ? null : ((hand == InteractionHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND), clickedPos, source);
        if (cancelledBlock) {
            event.setUseInteractedBlock(Event.Result.DENY);
        }
        if (cancelledItem) {
            event.setUseItemInHand(Event.Result.DENY);
        }
        craftServer.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityTransformEvent callEntityTransformEvent(final LivingEntity original, final LivingEntity converted, final EntityTransformEvent.TransformReason transformReason) {
        return callEntityTransformEvent(original, Collections.singletonList(converted), transformReason);
    }
    
    public static EntityTransformEvent callEntityTransformEvent(final LivingEntity original, final List<LivingEntity> convertedList, final EntityTransformEvent.TransformReason convertType) {
        final List<org.bukkit.entity.Entity> list = new ArrayList<org.bukkit.entity.Entity>();
        for (final LivingEntity entityLiving : convertedList) {
            list.add(entityLiving.getBukkitEntity());
        }
        final EntityTransformEvent event = new EntityTransformEvent(original.getBukkitEntity(), list, convertType);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityShootBowEvent callEntityShootBowEvent(final LivingEntity entity, final net.minecraft.world.item.ItemStack bow, final net.minecraft.world.item.ItemStack consumableItem, final Entity entityArrow, final InteractionHand hand, final float force, final boolean consumeItem) {
        final org.bukkit.entity.LivingEntity shooter = (org.bukkit.entity.LivingEntity)entity.getBukkitEntity();
        CraftItemStack itemInHand = CraftItemStack.asCraftMirror(bow);
        final CraftItemStack itemConsumable = CraftItemStack.asCraftMirror(consumableItem);
        final org.bukkit.entity.Entity arrow = entityArrow.getBukkitEntity();
        if (itemInHand.isEmpty()) {
            itemInHand = null;
        }
        final EntityShootBowEvent event = new EntityShootBowEvent(shooter, itemInHand, itemConsumable, arrow, CraftEquipmentSlot.getHand(hand), force, consumeItem);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static VillagerCareerChangeEvent callVillagerCareerChangeEvent(final Villager villager, final org.bukkit.entity.Villager.Profession future, final VillagerCareerChangeEvent.ChangeReason reason) {
        final VillagerCareerChangeEvent event = new VillagerCareerChangeEvent((org.bukkit.entity.Villager)villager.getBukkitEntity(), future, reason);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockDamageEvent callBlockDamageEvent(final ServerPlayer player, final BlockPos pos, final Direction direction, final net.minecraft.world.item.ItemStack item, final boolean instaBreak) {
        final CraftItemStack itemInHand = CraftItemStack.asCraftMirror(item);
        final Block clickedBlock = CraftBlock.at(player.level(), pos);
        final BlockDamageEvent event = new BlockDamageEvent(player.getBukkitEntity(), clickedBlock, CraftBlock.notchToBlockFace(direction), itemInHand, instaBreak);
        event.callEvent();
        return event;
    }
    
    public static BlockDamageAbortEvent callBlockDamageAbortEvent(final ServerPlayer player, final BlockPos pos, final net.minecraft.world.item.ItemStack item) {
        final CraftItemStack itemInHand = CraftItemStack.asCraftMirror(item);
        final Block clickedBlock = CraftBlock.at(player.level(), pos);
        final BlockDamageAbortEvent event = new BlockDamageAbortEvent(player.getBukkitEntity(), clickedBlock, itemInHand);
        event.callEvent();
        return event;
    }
    
    public static boolean doEntityAddEventCalling(final Level world, final Entity entity, final CreatureSpawnEvent.SpawnReason spawnReason) {
        if (entity == null) {
            return false;
        }
        Cancellable event = null;
        if (entity instanceof LivingEntity && !(entity instanceof ServerPlayer)) {
            event = callCreatureSpawnEvent((LivingEntity)entity, spawnReason);
        }
        else if (entity instanceof final ItemEntity itemEntity) {
            event = callItemSpawnEvent(itemEntity);
        }
        else if (entity.getBukkitEntity() instanceof Projectile) {
            event = callProjectileLaunchEvent(entity);
        }
        else if (entity.getBukkitEntity() instanceof Vehicle) {
            event = callVehicleCreateEvent(entity);
        }
        else if (entity.getBukkitEntity() instanceof LightningStrike) {
            final LightningStrikeEvent.Cause cause = switch (spawnReason) {
                case COMMAND -> LightningStrikeEvent.Cause.COMMAND;
                case CUSTOM -> LightningStrikeEvent.Cause.CUSTOM;
                case SPAWNER -> LightningStrikeEvent.Cause.SPAWNER;
                default -> LightningStrikeEvent.Cause.UNKNOWN;
            };
            if (cause == LightningStrikeEvent.Cause.UNKNOWN && spawnReason == CreatureSpawnEvent.SpawnReason.DEFAULT) {
                return true;
            }
            event = callLightningStrikeEvent((LightningStrike)entity.getBukkitEntity(), cause);
        }
        else if (!(entity instanceof ServerPlayer)) {
            event = callEntitySpawnEvent(entity);
        }
        if (event != null && (event.isCancelled() || entity.isRemoved())) {
            final Entity vehicle = entity.getVehicle();
            if (vehicle != null) {
                vehicle.discard(null);
            }
            for (final Entity passenger : entity.getIndirectPassengers()) {
                passenger.discard(null);
            }
            entity.discard(null);
            return false;
        }
        if (entity instanceof final ExperienceOrb xp) {
            final double radius = world.spigotConfig.expMerge;
            event = callEntitySpawnEvent(entity);
            if (radius > 0.0 && !event.isCancelled() && !entity.isRemoved()) {
                final long maxValue = world.paperConfig().entities.behavior.experienceMergeMaxValue;
                final boolean mergeUnconditionally = maxValue <= 0L;
                if (mergeUnconditionally || xp.getValue() < maxValue) {
                    final List<Entity> entities = world.getEntities(entity, entity.getBoundingBox().inflate(radius, radius, radius));
                    for (final Entity e : entities) {
                        if (e instanceof final ExperienceOrb loopItem) {
                            if (loopItem.isRemoved() || xp.count != loopItem.count || (!mergeUnconditionally && loopItem.getValue() >= maxValue) || !new ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb)entity.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb)loopItem.getBukkitEntity()).callEvent()) {
                                continue;
                            }
                            final long newTotal = xp.getValue() + (long)loopItem.getValue();
                            if ((int)newTotal < 0) {
                                continue;
                            }
                            if (!mergeUnconditionally && newTotal > maxValue) {
                                loopItem.setValue((int)(newTotal - maxValue));
                                xp.setValue((int)maxValue);
                            }
                            else {
                                xp.setValue(xp.getValue() + loopItem.getValue());
                                loopItem.discard(null);
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
    
    public static EntitySpawnEvent callEntitySpawnEvent(final Entity entity) {
        final org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
        final EntitySpawnEvent event = new EntitySpawnEvent(bukkitEntity);
        bukkitEntity.getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static CreatureSpawnEvent callCreatureSpawnEvent(final LivingEntity entityliving, final CreatureSpawnEvent.SpawnReason spawnReason) {
        final org.bukkit.entity.LivingEntity entity = (org.bukkit.entity.LivingEntity)entityliving.getBukkitEntity();
        final CraftServer craftServer = (CraftServer)entity.getServer();
        final CreatureSpawnEvent event = new CreatureSpawnEvent(entity, spawnReason);
        craftServer.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityTameEvent callEntityTameEvent(final Mob entity, final net.minecraft.world.entity.player.Player tamer) {
        final org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
        final AnimalTamer bukkitTamer = (tamer != null) ? tamer.getBukkitEntity() : null;
        final CraftServer craftServer = (CraftServer)bukkitEntity.getServer();
        final EntityTameEvent event = new EntityTameEvent((org.bukkit.entity.LivingEntity)bukkitEntity, bukkitTamer);
        craftServer.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ItemSpawnEvent callItemSpawnEvent(final ItemEntity entityitem) {
        final Item entity = (Item)entityitem.getBukkitEntity();
        final CraftServer craftServer = (CraftServer)entity.getServer();
        final ItemSpawnEvent event = new ItemSpawnEvent(entity);
        craftServer.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ItemDespawnEvent callItemDespawnEvent(final ItemEntity entityitem) {
        final Item entity = (Item)entityitem.getBukkitEntity();
        final ItemDespawnEvent event = new ItemDespawnEvent(entity, entity.getLocation());
        entity.getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callItemMergeEvent(final ItemEntity merging, final ItemEntity mergingWith) {
        final Item entityMerging = (Item)merging.getBukkitEntity();
        final Item entityMergingWith = (Item)mergingWith.getBukkitEntity();
        final ItemMergeEvent event = new ItemMergeEvent(entityMerging, entityMergingWith);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static PotionSplashEvent callPotionSplashEvent(final ThrownSplashPotion potion, @Nullable final HitResult position, final Map<org.bukkit.entity.LivingEntity, Double> affectedEntities) {
        final ThrownPotion thrownPotion = (ThrownPotion)potion.getBukkitEntity();
        Block hitBlock = null;
        BlockFace hitFace = null;
        if (position != null && position.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult positionBlock = (BlockHitResult)position;
            hitBlock = CraftBlock.at(potion.level(), positionBlock.getBlockPos());
            hitFace = CraftBlock.notchToBlockFace(positionBlock.getDirection());
        }
        org.bukkit.entity.Entity hitEntity = null;
        if (position != null && position.getType() == HitResult.Type.ENTITY) {
            hitEntity = ((EntityHitResult)position).getEntity().getBukkitEntity();
        }
        final PotionSplashEvent event = new PotionSplashEvent(thrownPotion, hitEntity, hitBlock, hitFace, affectedEntities);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static LingeringPotionSplashEvent callLingeringPotionSplashEvent(final ThrownLingeringPotion potion, @Nullable final HitResult position, final AreaEffectCloud cloud) {
        final ThrownPotion thrownPotion = (ThrownPotion)potion.getBukkitEntity();
        final org.bukkit.entity.AreaEffectCloud effectCloud = (org.bukkit.entity.AreaEffectCloud)cloud.getBukkitEntity();
        Block hitBlock = null;
        BlockFace hitFace = null;
        if (position != null && position.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult positionBlock = (BlockHitResult)position;
            hitBlock = CraftBlock.at(potion.level(), positionBlock.getBlockPos());
            hitFace = CraftBlock.notchToBlockFace(positionBlock.getDirection());
        }
        org.bukkit.entity.Entity hitEntity = null;
        if (position != null && position.getType() == HitResult.Type.ENTITY) {
            hitEntity = ((EntityHitResult)position).getEntity().getBukkitEntity();
        }
        final LingeringPotionSplashEvent event = new LingeringPotionSplashEvent(thrownPotion, hitEntity, hitBlock, hitFace, effectCloud);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static WaterBottleSplashEvent callWaterBottleSplashEvent(final AbstractThrownPotion potion, @Nullable final HitResult hitResult, final Map<org.bukkit.entity.LivingEntity, Double> affectedEntities, final Set<org.bukkit.entity.LivingEntity> rehydrate, final Set<org.bukkit.entity.LivingEntity> extinguish) {
        final ThrownPotion thrownPotion = (ThrownPotion)potion.getBukkitEntity();
        Block hitBlock = null;
        BlockFace hitFace = null;
        org.bukkit.entity.Entity hitEntity = null;
        if (hitResult != null) {
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                final BlockHitResult blockHitResult = (BlockHitResult)hitResult;
                hitBlock = CraftBlock.at(potion.level(), blockHitResult.getBlockPos());
                hitFace = CraftBlock.notchToBlockFace(blockHitResult.getDirection());
            }
            else if (hitResult.getType() == HitResult.Type.ENTITY) {
                hitEntity = ((EntityHitResult)hitResult).getEntity().getBukkitEntity();
            }
        }
        final WaterBottleSplashEvent event = new WaterBottleSplashEvent(thrownPotion, hitEntity, hitBlock, hitFace, affectedEntities, rehydrate, extinguish);
        event.callEvent();
        return event;
    }
    
    public static BlockFadeEvent callBlockFadeEvent(final LevelAccessor world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state) {
        final CraftBlockState snapshot = CraftBlockStates.getBlockState(world, pos);
        snapshot.setData(state);
        final BlockFadeEvent event = new BlockFadeEvent(snapshot.getBlock(), snapshot);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean handleMoistureChangeEvent(final Level world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        final CraftBlockState snapshot = CraftBlockStates.getBlockState(world, pos);
        snapshot.setData(state);
        final MoistureChangeEvent event = new MoistureChangeEvent(snapshot.getBlock(), snapshot);
        if (event.callEvent()) {
            snapshot.place(flags);
            return true;
        }
        return false;
    }
    
    public static boolean handleBlockSpreadEvent(final LevelAccessor world, final BlockPos source, final BlockPos target, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        return handleBlockSpreadEvent(world, source, target, state, flags, false);
    }
    
    public static boolean handleBlockSpreadEvent(final LevelAccessor world, final BlockPos source, final BlockPos target, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags, final boolean checkSetResult) {
        if (!(world instanceof Level)) {
            final boolean result = world.setBlock(target, state, flags);
            return !checkSetResult || result;
        }
        final CraftBlockState snapshot = CraftBlockStates.getBlockState(world, target);
        snapshot.setData(state);
        final BlockSpreadEvent event = new BlockSpreadEvent(snapshot.getBlock(), CraftBlock.at(world, UniverseConfig.enableParallelWorldTicking ? ((CraftEventFactory.sourceBlockOverrideLocal.get() != null) ? CraftEventFactory.sourceBlockOverrideLocal.get() : source) : ((CraftEventFactory.sourceBlockOverride != null) ? CraftEventFactory.sourceBlockOverride : source)), snapshot);
        if (event.callEvent()) {
            final boolean result2 = snapshot.place(flags);
            return !checkSetResult || result2;
        }
        return false;
    }
    
    public static EntityDeathEvent callEntityDeathEvent(final LivingEntity victim, final DamageSource damageSource) {
        return callEntityDeathEvent(victim, damageSource, new ArrayList<Entity.DefaultDrop>(0));
    }
    
    public static EntityDeathEvent callEntityDeathEvent(final LivingEntity victim, final DamageSource damageSource, final List<Entity.DefaultDrop> drops) {
        return callEntityDeathEvent(victim, damageSource, drops, Runnables.doNothing());
    }
    
    public static EntityDeathEvent callEntityDeathEvent(final LivingEntity victim, final DamageSource damageSource, final List<Entity.DefaultDrop> drops, final Runnable lootCheck) {
        final CraftLivingEntity entity = (CraftLivingEntity)victim.getBukkitEntity();
        final CraftDamageSource bukkitDamageSource = new CraftDamageSource(damageSource);
        final CraftWorld world = (CraftWorld)entity.getWorld();
        final EntityDeathEvent event = new EntityDeathEvent(entity, bukkitDamageSource, (List<ItemStack>)new TransformingRandomAccessList((List<Object>)drops, Entity.DefaultDrop::stack, (Function<? super Object, ?>)CraftEventFactory.FROM_FUNCTION), victim.getExpReward(world.getHandle(), damageSource.getEntity()));
        populateFields(victim, event);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return event;
        }
        playDeathSound(victim, event, damageSource);
        victim.expToDrop = event.getDroppedExp();
        lootCheck.run();
        for (final Entity.DefaultDrop drop : drops) {
            if (drop == null) {
                continue;
            }
            final ItemStack stack = drop.stack();
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            if (stack.getAmount() == 0) {
                continue;
            }
            drop.runConsumer(s -> world.dropItem(entity.getLocation(), s));
        }
        return event;
    }
    
    public static PlayerDeathEvent callPlayerDeathEvent(final ServerPlayer victim, final DamageSource damageSource, final List<Entity.DefaultDrop> drops, final net.kyori.adventure.text.Component deathMessage, final boolean showDeathMessages, final boolean keepInventory) {
        final CraftPlayer entity = victim.getBukkitEntity();
        final CraftDamageSource bukkitDamageSource = new CraftDamageSource(damageSource);
        final PlayerDeathEvent event = new PlayerDeathEvent(entity, bukkitDamageSource, (List<ItemStack>)new TransformingRandomAccessList((List<Object>)drops, Entity.DefaultDrop::stack, (Function<? super Object, ?>)CraftEventFactory.FROM_FUNCTION), victim.getExpReward(victim.level(), damageSource.getEntity()), 0, deathMessage, showDeathMessages);
        event.setKeepInventory(keepInventory);
        event.setKeepLevel(victim.keepLevel);
        populateFields(victim, event);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return event;
        }
        playDeathSound(victim, event, damageSource);
        victim.keepLevel = event.getKeepLevel();
        victim.newLevel = event.getNewLevel();
        victim.newTotalExp = event.getNewTotalExp();
        victim.expToDrop = event.getDroppedExp();
        victim.newExp = event.getNewExp();
        for (final Entity.DefaultDrop drop : drops) {
            if (drop == null) {
                continue;
            }
            final ItemStack stack = drop.stack();
            if (stack == null) {
                continue;
            }
            if (stack.getType() == Material.AIR) {
                continue;
            }
            drop.runConsumer(s -> victim.drop(CraftItemStack.unwrap(s), true, false, true, null, UniverseConfig.oldDeathItemDropBehavior));
        }
        return event;
    }
    
    private static void populateFields(final LivingEntity victim, final EntityDeathEvent event) {
        event.setReviveHealth(event.getEntity().getAttribute(Attribute.MAX_HEALTH).getValue());
        event.setShouldPlayDeathSound(!victim.silentDeath && !victim.isSilent());
        final SoundEvent soundEffect = victim.getDeathSound();
        event.setDeathSound((soundEffect != null) ? CraftSound.minecraftToBukkit(soundEffect) : null);
        event.setDeathSoundCategory(SoundCategory.valueOf(victim.getSoundSource().name()));
        event.setDeathSoundVolume(victim.getSoundVolume());
        event.setDeathSoundPitch(victim.getVoicePitch());
    }
    
    private static void playDeathSound(final LivingEntity victim, final EntityDeathEvent event, final DamageSource damageSource) {
        if (event.shouldPlayDeathSound() && event.getDeathSound() != null && event.getDeathSoundCategory() != null) {
            final net.minecraft.world.entity.player.Player source = (victim instanceof net.minecraft.world.entity.player.Player) ? ((net.minecraft.world.entity.player.Player)victim) : null;
            final double x = event.getEntity().getLocation().getX();
            final double y = event.getEntity().getLocation().getY();
            final double z = event.getEntity().getLocation().getZ();
            final SoundEvent soundEffect = CraftSound.bukkitToMinecraft(event.getDeathSound());
            final SoundSource soundCategory = SoundSource.valueOf(event.getDeathSoundCategory().name());
            victim.level().playSound(source, x, y, z, soundEffect, soundCategory, event.getDeathSoundVolume(), event.getDeathSoundPitch());
            victim.playSecondaryHurtSound(damageSource);
        }
    }
    
    private static EntityDamageEvent handleEntityDamageEvent(final Entity entity, final DamageSource source, final Map<EntityDamageEvent.DamageModifier, Double> modifiers, final Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> modifierFunctions) {
        return handleEntityDamageEvent(entity, source, modifiers, modifierFunctions, false);
    }
    
    private static EntityDamageEvent handleEntityDamageEvent(final Entity entity, final DamageSource source, final Map<EntityDamageEvent.DamageModifier, Double> modifiers, final Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> modifierFunctions, final boolean cancelled) {
        final CraftDamageSource bukkitDamageSource = new CraftDamageSource(source);
        final Entity damager = (source.eventEntityDamager() != null) ? source.eventEntityDamager() : source.getDirectEntity();
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            if (damager == null) {
                return callEntityDamageEvent(source.eventBlockDamager(), source.causingBlockSnapshot(), entity, EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, bukkitDamageSource, modifiers, modifierFunctions, cancelled);
            }
            final EntityDamageEvent.DamageCause damageCause = (damager.getBukkitEntity() instanceof TNTPrimed) ? EntityDamageEvent.DamageCause.BLOCK_EXPLOSION : EntityDamageEvent.DamageCause.ENTITY_EXPLOSION;
            return callEntityDamageEvent(damager, entity, damageCause, bukkitDamageSource, modifiers, modifierFunctions, cancelled, source.isCritical());
        }
        else {
            if (damager != null || source.getDirectEntity() != null) {
                EntityDamageEvent.DamageCause cause = EntityDamageEvent.DamageCause.ENTITY_ATTACK;
                if (source.knownCause() != null) {
                    cause = source.knownCause();
                }
                else if (damager instanceof net.minecraft.world.entity.projectile.Projectile) {
                    if (damager.getBukkitEntity() instanceof ThrownPotion) {
                        cause = EntityDamageEvent.DamageCause.MAGIC;
                    }
                    else if (damager.getBukkitEntity() instanceof Projectile) {
                        cause = EntityDamageEvent.DamageCause.PROJECTILE;
                    }
                }
                else if (source.is(DamageTypes.THORNS)) {
                    cause = EntityDamageEvent.DamageCause.THORNS;
                }
                else if (source.is(DamageTypes.SONIC_BOOM)) {
                    cause = EntityDamageEvent.DamageCause.SONIC_BOOM;
                }
                else if (source.is(DamageTypes.FALLING_STALACTITE) || source.is(DamageTypes.FALLING_BLOCK) || source.is(DamageTypes.FALLING_ANVIL)) {
                    cause = EntityDamageEvent.DamageCause.FALLING_BLOCK;
                }
                else if (source.is(DamageTypes.LIGHTNING_BOLT)) {
                    cause = EntityDamageEvent.DamageCause.LIGHTNING;
                }
                else if (source.is(DamageTypes.FALL)) {
                    cause = EntityDamageEvent.DamageCause.FALL;
                }
                else if (source.is(DamageTypes.DRAGON_BREATH)) {
                    cause = EntityDamageEvent.DamageCause.DRAGON_BREATH;
                }
                else if (source.is(DamageTypes.MAGIC)) {
                    cause = EntityDamageEvent.DamageCause.MAGIC;
                }
                return callEntityDamageEvent(damager, entity, cause, bukkitDamageSource, modifiers, modifierFunctions, cancelled, source.isCritical());
            }
            if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
                return callEntityDamageEvent(source.eventBlockDamager(), source.causingBlockSnapshot(), entity, EntityDamageEvent.DamageCause.VOID, bukkitDamageSource, modifiers, modifierFunctions, cancelled);
            }
            if (source.is(DamageTypes.LAVA)) {
                return callEntityDamageEvent(source.eventBlockDamager(), source.causingBlockSnapshot(), entity, EntityDamageEvent.DamageCause.LAVA, bukkitDamageSource, modifiers, modifierFunctions, cancelled);
            }
            if (source.eventBlockDamager() != null) {
                EntityDamageEvent.DamageCause cause;
                if (source.knownCause() != null) {
                    cause = source.knownCause();
                }
                else if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.STALAGMITE) || source.is(DamageTypes.FALLING_STALACTITE) || source.is(DamageTypes.FALLING_ANVIL)) {
                    cause = EntityDamageEvent.DamageCause.CONTACT;
                }
                else if (source.is(DamageTypes.HOT_FLOOR)) {
                    cause = EntityDamageEvent.DamageCause.HOT_FLOOR;
                }
                else if (source.is(DamageTypes.MAGIC)) {
                    cause = EntityDamageEvent.DamageCause.MAGIC;
                }
                else if (source.is(DamageTypes.IN_FIRE)) {
                    cause = EntityDamageEvent.DamageCause.FIRE;
                }
                else if (source.is(DamageTypes.CAMPFIRE)) {
                    cause = EntityDamageEvent.DamageCause.CAMPFIRE;
                }
                else {
                    cause = EntityDamageEvent.DamageCause.CUSTOM;
                }
                return callEntityDamageEvent(source.eventBlockDamager(), source.causingBlockSnapshot(), entity, cause, bukkitDamageSource, modifiers, modifierFunctions, cancelled);
            }
            EntityDamageEvent.DamageCause cause;
            if (source.knownCause() != null) {
                cause = source.knownCause();
            }
            else if (source.is(DamageTypes.IN_FIRE)) {
                cause = EntityDamageEvent.DamageCause.FIRE;
            }
            else if (source.is(DamageTypes.STARVE)) {
                cause = EntityDamageEvent.DamageCause.STARVATION;
            }
            else if (source.is(DamageTypes.WITHER)) {
                cause = EntityDamageEvent.DamageCause.WITHER;
            }
            else if (source.is(DamageTypes.IN_WALL)) {
                cause = EntityDamageEvent.DamageCause.SUFFOCATION;
            }
            else if (source.is(DamageTypes.DROWN)) {
                cause = EntityDamageEvent.DamageCause.DROWNING;
            }
            else if (source.is(DamageTypes.ON_FIRE)) {
                cause = EntityDamageEvent.DamageCause.FIRE_TICK;
            }
            else if (source.is(DamageTypes.MAGIC)) {
                cause = EntityDamageEvent.DamageCause.MAGIC;
            }
            else if (source.is(DamageTypes.FALL)) {
                cause = EntityDamageEvent.DamageCause.FALL;
            }
            else if (source.is(DamageTypes.FLY_INTO_WALL)) {
                cause = EntityDamageEvent.DamageCause.FLY_INTO_WALL;
            }
            else if (source.is(DamageTypes.CRAMMING)) {
                cause = EntityDamageEvent.DamageCause.CRAMMING;
            }
            else if (source.is(DamageTypes.DRY_OUT)) {
                cause = EntityDamageEvent.DamageCause.DRYOUT;
            }
            else if (source.is(DamageTypes.FREEZE)) {
                cause = EntityDamageEvent.DamageCause.FREEZE;
            }
            else if (source.is(DamageTypes.GENERIC_KILL)) {
                cause = EntityDamageEvent.DamageCause.KILL;
            }
            else if (source.is(DamageTypes.OUTSIDE_BORDER)) {
                cause = EntityDamageEvent.DamageCause.WORLD_BORDER;
            }
            else {
                cause = EntityDamageEvent.DamageCause.CUSTOM;
            }
            return callEntityDamageEvent(null, entity, cause, bukkitDamageSource, modifiers, modifierFunctions, cancelled, source.isCritical());
        }
    }
    
    private static EntityDamageEvent callEntityDamageEvent(final Entity damager, final Entity damagee, final EntityDamageEvent.DamageCause cause, final org.bukkit.damage.DamageSource bukkitDamageSource, final Map<EntityDamageEvent.DamageModifier, Double> modifiers, final Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> modifierFunctions, final boolean cancelled, final boolean critical) {
        EntityDamageEvent event;
        if (damager != null) {
            event = new EntityDamageByEntityEvent(damager.getBukkitEntity(), damagee.getBukkitEntity(), cause, bukkitDamageSource, modifiers, modifierFunctions, critical);
        }
        else {
            event = new EntityDamageEvent(damagee.getBukkitEntity(), cause, bukkitDamageSource, modifiers, modifierFunctions);
        }
        return callEntityDamageEvent(event, damagee, cancelled);
    }
    
    private static EntityDamageEvent callEntityDamageEvent(final Block damager, final BlockState damagerState, final Entity damagee, final EntityDamageEvent.DamageCause cause, final org.bukkit.damage.DamageSource bukkitDamageSource, final Map<EntityDamageEvent.DamageModifier, Double> modifiers, final Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> modifierFunctions, final boolean cancelled) {
        final EntityDamageByBlockEvent event = new EntityDamageByBlockEvent(damager, damagerState, damagee.getBukkitEntity(), cause, bukkitDamageSource, modifiers, modifierFunctions);
        return callEntityDamageEvent(event, damagee, cancelled);
    }
    
    private static EntityDamageEvent callEntityDamageEvent(final EntityDamageEvent event, final Entity damagee, final boolean cancelled) {
        event.setCancelled(cancelled);
        event.callEvent();
        if (!event.isCancelled()) {
            event.getEntity().setLastDamageCause(event);
        }
        else {
            damagee.lastDamageCancelled = true;
        }
        return event;
    }
    
    public static EntityDamageEvent handleLivingEntityDamageEvent(final Entity damagee, final DamageSource source, final double rawDamage, final double freezingModifier, final double hardHatModifier, final double blockingModifier, final double armorModifier, final double resistanceModifier, final double magicModifier, final double absorptionModifier, final com.google.common.base.Function<Double, Double> freezing, final com.google.common.base.Function<Double, Double> hardHat, final com.google.common.base.Function<Double, Double> blocking, final com.google.common.base.Function<Double, Double> armor, final com.google.common.base.Function<Double, Double> resistance, final com.google.common.base.Function<Double, Double> magic, final com.google.common.base.Function<Double, Double> absorption) {
        return handleLivingEntityDamageEvent(damagee, source, rawDamage, freezingModifier, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, freezing, hardHat, blocking, armor, resistance, magic, absorption, null);
    }
    
    public static EntityDamageEvent handleLivingEntityDamageEvent(final Entity damagee, final DamageSource source, final double rawDamage, final double freezingModifier, final double hardHatModifier, final double blockingModifier, final double armorModifier, final double resistanceModifier, final double magicModifier, final double absorptionModifier, final com.google.common.base.Function<Double, Double> freezing, final com.google.common.base.Function<Double, Double> hardHat, final com.google.common.base.Function<Double, Double> blocking, final com.google.common.base.Function<Double, Double> armor, final com.google.common.base.Function<Double, Double> resistance, final com.google.common.base.Function<Double, Double> magic, final com.google.common.base.Function<Double, Double> absorption, final BiConsumer<Map<EntityDamageEvent.DamageModifier, Double>, Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>>> callback) {
        final Map<EntityDamageEvent.DamageModifier, Double> modifiers = new EnumMap<EntityDamageEvent.DamageModifier, Double>(EntityDamageEvent.DamageModifier.class);
        final Map<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> modifierFunctions = new EnumMap<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>>(EntityDamageEvent.DamageModifier.class);
        modifiers.put(EntityDamageEvent.DamageModifier.BASE, rawDamage);
        modifierFunctions.put(EntityDamageEvent.DamageModifier.BASE, CraftEventFactory.ZERO);
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            modifiers.put(EntityDamageEvent.DamageModifier.FREEZING, freezingModifier);
            modifierFunctions.put(EntityDamageEvent.DamageModifier.FREEZING, freezing);
        }
        if (source.is(DamageTypeTags.DAMAGES_HELMET)) {
            modifiers.put(EntityDamageEvent.DamageModifier.HARD_HAT, hardHatModifier);
            modifierFunctions.put(EntityDamageEvent.DamageModifier.HARD_HAT, hardHat);
        }
        if (damagee instanceof net.minecraft.world.entity.player.Player) {
            modifiers.put(EntityDamageEvent.DamageModifier.BLOCKING, blockingModifier);
            modifierFunctions.put(EntityDamageEvent.DamageModifier.BLOCKING, blocking);
        }
        modifiers.put(EntityDamageEvent.DamageModifier.ARMOR, armorModifier);
        modifierFunctions.put(EntityDamageEvent.DamageModifier.ARMOR, armor);
        modifiers.put(EntityDamageEvent.DamageModifier.RESISTANCE, resistanceModifier);
        modifierFunctions.put(EntityDamageEvent.DamageModifier.RESISTANCE, resistance);
        modifiers.put(EntityDamageEvent.DamageModifier.MAGIC, magicModifier);
        modifierFunctions.put(EntityDamageEvent.DamageModifier.MAGIC, magic);
        modifiers.put(EntityDamageEvent.DamageModifier.ABSORPTION, absorptionModifier);
        modifierFunctions.put(EntityDamageEvent.DamageModifier.ABSORPTION, absorption);
        if (callback != null) {
            callback.accept(modifiers, modifierFunctions);
        }
        return handleEntityDamageEvent(damagee, source, modifiers, modifierFunctions);
    }
    
    public static boolean handleNonLivingEntityDamageEvent(final Entity entity, final DamageSource source, final double damage) {
        return handleNonLivingEntityDamageEvent(entity, source, damage, true);
    }
    
    public static boolean handleNonLivingEntityDamageEvent(final Entity entity, final DamageSource source, final double damage, final boolean cancelOnZeroDamage) {
        return handleNonLivingEntityDamageEvent(entity, source, damage, cancelOnZeroDamage, false);
    }
    
    public static EntityDamageEvent callNonLivingEntityDamageEvent(final Entity entity, final DamageSource source, final double damage, final boolean cancelled) {
        final EnumMap<EntityDamageEvent.DamageModifier, Double> modifiers = new EnumMap<EntityDamageEvent.DamageModifier, Double>(EntityDamageEvent.DamageModifier.class);
        final EnumMap<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>> functions = new EnumMap<EntityDamageEvent.DamageModifier, com.google.common.base.Function<? super Double, Double>>(EntityDamageEvent.DamageModifier.class);
        modifiers.put(EntityDamageEvent.DamageModifier.BASE, damage);
        functions.put(EntityDamageEvent.DamageModifier.BASE, CraftEventFactory.ZERO);
        return handleEntityDamageEvent(entity, source, modifiers, functions, cancelled);
    }
    
    public static boolean handleNonLivingEntityDamageEvent(final Entity entity, final DamageSource source, final double damage, final boolean cancelOnZeroDamage, final boolean cancelled) {
        final EntityDamageEvent event = callNonLivingEntityDamageEvent(entity, source, damage, cancelled);
        return event != null && (event.isCancelled() || (cancelOnZeroDamage && event.getDamage() == 0.0));
    }
    
    public static PlayerLevelChangeEvent callPlayerLevelChangeEvent(final Player player, final int oldLevel, final int newLevel) {
        final PlayerLevelChangeEvent event = new PlayerLevelChangeEvent(player, oldLevel, newLevel);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static PlayerExpCooldownChangeEvent callPlayerXpCooldownEvent(final net.minecraft.world.entity.player.Player entity, final int newCooldown, final PlayerExpCooldownChangeEvent.ChangeReason changeReason) {
        final Player player = (Player)entity.getBukkitEntity();
        final PlayerExpCooldownChangeEvent event = new PlayerExpCooldownChangeEvent(player, newCooldown, changeReason);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static PlayerItemMendEvent callPlayerItemMendEvent(final net.minecraft.world.entity.player.Player entity, final ExperienceOrb orb, final net.minecraft.world.item.ItemStack nmsMendedItem, final net.minecraft.world.entity.EquipmentSlot slot, final int repairAmount, final int consumedExperience) {
        final Player player = (Player)entity.getBukkitEntity();
        final ItemStack bukkitStack = CraftItemStack.asCraftMirror(nmsMendedItem);
        final PlayerItemMendEvent event = new PlayerItemMendEvent(player, bukkitStack, CraftEquipmentSlot.getSlot(slot), (org.bukkit.entity.ExperienceOrb)orb.getBukkitEntity(), repairAmount, consumedExperience);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static PlayerExpChangeEvent callPlayerExpChangeEvent(final net.minecraft.world.entity.player.Player entity, final ExperienceOrb entityOrb, final int expAmount) {
        final Player player = (Player)entity.getBukkitEntity();
        final org.bukkit.entity.ExperienceOrb source = (org.bukkit.entity.ExperienceOrb)entityOrb.getBukkitEntity();
        final PlayerExpChangeEvent event = new PlayerExpChangeEvent(player, source, expAmount);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean handleBlockGrowEvent(final Level world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        final CraftBlockState snapshot = CraftBlockStates.getBlockState(world, pos);
        snapshot.setData(state);
        final BlockGrowEvent event = new BlockGrowEvent(snapshot.getBlock(), snapshot);
        if (event.callEvent()) {
            snapshot.place(flags);
            return true;
        }
        return false;
    }
    
    public static FluidLevelChangeEvent callFluidLevelChangeEvent(final Level world, final BlockPos block, final net.minecraft.world.level.block.state.BlockState newData) {
        final FluidLevelChangeEvent event = new FluidLevelChangeEvent(CraftBlock.at(world, block), CraftBlockData.fromData(newData));
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static FoodLevelChangeEvent callFoodLevelChangeEvent(final net.minecraft.world.entity.player.Player entity, final int level) {
        return callFoodLevelChangeEvent(entity, level, null);
    }
    
    public static FoodLevelChangeEvent callFoodLevelChangeEvent(final net.minecraft.world.entity.player.Player entity, final int level, final net.minecraft.world.item.ItemStack item) {
        final FoodLevelChangeEvent event = new FoodLevelChangeEvent(entity.getBukkitEntity(), level, (item == null) ? null : CraftItemStack.asBukkitCopy(item));
        entity.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static PigZapEvent callPigZapEvent(final Entity pig, final Entity lightning, final Entity pigzombie) {
        final PigZapEvent event = new PigZapEvent((Pig)pig.getBukkitEntity(), (LightningStrike)lightning.getBukkitEntity(), (PigZombie)pigzombie.getBukkitEntity());
        pig.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callHorseJumpEvent(final Entity horse, final float power) {
        final HorseJumpEvent event = new HorseJumpEvent((AbstractHorse)horse.getBukkitEntity(), power);
        horse.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static EntityZapEvent callEntityZapEvent(final Entity entity, final Entity lightning, final Entity changedEntity) {
        final EntityZapEvent event = new EntityZapEvent(entity.getBukkitEntity(), (LightningStrike)lightning.getBukkitEntity(), changedEntity.getBukkitEntity());
        entity.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callEntityChangeBlockEvent(final Entity entity, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState newState) {
        return callEntityChangeBlockEvent(entity, pos, newState, false);
    }
    
    public static boolean callEntityChangeBlockEvent(final Entity entity, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState newState, final boolean cancelled) {
        final Block block = CraftBlock.at(entity.level(), pos);
        final EntityChangeBlockEvent event = new EntityChangeBlockEvent(entity.getBukkitEntity(), block, CraftBlockData.fromData(newState));
        event.setCancelled(cancelled);
        event.getEntity().getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static CreeperPowerEvent callCreeperPowerEvent(final Entity creeper, final Entity lightning, final CreeperPowerEvent.PowerCause cause) {
        final CreeperPowerEvent event = new CreeperPowerEvent((Creeper)creeper.getBukkitEntity(), (LightningStrike)lightning.getBukkitEntity(), cause);
        creeper.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityTargetEvent callEntityTargetEvent(final Entity entity, final Entity target, final EntityTargetEvent.TargetReason reason) {
        final EntityTargetEvent event = new EntityTargetEvent(entity.getBukkitEntity(), (target == null) ? null : target.getBukkitEntity(), reason);
        entity.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityTargetLivingEntityEvent callEntityTargetLivingEvent(final Entity entity, final LivingEntity target, final EntityTargetEvent.TargetReason reason) {
        final EntityTargetLivingEntityEvent event = new EntityTargetLivingEntityEvent(entity.getBukkitEntity(), (target == null) ? null : ((org.bukkit.entity.LivingEntity)target.getBukkitEntity()), reason);
        entity.getBukkitEntity().getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityBreakDoorEvent callEntityBreakDoorEvent(final Entity entity, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState newState) {
        final org.bukkit.entity.Entity entity2 = entity.getBukkitEntity();
        final Block block = CraftBlock.at(entity.level(), pos);
        final EntityBreakDoorEvent event = new EntityBreakDoorEvent((org.bukkit.entity.LivingEntity)entity2, block, newState.createCraftBlockData());
        entity2.getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    @Nullable
    public static AbstractContainerMenu callInventoryOpenEvent(final ServerPlayer player, final AbstractContainerMenu container) {
        return callInventoryOpenEventWithTitle(player, container).getSecond();
    }
    
    public static Pair<net.kyori.adventure.text.Component, AbstractContainerMenu> callInventoryOpenEventWithTitle(final ServerPlayer player, final AbstractContainerMenu container) {
        return callInventoryOpenEventWithTitle(player, container, false);
    }
    
    public static Pair<net.kyori.adventure.text.Component, AbstractContainerMenu> callInventoryOpenEventWithTitle(final ServerPlayer player, final AbstractContainerMenu container, final boolean cancelled) {
        container.startOpen();
        if (player.containerMenu != player.inventoryMenu) {
            player.connection.handleContainerClose(new ServerboundContainerClosePacket(player.containerMenu.containerId), InventoryCloseEvent.Reason.OPEN_NEW);
        }
        final CraftServer server = player.level().getCraftServer();
        final CraftPlayer craftPlayer = player.getBukkitEntity();
        player.containerMenu.transferTo(container, craftPlayer);
        final InventoryOpenEvent event = new InventoryOpenEvent(container.getBukkitView());
        event.setCancelled(cancelled);
        server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            container.transferTo(player.containerMenu, craftPlayer);
            return Pair.of((net.kyori.adventure.text.Component)null, (AbstractContainerMenu)null);
        }
        return Pair.of(event.titleOverride(), container);
    }
    
    public static net.minecraft.world.item.ItemStack callPreCraftEvent(final CraftingContainer matrix, final Container resultInventory, final net.minecraft.world.item.ItemStack result, final InventoryView lastCraftView, final boolean isRepair) {
        final CraftInventoryCrafting inventory = new CraftInventoryCrafting(matrix, resultInventory);
        inventory.setResult(CraftItemStack.asCraftMirror(result));
        final PrepareItemCraftEvent event = new PrepareItemCraftEvent(inventory, lastCraftView, isRepair);
        Bukkit.getPluginManager().callEvent(event);
        return CraftItemStack.asNMSCopy(event.getInventory().getResult());
    }
    
    public static CrafterCraftEvent callCrafterCraftEvent(final BlockPos pos, final Level world, final net.minecraft.world.item.ItemStack result, final RecipeHolder<CraftingRecipe> holder) {
        final CraftBlock block = CraftBlock.at(world, pos);
        final CraftItemStack itemStack = CraftItemStack.asCraftMirror(result);
        final org.bukkit.inventory.CraftingRecipe craftingRecipe = (org.bukkit.inventory.CraftingRecipe)holder.toBukkitRecipe();
        final CrafterCraftEvent crafterCraftEvent = new CrafterCraftEvent(block, craftingRecipe, itemStack);
        Bukkit.getPluginManager().callEvent(crafterCraftEvent);
        return crafterCraftEvent;
    }
    
    @Deprecated
    public static ProjectileCollideEvent callProjectileCollideEvent(final Entity entity, final EntityHitResult position) {
        final Projectile projectile = (Projectile)entity.getBukkitEntity();
        final org.bukkit.entity.Entity collided = position.getEntity().getBukkitEntity();
        final ProjectileCollideEvent event = new ProjectileCollideEvent(projectile, collided);
        if (projectile.getShooter() instanceof Player && collided instanceof Player && !((Player)projectile.getShooter()).canSee((Player)collided)) {
            event.setCancelled(true);
            return event;
        }
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ProjectileLaunchEvent callProjectileLaunchEvent(final Entity entity) {
        final Projectile bukkitEntity = (Projectile)entity.getBukkitEntity();
        final ProjectileLaunchEvent event = new ProjectileLaunchEvent(bukkitEntity);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ProjectileHitEvent callProjectileHitEvent(final Entity entity, final HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.MISS) {
            return null;
        }
        Block hitBlock = null;
        BlockFace hitFace = null;
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult positionBlock = (BlockHitResult)hitResult;
            hitBlock = CraftBlock.at(entity.level(), positionBlock.getBlockPos());
            hitFace = CraftBlock.notchToBlockFace(positionBlock.getDirection());
        }
        org.bukkit.entity.Entity hitEntity = null;
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            hitEntity = ((EntityHitResult)hitResult).getEntity().getBukkitEntity();
        }
        boolean cancelled = false;
        if (hitEntity != null && hitResult instanceof EntityHitResult) {
            final EntityHitResult entityHitResult = (EntityHitResult)hitResult;
            cancelled = callProjectileCollideEvent(entity, entityHitResult).isCancelled();
        }
        final ProjectileHitEvent event = new ProjectileHitEvent((Projectile)entity.getBukkitEntity(), hitEntity, hitBlock, hitFace);
        event.setCancelled(cancelled);
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static ExpBottleEvent callExpBottleEvent(final Entity entity, final HitResult hitResult, final int exp) {
        final ThrownExpBottle bottle = (ThrownExpBottle)entity.getBukkitEntity();
        Block hitBlock = null;
        BlockFace hitFace = null;
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult positionBlock = (BlockHitResult)hitResult;
            hitBlock = CraftBlock.at(entity.level(), positionBlock.getBlockPos());
            hitFace = CraftBlock.notchToBlockFace(positionBlock.getDirection());
        }
        org.bukkit.entity.Entity hitEntity = null;
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            hitEntity = ((EntityHitResult)hitResult).getEntity().getBukkitEntity();
        }
        final ExpBottleEvent event = new ExpBottleEvent(bottle, hitEntity, hitBlock, hitFace, exp);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callBinaryRedstoneChange(final LevelAccessor level, final BlockPos pos, final boolean willBePowered) {
        final int oldCurrent = willBePowered ? 0 : 15;
        final int newCurrent = willBePowered ? 15 : 0;
        return callRedstoneChange(level, pos, oldCurrent, newCurrent).getNewCurrent() == newCurrent;
    }
    
    public static BlockRedstoneEvent callRedstoneChange(final LevelAccessor level, final BlockPos pos, final int oldCurrent, final int newCurrent) {
        final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, pos), oldCurrent, newCurrent);
        event.callEvent();
        return event;
    }
    
    public static NotePlayEvent callNotePlayEvent(final Level world, final BlockPos pos, final NoteBlockInstrument instrument, final int note) {
        final NotePlayEvent event = new NotePlayEvent(CraftBlock.at(world, pos), Instrument.getByType((byte)instrument.ordinal()), new Note(note));
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static void callPlayerItemBreakEvent(final ServerPlayer human, final net.minecraft.world.item.ItemStack brokenItem) {
        final CraftItemStack item = CraftItemStack.asCraftMirror(brokenItem);
        final PlayerItemBreakEvent event = new PlayerItemBreakEvent(human.getBukkitEntity(), item);
        Bukkit.getPluginManager().callEvent(event);
    }
    
    public static BlockIgniteEvent callBlockIgniteEvent(final Level world, final BlockPos pos, final BlockPos sourcePos) {
        final Block igniter = CraftBlock.at(world, sourcePos);
        BlockIgniteEvent.IgniteCause cause = null;
        switch (igniter.getType()) {
            case LAVA: {
                cause = BlockIgniteEvent.IgniteCause.LAVA;
                break;
            }
            case DISPENSER: {
                cause = BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL;
                break;
            }
            default: {
                cause = BlockIgniteEvent.IgniteCause.SPREAD;
                break;
            }
        }
        final BlockIgniteEvent event = new BlockIgniteEvent(CraftBlock.at(world, pos), cause, igniter);
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockIgniteEvent callBlockIgniteEvent(final Level world, final BlockPos pos, final Entity igniter) {
        org.bukkit.entity.Entity bukkitIgniter = igniter.getBukkitEntity();
        final BlockIgniteEvent.IgniteCause cause = switch (bukkitIgniter.getType()) {
            case END_CRYSTAL -> BlockIgniteEvent.IgniteCause.ENDER_CRYSTAL;
            case LIGHTNING_BOLT -> BlockIgniteEvent.IgniteCause.LIGHTNING;
            case SMALL_FIREBALL,  FIREBALL -> BlockIgniteEvent.IgniteCause.FIREBALL;
            case ARROW -> BlockIgniteEvent.IgniteCause.ARROW;
            default -> BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL;
        };
        if (igniter instanceof final net.minecraft.world.entity.projectile.Projectile projectile) {
            final Entity shooter = projectile.getOwner();
            if (shooter != null) {
                bukkitIgniter = shooter.getBukkitEntity();
            }
        }
        final BlockIgniteEvent event = new BlockIgniteEvent(CraftBlock.at(world, pos), cause, bukkitIgniter);
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockIgniteEvent callBlockIgniteEvent(final Level world, final BlockPos pos, final Explosion explosion) {
        final org.bukkit.entity.Entity igniter = (explosion.getDirectSourceEntity() == null) ? null : explosion.getDirectSourceEntity().getBukkitEntity();
        final BlockIgniteEvent event = new BlockIgniteEvent(CraftBlock.at(world, pos), BlockIgniteEvent.IgniteCause.EXPLOSION, igniter);
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockIgniteEvent callBlockIgniteEvent(final Level world, final BlockPos pos, final BlockIgniteEvent.IgniteCause cause, final Entity igniter) {
        final BlockIgniteEvent event = new BlockIgniteEvent(CraftBlock.at(world, pos), cause, igniter.getBukkitEntity());
        world.getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static void handleInventoryCloseEvent(final net.minecraft.world.entity.player.Player human, final InventoryCloseEvent.Reason reason) {
        final InventoryCloseEvent event = new InventoryCloseEvent(human.containerMenu.getBukkitView(), reason);
        human.level().getCraftServer().getPluginManager().callEvent(event);
        human.containerMenu.transferTo(human.inventoryMenu, human.getBukkitEntity());
    }
    
    public static net.minecraft.world.item.ItemStack handleEditBookEvent(final ServerPlayer player, final int itemInHandIndex, final net.minecraft.world.item.ItemStack itemInHand, final net.minecraft.world.item.ItemStack newBookItem) {
        final PlayerEditBookEvent editBookEvent = new PlayerEditBookEvent(player.getBukkitEntity(), (itemInHandIndex >= 0 && itemInHandIndex <= 8) ? itemInHandIndex : -1, (BookMeta)CraftItemStack.getItemMeta(itemInHand), (BookMeta)CraftItemStack.getItemMeta(newBookItem), newBookItem.is(Items.WRITTEN_BOOK));
        player.level().getCraftServer().getPluginManager().callEvent(editBookEvent);
        if (itemInHand != null && itemInHand.is(Items.WRITABLE_BOOK)) {
            if (!editBookEvent.isCancelled()) {
                if (editBookEvent.isSigning()) {
                    itemInHand.setItem(Items.WRITTEN_BOOK);
                }
                final BookMeta meta = editBookEvent.getNewBookMeta();
                CraftItemStack.setItemMeta(itemInHand, meta);
            }
            else {
                player.containerMenu.forceSlot(player.getInventory(), itemInHandIndex);
            }
        }
        return itemInHand;
    }
    
    public static void callRecipeBookSettingsEvent(final ServerPlayer player, final RecipeBookType type, final boolean open, final boolean filter) {
        final PlayerRecipeBookSettingsChangeEvent.RecipeBookType bukkitType = PlayerRecipeBookSettingsChangeEvent.RecipeBookType.values()[type.ordinal()];
        Bukkit.getPluginManager().callEvent(new PlayerRecipeBookSettingsChangeEvent(player.getBukkitEntity(), bukkitType, open, filter));
    }
    
    public static boolean handlePlayerUnleashEntityEvent(final Leashable leashable, final net.minecraft.world.entity.player.Player player, @Nullable final InteractionHand hand, final boolean dropLeash, final boolean resendState) {
        if (leashable instanceof final Entity entity) {
            return handlePlayerUnleashEntityEvent(entity, player, hand, dropLeash, resendState);
        }
        return true;
    }
    
    public static boolean handlePlayerUnleashEntityEvent(final Entity entity, final net.minecraft.world.entity.player.Player player, @Nullable final InteractionHand hand, final boolean dropLeash, final boolean resendState) {
        if (player == null || hand == null) {
            if (entity instanceof final Leashable leashable) {
                if (dropLeash) {
                    leashable.dropLeash();
                }
                else {
                    leashable.removeLeash();
                }
            }
            return true;
        }
        final PlayerUnleashEntityEvent event = new PlayerUnleashEntityEvent(entity.getBukkitEntity(), (Player)player.getBukkitEntity(), CraftEquipmentSlot.getHand(hand), dropLeash);
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            if (resendState && entity instanceof Leashable) {
                final Leashable leashable2 = (Leashable)entity;
                ((ServerPlayer)player).connection.send(new ClientboundSetEntityLinkPacket(entity, leashable2.getLeashHolder()));
            }
            return false;
        }
        if (entity instanceof final Leashable leashable2) {
            if (event.isDropLeash()) {
                leashable2.dropLeash();
            }
            else {
                leashable2.removeLeash();
            }
        }
        return true;
    }
    
    public static boolean handlePlayerLeashEntityEvent(final Leashable leashed, final Entity leashHolder, final net.minecraft.world.entity.player.Player player, final InteractionHand hand) {
        if (leashed instanceof final Entity leashedEntity) {
            return !callPlayerLeashEntityEvent(leashedEntity, leashHolder, player, hand).isCancelled();
        }
        return true;
    }
    
    @Nullable
    public static PlayerLeashEntityEvent callPlayerLeashEntityEvent(final Leashable leashed, final Entity leashHolder, final net.minecraft.world.entity.player.Player player, final InteractionHand hand) {
        if (leashed instanceof final Entity leashedEntity) {
            return callPlayerLeashEntityEvent(leashedEntity, leashHolder, player, hand);
        }
        return null;
    }
    
    public static PlayerLeashEntityEvent callPlayerLeashEntityEvent(final Entity entity, final Entity leashHolder, final net.minecraft.world.entity.player.Player player, final InteractionHand hand) {
        final PlayerLeashEntityEvent event = new PlayerLeashEntityEvent(entity.getBukkitEntity(), leashHolder.getBukkitEntity(), (Player)player.getBukkitEntity(), CraftEquipmentSlot.getHand(hand));
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callPlayerRiptideEvent(final net.minecraft.world.entity.player.Player player, final net.minecraft.world.item.ItemStack tridentItemStack, final float velocityX, final float velocityY, final float velocityZ) {
        final PlayerRiptideEvent event = new PlayerRiptideEvent((Player)player.getBukkitEntity(), CraftItemStack.asCraftMirror(tridentItemStack), new Vector(velocityX, velocityY, velocityZ));
        return event.callEvent();
    }
    
    public static BlockShearEntityEvent callBlockShearEntityEvent(final Entity animal, final Block dispenser, final CraftItemStack is, final List<net.minecraft.world.item.ItemStack> drops) {
        final BlockShearEntityEvent bse = new BlockShearEntityEvent(dispenser, animal.getBukkitEntity(), is, Lists.transform(drops, (com.google.common.base.Function<? super net.minecraft.world.item.ItemStack, ? extends ItemStack>)CraftItemStack::asCraftMirror));
        Bukkit.getPluginManager().callEvent(bse);
        return bse;
    }
    
    public static PlayerShearEntityEvent handlePlayerShearEntityEvent(final net.minecraft.world.entity.player.Player player, final Entity sheared, final net.minecraft.world.item.ItemStack shears, final InteractionHand hand, final List<net.minecraft.world.item.ItemStack> drops) {
        if (!(player instanceof ServerPlayer)) {
            return null;
        }
        final PlayerShearEntityEvent event = new PlayerShearEntityEvent((Player)player.getBukkitEntity(), sheared.getBukkitEntity(), CraftItemStack.asCraftMirror(shears), (hand == InteractionHand.OFF_HAND) ? EquipmentSlot.OFF_HAND : EquipmentSlot.HAND, Lists.transform(drops, (com.google.common.base.Function<? super net.minecraft.world.item.ItemStack, ? extends ItemStack>)CraftItemStack::asCraftMirror));
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static Cancellable handleStatisticsIncrease(final net.minecraft.world.entity.player.Player entityHuman, final Stat<?> statistic, final int current, final int newValue) {
        final Player player = ((ServerPlayer)entityHuman).getBukkitEntity();
        final Statistic stat = CraftStatistic.getBukkitStatistic(statistic);
        if (stat == null) {
            System.err.println("Unhandled statistic: " + String.valueOf(statistic));
            return null;
        }
        switch (stat) {
            case FALL_ONE_CM:
            case BOAT_ONE_CM:
            case CLIMB_ONE_CM:
            case WALK_ON_WATER_ONE_CM:
            case WALK_UNDER_WATER_ONE_CM:
            case FLY_ONE_CM:
            case HORSE_ONE_CM:
            case MINECART_ONE_CM:
            case PIG_ONE_CM:
            case PLAY_ONE_MINUTE:
            case SWIM_ONE_CM:
            case WALK_ONE_CM:
            case SPRINT_ONE_CM:
            case CROUCH_ONE_CM:
            case TIME_SINCE_DEATH:
            case SNEAK_TIME:
            case TOTAL_WORLD_TIME:
            case TIME_SINCE_REST:
            case AVIATE_ONE_CM:
            case STRIDER_ONE_CM:
            case HAPPY_GHAST_ONE_CM:
            case NAUTILUS_ONE_CM: {
                return null;
            }
            default: {
                Event event;
                if (stat.getType() == Statistic.Type.UNTYPED) {
                    event = new PlayerStatisticIncrementEvent(player, stat, current, newValue);
                }
                else if (stat.getType() == Statistic.Type.ENTITY) {
                    final org.bukkit.entity.EntityType entityType = CraftStatistic.getEntityTypeFromStatistic((Stat<EntityType<?>>)statistic);
                    event = new PlayerStatisticIncrementEvent(player, stat, current, newValue, entityType);
                }
                else {
                    final Material material = CraftStatistic.getMaterialFromStatistic(statistic);
                    event = new PlayerStatisticIncrementEvent(player, stat, current, newValue, material);
                }
                event.callEvent();
                return (Cancellable)event;
            }
        }
    }
    
    public static boolean callFireworkExplodeEvent(final FireworkRocketEntity firework) {
        final FireworkExplodeEvent event = new FireworkExplodeEvent((Firework)firework.getBukkitEntity());
        if (!event.callEvent()) {
            firework.discard(null);
            return false;
        }
        return true;
    }
    
    public static PrepareAnvilEvent callPrepareAnvilEvent(final AnvilView view, final net.minecraft.world.item.ItemStack item) {
        view.getTopInventory().setItem(2, CraftItemStack.asCraftMirror(item));
        return null;
    }
    
    public static PrepareGrindstoneEvent callPrepareGrindstoneEvent(final InventoryView view, final net.minecraft.world.item.ItemStack item) {
        view.getTopInventory().setItem(2, CraftItemStack.asCraftMirror(item));
        return null;
    }
    
    public static PrepareSmithingEvent callPrepareSmithingEvent(final InventoryView view, final net.minecraft.world.item.ItemStack item) {
        view.getTopInventory().setItem(3, CraftItemStack.asCraftMirror(item));
        return null;
    }
    
    public static void callPrepareResultEvent(final AbstractContainerMenu container, final int resultSlot) {
        final InventoryView view = container.getBukkitView();
        final ItemStack origItem = view.getTopInventory().getItem(resultSlot);
        final CraftItemStack result = (origItem != null) ? CraftItemStack.asCraftCopy(origItem) : null;
        PrepareResultEvent event;
        if (view.getTopInventory() instanceof AnvilInventory && view instanceof AnvilView) {
            final AnvilView anvilView = (AnvilView)view;
            event = new PrepareAnvilEvent(anvilView, result);
        }
        else if (view.getTopInventory() instanceof GrindstoneInventory) {
            event = new PrepareGrindstoneEvent(view, result);
        }
        else if (view.getTopInventory() instanceof SmithingInventory) {
            event = new PrepareSmithingEvent(view, result);
        }
        else {
            event = new PrepareResultEvent(view, result);
        }
        event.callEvent();
        event.getInventory().setItem(resultSlot, event.getResult());
        container.broadcastChanges();
    }
    
    public static SpawnerSpawnEvent callSpawnerSpawnEvent(final Entity spawnee, final BlockPos pos) {
        final CraftEntity entity = spawnee.getBukkitEntity();
        BlockState state = CraftBlock.at(spawnee.level(), pos).getState();
        if (!(state instanceof CreatureSpawner)) {
            state = null;
        }
        final SpawnerSpawnEvent event = new SpawnerSpawnEvent(entity, (CreatureSpawner)state);
        entity.getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static TrialSpawnerSpawnEvent callTrialSpawnerSpawnEvent(final Entity spawnee, final BlockPos pos) {
        final CraftEntity entity = spawnee.getBukkitEntity();
        BlockState state = CraftBlock.at(spawnee.level(), pos).getState();
        if (!(state instanceof TrialSpawner)) {
            state = null;
        }
        final TrialSpawnerSpawnEvent event = new TrialSpawnerSpawnEvent(entity, (TrialSpawner)state);
        entity.getServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockDispenseLootEvent callBlockDispenseLootEvent(final ServerLevel level, final BlockPos pos, final net.minecraft.world.entity.player.Player player, final List<net.minecraft.world.item.ItemStack> rewardLoot, final LootTable lootTable) {
        final List<ItemStack> craftItemStacks = rewardLoot.stream().map((Function<? super Object, ?>)CraftItemStack::asBukkitCopy).collect((Collector<? super Object, ?, List<ItemStack>>)Collectors.toList());
        final BlockDispenseLootEvent event = new BlockDispenseLootEvent((player == null) ? null : ((Player)player.getBukkitEntity()), CraftBlock.at(level, pos), craftItemStacks, lootTable.craftLootTable);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static VaultDisplayItemEvent callVaultDisplayItemEvent(final ServerLevel level, final BlockPos pos, final net.minecraft.world.item.ItemStack displayitemStack) {
        final VaultDisplayItemEvent event = new VaultDisplayItemEvent(CraftBlock.at(level, pos), CraftItemStack.asBukkitCopy(displayitemStack));
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityToggleGlideEvent callToggleGlideEvent(final LivingEntity entity, final boolean gliding) {
        final EntityToggleGlideEvent event = new EntityToggleGlideEvent((org.bukkit.entity.LivingEntity)entity.getBukkitEntity(), gliding);
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityToggleSwimEvent callToggleSwimEvent(final LivingEntity entity, final boolean swimming) {
        final EntityToggleSwimEvent event = new EntityToggleSwimEvent((org.bukkit.entity.LivingEntity)entity.getBukkitEntity(), swimming);
        entity.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static AreaEffectCloudApplyEvent callAreaEffectCloudApplyEvent(final AreaEffectCloud cloud, final List<org.bukkit.entity.LivingEntity> entities) {
        final AreaEffectCloudApplyEvent event = new AreaEffectCloudApplyEvent((org.bukkit.entity.AreaEffectCloud)cloud.getBukkitEntity(), entities);
        cloud.level().getCraftServer().getPluginManager().callEvent(event);
        return event;
    }
    
    public static VehicleCreateEvent callVehicleCreateEvent(final Entity entity) {
        final Vehicle bukkitEntity = (Vehicle)entity.getBukkitEntity();
        final VehicleCreateEvent event = new VehicleCreateEvent(bukkitEntity);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityBreedEvent callEntityBreedEvent(final LivingEntity child, final LivingEntity mother, final LivingEntity father, final LivingEntity breeder, final net.minecraft.world.item.ItemStack bredWith, final int experience) {
        final org.bukkit.entity.LivingEntity breederEntity = (breeder == null) ? null : ((org.bukkit.entity.LivingEntity)breeder.getBukkitEntity());
        final CraftItemStack bredWithStack = (bredWith == null) ? null : CraftItemStack.asCraftMirror(bredWith).clone();
        final EntityBreedEvent event = new EntityBreedEvent((org.bukkit.entity.LivingEntity)child.getBukkitEntity(), (org.bukkit.entity.LivingEntity)mother.getBukkitEntity(), (org.bukkit.entity.LivingEntity)father.getBukkitEntity(), breederEntity, bredWithStack, experience);
        event.callEvent();
        return event;
    }
    
    public static BlockPhysicsEvent callBlockPhysicsEvent(final LevelAccessor world, final BlockPos pos) {
        final Block block = CraftBlock.at(world, pos);
        final BlockPhysicsEvent event = new BlockPhysicsEvent(block, block.getBlockData());
        if (world instanceof Level) {
            event.callEvent();
        }
        return event;
    }
    
    public static EntityPotionEffectEvent callEntityPotionEffectChangeEvent(final LivingEntity entity, @Nullable final MobEffectInstance oldEffect, @Nullable final MobEffectInstance newEffect, final EntityPotionEffectEvent.Cause cause) {
        return callEntityPotionEffectChangeEvent(entity, oldEffect, newEffect, cause, true);
    }
    
    public static EntityPotionEffectEvent callEntityPotionEffectChangeEvent(final LivingEntity entity, @Nullable final MobEffectInstance oldEffect, @Nullable final MobEffectInstance newEffect, final EntityPotionEffectEvent.Cause cause, final EntityPotionEffectEvent.Action action) {
        return callEntityPotionEffectChangeEvent(entity, oldEffect, newEffect, cause, action, true);
    }
    
    public static EntityPotionEffectEvent callEntityPotionEffectChangeEvent(final LivingEntity entity, @Nullable final MobEffectInstance oldEffect, @Nullable final MobEffectInstance newEffect, final EntityPotionEffectEvent.Cause cause, final boolean willOverride) {
        EntityPotionEffectEvent.Action action = EntityPotionEffectEvent.Action.CHANGED;
        if (oldEffect == null) {
            action = EntityPotionEffectEvent.Action.ADDED;
        }
        else if (newEffect == null) {
            action = EntityPotionEffectEvent.Action.REMOVED;
        }
        return callEntityPotionEffectChangeEvent(entity, oldEffect, newEffect, cause, action, willOverride);
    }
    
    public static EntityPotionEffectEvent callEntityPotionEffectChangeEvent(final LivingEntity entity, @Nullable final MobEffectInstance oldEffect, @Nullable final MobEffectInstance newEffect, final EntityPotionEffectEvent.Cause cause, final EntityPotionEffectEvent.Action action, final boolean willOverride) {
        final PotionEffect bukkitOldEffect = (oldEffect == null) ? null : CraftPotionUtil.toBukkit(oldEffect);
        final PotionEffect bukkitNewEffect = (newEffect == null) ? null : CraftPotionUtil.toBukkit(newEffect);
        Preconditions.checkState(bukkitOldEffect != null || bukkitNewEffect != null, (Object)"Old and new potion effect are both null");
        final EntityPotionEffectEvent event = new EntityPotionEffectEvent((org.bukkit.entity.LivingEntity)entity.getBukkitEntity(), bukkitOldEffect, bukkitNewEffect, cause, action, willOverride);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean handleBlockFormEvent(final Level world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        return handleBlockFormEvent(world, pos, state, flags, null);
    }
    
    public static boolean handleBlockFormEvent(final Level world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags, @Nullable final Entity entity) {
        return handleBlockFormEvent(world, pos, state, flags, entity, false);
    }
    
    public static boolean handleBlockFormEvent(final Level world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @net.minecraft.world.level.block.Block.UpdateFlags final int flags, @Nullable final Entity entity, final boolean checkSetResult) {
        final CraftBlockState snapshot = CraftBlockStates.getBlockState(world, pos);
        snapshot.setData(state);
        final BlockFormEvent event = (entity == null) ? new BlockFormEvent(snapshot.getBlock(), snapshot) : new EntityBlockFormEvent(entity.getBukkitEntity(), snapshot.getBlock(), snapshot);
        if (event.callEvent()) {
            final boolean result = snapshot.place(flags);
            return !checkSetResult || result;
        }
        return false;
    }
    
    public static boolean handleBatToggleSleepEvent(final Entity bat, final boolean awake) {
        final BatToggleSleepEvent event = new BatToggleSleepEvent((Bat)bat.getBukkitEntity(), awake);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static PlayerRecipeDiscoverEvent callPlayerRecipeListUpdateEvent(final net.minecraft.world.entity.player.Player player, final RecipeHolder<?> recipeHolder) {
        final PlayerRecipeDiscoverEvent event = new PlayerRecipeDiscoverEvent((Player)player.getBukkitEntity(), CraftNamespacedKey.fromMinecraft(recipeHolder.id().identifier()), ((net.minecraft.world.item.crafting.Recipe)recipeHolder.value()).showNotification());
        event.callEvent();
        return event;
    }
    
    public static EntityPickupItemEvent callEntityPickupItemEvent(final Entity entity, final ItemEntity item, final int remaining) {
        return callEntityPickupItemEvent(entity, item, remaining, false);
    }
    
    public static EntityPickupItemEvent callEntityPickupItemEvent(final Entity entity, final ItemEntity item, final int remaining, final boolean cancelled) {
        final EntityPickupItemEvent event = new EntityPickupItemEvent((org.bukkit.entity.LivingEntity)entity.getBukkitEntity(), (Item)item.getBukkitEntity(), remaining);
        event.setCancelled(cancelled);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static LightningStrikeEvent callLightningStrikeEvent(final LightningStrike entity, final LightningStrikeEvent.Cause cause) {
        final LightningStrikeEvent event = new LightningStrikeEvent(entity.getWorld(), entity, cause);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callRaidTriggerEvent(final Level level, final Raid raid, final ServerPlayer player) {
        final RaidTriggerEvent event = new RaidTriggerEvent(new CraftRaid(raid, level), level.getWorld(), player.getBukkitEntity());
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static void callRaidFinishEvent(final Level level, final Raid raid, final List<Player> players) {
        final RaidFinishEvent event = new RaidFinishEvent(new CraftRaid(raid, level), level.getWorld(), players);
        Bukkit.getPluginManager().callEvent(event);
    }
    
    public static void callRaidStopEvent(final Level level, final Raid raid, final RaidStopEvent.Reason reason) {
        final RaidStopEvent event = new RaidStopEvent(new CraftRaid(raid, level), level.getWorld(), reason);
        Bukkit.getPluginManager().callEvent(event);
    }
    
    public static void callRaidSpawnWaveEvent(final Level level, final Raid raid, final Raider leader, final Set<Raider> raiders) {
        final org.bukkit.entity.Raider bukkitLeader = (org.bukkit.entity.Raider)leader.getBukkitEntity();
        final List<org.bukkit.entity.Raider> bukkitRaiders = new ArrayList<org.bukkit.entity.Raider>(raiders.size());
        for (final Raider raider : raiders) {
            bukkitRaiders.add((org.bukkit.entity.Raider)raider.getBukkitEntity());
        }
        final RaidSpawnWaveEvent event = new RaidSpawnWaveEvent(new CraftRaid(raid, level), level.getWorld(), bukkitLeader, bukkitRaiders);
        event.callEvent();
    }
    
    public static LootGenerateEvent callLootGenerateEvent(final Container inventory, final LootTable lootTable, final LootContext lootInfo, final List<net.minecraft.world.item.ItemStack> loot, final boolean plugin) {
        final CraftWorld world = lootInfo.getLevel().getWorld();
        final Entity entity = lootInfo.getOptionalParameter(LootContextParams.THIS_ENTITY);
        final List<ItemStack> bukkitLoot = loot.stream().map((Function<? super Object, ?>)CraftItemStack::asCraftMirror).collect((Collector<? super Object, ?, List<ItemStack>>)Collectors.toCollection((Supplier<R>)ArrayList::new));
        final LootGenerateEvent event = new LootGenerateEvent(world, (entity != null) ? entity.getBukkitEntity() : null, inventory.getOwner(), lootTable.craftLootTable, CraftLootTable.convertContext(lootInfo), bukkitLoot, plugin);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static boolean callStriderTemperatureChangeEvent(final Strider strider, final boolean shivering) {
        final StriderTemperatureChangeEvent event = new StriderTemperatureChangeEvent((org.bukkit.entity.Strider)strider.getBukkitEntity(), shivering);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static boolean handleEntitySpellCastEvent(final SpellcasterIllager caster, final SpellcasterIllager.IllagerSpell spell) {
        final EntitySpellCastEvent event = new EntitySpellCastEvent((Spellcaster)caster.getBukkitEntity(), CraftSpellcaster.toBukkitSpell(spell));
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static ArrowBodyCountChangeEvent callArrowBodyCountChangeEvent(final LivingEntity entity, final int oldAmount, final int newAmount, final boolean isReset) {
        final org.bukkit.entity.LivingEntity bukkitEntity = (org.bukkit.entity.LivingEntity)entity.getBukkitEntity();
        final ArrowBodyCountChangeEvent event = new ArrowBodyCountChangeEvent(bukkitEntity, oldAmount, newAmount, isReset);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityExhaustionEvent callPlayerExhaustionEvent(final net.minecraft.world.entity.player.Player humanEntity, final EntityExhaustionEvent.ExhaustionReason exhaustionReason, final float exhaustion) {
        final EntityExhaustionEvent event = new EntityExhaustionEvent(humanEntity.getBukkitEntity(), exhaustionReason, exhaustion);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static PiglinBarterEvent callPiglinBarterEvent(final Piglin piglin, final List<net.minecraft.world.item.ItemStack> outcome, final net.minecraft.world.item.ItemStack input) {
        final PiglinBarterEvent event = new PiglinBarterEvent((org.bukkit.entity.Piglin)piglin.getBukkitEntity(), CraftItemStack.asBukkitCopy(input), (List<ItemStack>)outcome.stream().map((Function<? super Object, ?>)CraftItemStack::asBukkitCopy).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static void callEntitiesLoadEvent(final Level world, final ChunkPos coords, final List<Entity> entities) {
        final List<org.bukkit.entity.Entity> bukkitEntities = Collections.unmodifiableList((List<? extends org.bukkit.entity.Entity>)entities.stream().map((Function<? super Object, ?>)Entity::getBukkitEntity).collect((Collector<? super Object, ?, List<? extends T>>)Collectors.toList()));
        final EntitiesLoadEvent event = new EntitiesLoadEvent(new CraftChunk((ServerLevel)world, coords.x, coords.z), bukkitEntities);
        Bukkit.getPluginManager().callEvent(event);
    }
    
    public static void callEntitiesUnloadEvent(final Level world, final ChunkPos coords, final List<Entity> entities) {
        final List<org.bukkit.entity.Entity> bukkitEntities = Collections.unmodifiableList((List<? extends org.bukkit.entity.Entity>)entities.stream().map((Function<? super Object, ?>)Entity::getBukkitEntity).collect((Collector<? super Object, ?, List<? extends T>>)Collectors.toList()));
        final EntitiesUnloadEvent event = new EntitiesUnloadEvent(new CraftChunk((ServerLevel)world, coords.x, coords.z), bukkitEntities);
        Bukkit.getPluginManager().callEvent(event);
    }
    
    public static boolean callTNTPrimeEvent(final Level world, final BlockPos pos, final TNTPrimeEvent.PrimeCause cause, final Entity causingEntity, final BlockPos causePosition) {
        final org.bukkit.entity.Entity bukkitEntity = (causingEntity == null) ? null : causingEntity.getBukkitEntity();
        final Block bukkitBlock = (causePosition == null) ? null : CraftBlock.at(world, causePosition);
        final TNTPrimeEvent event = new TNTPrimeEvent(CraftBlock.at(world, pos), cause, bukkitEntity, bukkitBlock);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static PlayerRecipeBookClickEvent callRecipeBookClickEvent(final ServerPlayer player, final Recipe recipe, final boolean shiftClick) {
        final PlayerRecipeBookClickEvent event = new PlayerRecipeBookClickEvent(player.getBukkitEntity(), recipe, shiftClick);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityTeleportEvent callEntityTeleportEvent(final Entity nmsEntity, final double x, final double y, final double z) {
        final CraftEntity entity = nmsEntity.getBukkitEntity();
        final Location to = new Location(entity.getWorld(), x, y, z, nmsEntity.getYRot(), nmsEntity.getXRot());
        return callEntityTeleportEvent(nmsEntity, to);
    }
    
    public static EntityTeleportEvent callEntityTeleportEvent(final Entity nmsEntity, final Location to) {
        final CraftEntity entity = nmsEntity.getBukkitEntity();
        final EntityTeleportEvent event = new EntityTeleportEvent(entity, entity.getLocation(), to);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    @Nullable
    public static PortalEventResult handlePortalEvents(final Entity entity, final Location to, final PortalType type, final int searchRadius, final int createRadius) {
        PortalEventResult result;
        if (entity instanceof final ServerPlayer player) {
            final PlayerTeleportEvent.TeleportCause cause = switch (type) {
                default -> throw new MatchException(null, null);
                case ENDER -> PlayerTeleportEvent.TeleportCause.END_PORTAL;
                case NETHER -> PlayerTeleportEvent.TeleportCause.NETHER_PORTAL;
                case END_GATEWAY -> PlayerTeleportEvent.TeleportCause.END_GATEWAY;
                case CUSTOM -> PlayerTeleportEvent.TeleportCause.PLUGIN;
            };
            result = callPlayerPortalEvent(player, to, cause, searchRadius, createRadius);
        }
        else {
            result = callEntityPortalEvent(entity, to, type, searchRadius, createRadius);
        }
        return result;
    }
    
    @Nullable
    public static PortalEventResult callPlayerPortalEvent(final ServerPlayer player, final Location to, final PlayerTeleportEvent.TeleportCause cause, final int searchRadius, final int createRadius) {
        final Player bukkitPlayer = player.getBukkitEntity();
        final Location from = bukkitPlayer.getLocation();
        final PlayerPortalEvent event = new PlayerPortalEvent(bukkitPlayer, from, to, cause, searchRadius, true, createRadius);
        event.callEvent();
        if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !player.isAlive()) {
            return null;
        }
        return new PortalEventResult(event.getTo(), event.getSearchRadius(), event.getCreationRadius(), event.getCanCreatePortal());
    }
    
    @Nullable
    public static PortalEventResult callEntityPortalEvent(final Entity entity, final Location to, final PortalType type, final int searchRadius, final int createRadius) {
        final org.bukkit.entity.Entity bukkitEntity = entity.getBukkitEntity();
        final Location from = bukkitEntity.getLocation();
        final EntityPortalEvent event = new EntityPortalEvent(bukkitEntity, from, to, searchRadius, true, createRadius, type);
        event.callEvent();
        if (event.isCancelled() || event.getTo() == null || event.getTo().getWorld() == null || !entity.isAlive()) {
            return null;
        }
        return new PortalEventResult(event.getTo(), event.getSearchRadius(), event.getCreationRadius(), event.getCanCreatePortal());
    }
    
    public static boolean callEntityInteractEvent(final Entity nmsEntity, final Block block) {
        final EntityInteractEvent event = new EntityInteractEvent(nmsEntity.getBukkitEntity(), block);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
    
    public static EntityExplodeEvent callEntityExplodeEvent(final Entity entity, final List<Block> blocks, final float yield, final Explosion.BlockInteraction effect) {
        final EntityExplodeEvent event = new EntityExplodeEvent(entity.getBukkitEntity(), entity.getBukkitEntity().getLocation(), blocks, yield, CraftExplosionResult.toExplosionResult(effect));
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static BlockExplodeEvent callBlockExplodeEvent(final Block block, final BlockState state, final List<Block> blocks, final float yield, final Explosion.BlockInteraction effect) {
        final BlockExplodeEvent event = new BlockExplodeEvent(block, state, blocks, yield, CraftExplosionResult.toExplosionResult(effect));
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ExplosionPrimeEvent callExplosionPrimeEvent(final Explosive explosive) {
        final ExplosionPrimeEvent event = new ExplosionPrimeEvent(explosive);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static ExplosionPrimeEvent callExplosionPrimeEvent(final Entity nmsEntity, final float size, final boolean fire) {
        final ExplosionPrimeEvent event = new ExplosionPrimeEvent(nmsEntity.getBukkitEntity(), size, fire);
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
    
    public static EntityKnockbackEvent callEntityKnockbackEvent(final CraftLivingEntity entity, final Entity pusher, final Entity attacker, final EntityKnockbackEvent.Cause cause, final double force, final Vec3 knockback) {
        Vector apiKnockback = CraftVector.toBukkit(knockback);
        final Vector currentVelocity = entity.getVelocity();
        final Vector legacyFinalKnockback = currentVelocity.clone().add(apiKnockback);
        final org.bukkit.event.entity.EntityKnockbackEvent.KnockbackCause legacyCause = org.bukkit.event.entity.EntityKnockbackEvent.KnockbackCause.valueOf(cause.name());
        org.bukkit.event.entity.EntityKnockbackEvent legacyEvent;
        if (pusher != null) {
            legacyEvent = new EntityKnockbackByEntityEvent(entity, pusher.getBukkitEntity(), legacyCause, force, apiKnockback, legacyFinalKnockback);
        }
        else {
            legacyEvent = new org.bukkit.event.entity.EntityKnockbackEvent(entity, legacyCause, force, apiKnockback, legacyFinalKnockback);
        }
        legacyEvent.callEvent();
        apiKnockback = legacyEvent.getFinalKnockback().subtract(currentVelocity);
        EntityKnockbackEvent event;
        if (attacker != null) {
            event = new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent(entity, attacker.getBukkitEntity(), cause, (float)force, apiKnockback);
        }
        else {
            event = new EntityKnockbackEvent(entity, cause, apiKnockback);
        }
        event.setCancelled(legacyEvent.isCancelled());
        event.callEvent();
        return event;
    }
    
    public static void callEntityRemoveEvent(final Entity entity, final EntityRemoveEvent.Cause cause) {
        if (entity instanceof ServerPlayer) {
            return;
        }
        if (cause == null) {
            return;
        }
        if (entity.generation) {
            return;
        }
        Bukkit.getPluginManager().callEvent(new EntityRemoveEvent(entity.getBukkitEntity(), cause));
    }
    
    public static void callPlayerUseUnknownEntityEvent(final net.minecraft.world.entity.player.Player player, final ServerboundInteractPacket packet, final InteractionHand hand, final Vec3 vector) {
        new PlayerUseUnknownEntityEvent((Player)player.getBukkitEntity(), packet.getEntityId(), packet.isAttack(), CraftEquipmentSlot.getHand(hand), (vector != null) ? CraftVector.toBukkit(vector) : null).callEvent();
    }
    
    public static net.minecraft.world.item.ItemStack handleWitchReadyPotionEvent(final Witch witch, @Nullable final net.minecraft.world.item.ItemStack potion) {
        final WitchReadyPotionEvent event = new WitchReadyPotionEvent((org.bukkit.entity.Witch)witch.getBukkitEntity(), CraftItemStack.asCraftMirror(potion));
        if (!event.callEvent() || event.getPotion() == null) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }
        return CraftItemStack.asNMSCopy(event.getPotion());
    }
    
    public static boolean handleBlockFailedDispenseEvent(final ServerLevel serverLevel, final BlockPos pos) {
        final Block block = CraftBlock.at(serverLevel, pos);
        final BlockFailedDispenseEvent event = new BlockFailedDispenseEvent(block);
        return event.callEvent();
    }
    
    public static boolean handleBlockPreDispenseEvent(final ServerLevel serverLevel, final BlockPos pos, final net.minecraft.world.item.ItemStack itemStack, final int slot) {
        final Block block = CraftBlock.at(serverLevel, pos);
        final BlockPreDispenseEvent event = new BlockPreDispenseEvent(block, CraftItemStack.asCraftMirror(itemStack), slot);
        return event.callEvent();
    }
    
    @Nullable
    public static net.minecraft.world.item.ItemStack handleBlockDispenseEvent(final BlockSource pointer, final BlockPos to, final net.minecraft.world.item.ItemStack itemStack, final DispenseItemBehavior instance) {
        final Block bukkitBlock = CraftBlock.at(pointer.level(), pointer.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemStack.isDamageableItem() ? itemStack : itemStack.copyWithCount(1));
        final BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), CraftVector.toBukkit(to));
        if (!event.callEvent()) {
            return itemStack;
        }
        if (!event.getItem().equals(craftItem)) {
            final net.minecraft.world.item.ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior itemBehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack);
            if (itemBehavior != DispenseItemBehavior.NOOP && itemBehavior != instance) {
                itemBehavior.dispense(pointer, eventStack);
                return itemStack;
            }
        }
        return null;
    }
    
    public static EntityFertilizeEggEvent callEntityFertilizeEggEvent(final Animal breeding, final Animal partner) {
        ServerPlayer serverPlayer = breeding.getLoveCause();
        if (serverPlayer == null) {
            serverPlayer = partner.getLoveCause();
        }
        final int experience = breeding.getRandom().nextInt(7) + 1;
        final EntityFertilizeEggEvent event = new EntityFertilizeEggEvent((org.bukkit.entity.LivingEntity)breeding.getBukkitEntity(), (org.bukkit.entity.LivingEntity)partner.getBukkitEntity(), (serverPlayer == null) ? null : serverPlayer.getBukkitEntity(), (breeding.breedItem == null) ? null : CraftItemStack.asCraftMirror(breeding.breedItem).clone(), experience);
        if (!event.callEvent()) {
            breeding.resetLove();
            partner.resetLove();
        }
        return event;
    }
    
    public static Component handleLoginResult(final PlayerList.LoginResult result, final PlayerConnection paperConnection, final Connection connection, final GameProfile profile, final MinecraftServer server, final boolean loginPhase) {
        final PlayerConnectionValidateLoginEvent event = new PlayerConnectionValidateLoginEvent(paperConnection, result.isAllowed() ? null : PaperAdventure.asAdventure(result.message()));
        event.callEvent();
        Component disconnectReason = PaperAdventure.asVanilla(event.getKickMessage());
        if (loginPhase) {
            disconnectReason = HorriblePlayerLoginEventHack.execute(connection, server, profile, (disconnectReason == null) ? PlayerList.LoginResult.ALLOW : new PlayerList.LoginResult(disconnectReason, (disconnectReason == null) ? PlayerLoginEvent.Result.KICK_OTHER : result.result()));
        }
        else if (connection.legacySavedLoginEventResultOverride != null) {
            disconnectReason = connection.legacySavedLoginEventResultOverride.orElse(null);
        }
        return disconnectReason;
    }
    
    public static boolean callTransporterValidateTarget(final PathfinderMob mob, final Level level, final BlockPos transportItemTarget) {
        if (ItemTransportingEntityValidateTargetEvent.getHandlerList().getRegisteredListeners().length == 0) {
            return true;
        }
        final ItemTransportingEntityValidateTargetEvent event = new ItemTransportingEntityValidateTargetEvent(mob.getBukkitEntity(), CraftBlock.at(level, transportItemTarget));
        event.callEvent();
        return event.isAllowed();
    }
    
    public static <T> GameRuleSetResult<T> handleGameRuleSet(final GameRule<T> rule, T value, final ServerLevel level, @Nullable final CommandSender sender) {
        final String valueStr = rule.serialize(value);
        final PaperWorldGameRuleChangeEvent event = new PaperWorldGameRuleChangeEvent(level.getWorld(), sender, CraftGameRule.minecraftToBukkit(rule), valueStr);
        if (event.callEvent()) {
            if (!event.getValue().equals(valueStr)) {
                value = rule.deserialize(event.getValue()).getOrThrow();
            }
            level.getGameRules().set(rule, value, level);
            return new GameRuleSetResult<T>(value, false);
        }
        return new GameRuleSetResult<T>(level.getGameRules().get(rule), true);
    }
    
    public static boolean callBlockLockCheckEvent(final BlockEntity blockEntity, final LockCode code, final Component displayName, final net.minecraft.world.entity.player.Player p) {
        if (UniverseConfig.enableParallelWorldTicking && p instanceof ServerPlayer) {
            final ServerPlayer serverPlayer = (ServerPlayer)p;
            if (blockEntity != null && blockEntity.getLevel() != serverPlayer.level()) {
                return false;
            }
        }
        if (p instanceof final ServerPlayer player) {
            if (blockEntity != null && blockEntity.getLevel() != null && blockEntity.getLevel().getBlockEntity(blockEntity.getBlockPos()) == blockEntity) {
                final Block block = CraftBlock.at(blockEntity.getLevel(), blockEntity.getBlockPos());
                final net.kyori.adventure.text.Component lockedMessage = net.kyori.adventure.text.Component.translatable("container.isLocked", PaperAdventure.asAdventure(displayName));
                final net.kyori.adventure.sound.Sound lockedSound = net.kyori.adventure.sound.Sound.sound((net.kyori.adventure.sound.Sound.Type)Sound.BLOCK_CHEST_LOCKED, net.kyori.adventure.sound.Sound.Source.BLOCK, 1.0f, 1.0f);
                final BlockLockCheckEvent event = new BlockLockCheckEvent(block, player.getBukkitEntity(), lockedMessage, lockedSound);
                event.callEvent();
                if (event.getResult() == Event.Result.ALLOW) {
                    return true;
                }
                if (event.getResult() == Event.Result.DENY || !code.canUnlock(player, event.isUsingCustomKeyItemStack() ? CraftItemStack.asNMSCopy(event.getKeyItem()) : player.getMainHandItem())) {
                    CraftEventFactory.LAST_BLOCK_LOCK_CHECK_EVENT = event;
                    return false;
                }
            }
        }
        return true;
    }
    
    public static boolean sendChestLockedNotifications(final Vec3 pos) {
        if (CraftEventFactory.LAST_BLOCK_LOCK_CHECK_EVENT != null) {
            final BlockLockCheckEvent event = CraftEventFactory.LAST_BLOCK_LOCK_CHECK_EVENT;
            CraftEventFactory.LAST_BLOCK_LOCK_CHECK_EVENT = null;
            if (event.getLockedMessage() != null) {
                event.getPlayer().sendActionBar(event.getLockedMessage());
            }
            if (event.getLockedSound() != null) {
                event.getPlayer().getWorld().playSound(event.getLockedSound(), pos.x(), pos.y(), pos.z());
            }
            return true;
        }
        return false;
    }
    
    public static ServerLevel callEndPortalTargetWorldEvent(final ServerLevel worldContainingPortal, final ServerLevel targetWorld, final Entity entity) {
        final EndPortalTargetWorldEvent event = new EndPortalTargetWorldEvent(worldContainingPortal.getWorld(), (targetWorld == null) ? null : targetWorld.getWorld(), entity.getBukkitEntity());
        worldContainingPortal.getCraftServer().getPluginManager().callEvent(event);
        if (event.getTargetWorld() == null) {
            return null;
        }
        return ((CraftWorld)event.getTargetWorld()).getHandle();
    }
    
    static {
        CraftEventFactory.sourceBlockOverride = null;
        sourceBlockOverrideLocal = new ThreadLocal<BlockPos>();
        FROM_FUNCTION = (stack -> {
            if (stack == null) {
                return null;
            }
            else {
                return new Entity.DefaultDrop(CraftItemType.bukkitToMinecraft(stack.getType()), stack, null);
            }
        });
        ZERO = Functions.constant((Object)-0.0);
        CraftEventFactory.LAST_BLOCK_LOCK_CHECK_EVENT = null;
    }
    
    record GameRuleSetResult<T>(T value, boolean cancelled) {}
}
