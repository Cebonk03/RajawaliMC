// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.npc.villager.VillagerType;
import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.EnumMap;
import com.destroystokyo.paper.entity.villager.ReputationType;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import com.destroystokyo.paper.entity.villager.Reputation;
import java.util.UUID;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.entity.ZombieVillager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Villager;

public class CraftVillager extends CraftAbstractVillager implements Villager
{
    public CraftVillager(final CraftServer server, final net.minecraft.world.entity.npc.villager.Villager entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.npc.villager.Villager getHandle() {
        return (net.minecraft.world.entity.npc.villager.Villager)super.entity;
    }
    
    @Override
    public void remove() {
        this.getHandle().releaseAllPois();
        super.remove();
    }
    
    @Override
    public Profession getProfession() {
        return CraftProfession.minecraftHolderToBukkit(this.getHandle().getVillagerData().profession());
    }
    
    @Override
    public void setProfession(final Profession profession) {
        Preconditions.checkArgument(profession != null, (Object)"Profession cannot be null");
        this.getHandle().setVillagerData(this.getHandle().getVillagerData().withProfession(CraftProfession.bukkitToMinecraftHolder(profession)));
    }
    
    @Override
    public Type getVillagerType() {
        return CraftType.minecraftHolderToBukkit(this.getHandle().getVillagerData().type());
    }
    
    @Override
    public void setVillagerType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"Type cannot be null");
        this.getHandle().setVillagerData(this.getHandle().getVillagerData().withType(CraftType.bukkitToMinecraftHolder(type)));
    }
    
    @Override
    public int getVillagerLevel() {
        return this.getHandle().getVillagerData().level();
    }
    
    @Override
    public void setVillagerLevel(final int level) {
        Preconditions.checkArgument(1 <= level && level <= 5, "level (%s) must be between [1, 5]", level);
        this.getHandle().setVillagerData(this.getHandle().getVillagerData().withLevel(level));
    }
    
    @Override
    public int getVillagerExperience() {
        return this.getHandle().getVillagerXp();
    }
    
    @Override
    public void setVillagerExperience(final int experience) {
        Preconditions.checkArgument(experience >= 0, "Experience (%s) must be positive", experience);
        this.getHandle().setVillagerXp(experience);
    }
    
    @Override
    public boolean increaseLevel(int amount) {
        Preconditions.checkArgument(amount > 0, (Object)"Level earned must be positive");
        final int supposedFinalLevel = this.getVillagerLevel() + amount;
        Preconditions.checkArgument(1 <= supposedFinalLevel && supposedFinalLevel <= 5, (Object)"Final level reached after the donation (%d) must be between [%d, %d]".formatted(supposedFinalLevel, 1, 5));
        final Int2ObjectMap<VillagerTrades.ItemListing[]> trades = VillagerTrades.TRADES.get(this.getHandle().getVillagerData().profession().unwrapKey().orElseThrow());
        if (trades == null || trades.isEmpty()) {
            this.getHandle().setVillagerData(this.getHandle().getVillagerData().withLevel(supposedFinalLevel));
            return false;
        }
        while (amount > 0) {
            this.getHandle().increaseMerchantCareer((ServerLevel)this.getHandle().level());
            --amount;
        }
        return true;
    }
    
    @Override
    public boolean addTrades(final int amount) {
        Preconditions.checkArgument(amount > 0, (Object)"Number of trades unlocked must be positive");
        return this.getHandle().updateTrades(amount);
    }
    
    @Override
    public int getRestocksToday() {
        return this.getHandle().numberOfRestocksToday;
    }
    
    @Override
    public void setRestocksToday(final int restocksToday) {
        this.getHandle().numberOfRestocksToday = restocksToday;
    }
    
    @Override
    public boolean sleep(final Location location) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Location needs to be in a world");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), (Object)"Cannot sleep across worlds");
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot sleep during world generation");
        final BlockPos position = CraftLocation.toBlockPosition(location);
        final BlockState state = this.getHandle().level().getBlockState(position);
        if (!(state.getBlock() instanceof BedBlock)) {
            return false;
        }
        this.getHandle().startSleeping(position);
        return true;
    }
    
    @Override
    public void wakeup() {
        Preconditions.checkState(this.isSleeping(), (Object)"Cannot wakeup if not sleeping");
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot wakeup during world generation");
        this.getHandle().stopSleeping();
    }
    
    @Override
    public void shakeHead() {
        this.getHandle().setUnhappy();
    }
    
    @Override
    public ZombieVillager zombify() {
        final net.minecraft.world.entity.monster.zombie.ZombieVillager entityzombievillager = Zombie.convertVillagerToZombieVillager(this.getHandle().level().getMinecraftWorld(), this.getHandle(), this.getHandle().blockPosition(), this.isSilent(), EntityTransformEvent.TransformReason.INFECTION, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return (entityzombievillager != null) ? ((ZombieVillager)entityzombievillager.getBukkitEntity()) : null;
    }
    
    @Override
    public Reputation getReputation(final UUID uniqueId) {
        final GossipContainer.EntityGossips rep = this.getHandle().getGossips().gossips.get(uniqueId);
        if (rep == null) {
            return new Reputation(new EnumMap<ReputationType, Integer>(ReputationType.class));
        }
        return rep.getPaperReputation();
    }
    
    @Override
    public Map<UUID, Reputation> getReputations() {
        return this.getHandle().getGossips().gossips.entrySet().stream().collect(Collectors.toMap((Function<? super Object, ? extends UUID>)Map.Entry::getKey, entry -> entry.getValue().getPaperReputation()));
    }
    
    @Override
    public void setReputation(final UUID uniqueId, final Reputation reputation) {
        final GossipContainer.EntityGossips nmsReputation = this.getHandle().getGossips().gossips.computeIfAbsent(uniqueId, key -> new GossipContainer.EntityGossips());
        nmsReputation.assignFromPaperReputation(reputation);
    }
    
    @Override
    public void setReputations(final Map<UUID, Reputation> reputations) {
        for (final Map.Entry<UUID, Reputation> entry : reputations.entrySet()) {
            this.setReputation(entry.getKey(), entry.getValue());
        }
    }
    
    @Override
    public void clearReputations() {
        this.getHandle().getGossips().gossips.clear();
    }
    
    @Override
    public void updateDemand() {
        this.getHandle().updateDemand();
    }
    
    @Override
    public void restock() {
        this.getHandle().restock();
    }
    
    public static class CraftType extends OldEnumHolderable<Type, VillagerType> implements Type
    {
        private static int count;
        
        public static Type minecraftHolderToBukkit(final net.minecraft.core.Holder<VillagerType> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.VILLAGER_TYPE);
        }
        
        public static net.minecraft.core.Holder<VillagerType> bukkitToMinecraftHolder(final Type bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftType(final net.minecraft.core.Holder<VillagerType> holder) {
            super(holder, CraftType.count++);
        }
        
        static {
            CraftType.count = 0;
        }
    }
    
    public static class CraftProfession extends OldEnumHolderable<Profession, VillagerProfession> implements Profession
    {
        private static int count;
        
        public static Profession minecraftToBukkit(final VillagerProfession minecraft) {
            return CraftRegistry.minecraftToBukkit(minecraft, Registries.VILLAGER_PROFESSION);
        }
        
        public static Profession minecraftHolderToBukkit(final net.minecraft.core.Holder<VillagerProfession> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.VILLAGER_PROFESSION);
        }
        
        public static net.minecraft.core.Holder<VillagerProfession> bukkitToMinecraftHolder(final Profession bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftProfession(final net.minecraft.core.Holder<VillagerProfession> holder) {
            super(holder, CraftProfession.count++);
        }
        
        static {
            CraftProfession.count = 0;
        }
    }
}
