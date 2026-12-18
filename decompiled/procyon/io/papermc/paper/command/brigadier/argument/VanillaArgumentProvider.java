// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import java.util.ServiceLoader;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.block.structure.Mirror;
import io.papermc.paper.entity.LookAnchor;
import org.bukkit.scoreboard.Criteria;
import java.util.UUID;
import org.bukkit.HeightMap;
import org.bukkit.GameMode;
import org.bukkit.World;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.scoreboard.DisplaySlot;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import io.papermc.paper.command.brigadier.argument.predicate.ItemStackPredicate;
import org.bukkit.inventory.ItemStack;
import io.papermc.paper.command.brigadier.argument.predicate.BlockInWorldPredicate;
import org.bukkit.block.BlockState;
import io.papermc.paper.command.brigadier.argument.resolvers.AngleResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.RotationResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnFinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnBlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import com.mojang.brigadier.arguments.ArgumentType;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface VanillaArgumentProvider
{
    public static final Optional<VanillaArgumentProvider> PROVIDER = ServiceLoader.load(VanillaArgumentProvider.class, VanillaArgumentProvider.class.getClassLoader()).findFirst();
    
    default VanillaArgumentProvider provider() {
        return VanillaArgumentProvider.PROVIDER.orElseThrow();
    }
    
    ArgumentType<EntitySelectorArgumentResolver> entity();
    
    ArgumentType<PlayerSelectorArgumentResolver> player();
    
    ArgumentType<EntitySelectorArgumentResolver> entities();
    
    ArgumentType<PlayerSelectorArgumentResolver> players();
    
    ArgumentType<PlayerProfileListResolver> playerProfiles();
    
    ArgumentType<BlockPositionResolver> blockPosition();
    
    ArgumentType<ColumnBlockPositionResolver> columnBlockPosition();
    
    ArgumentType<FinePositionResolver> finePosition(final boolean p0);
    
    ArgumentType<ColumnFinePositionResolver> columnFinePosition(final boolean p0);
    
    ArgumentType<RotationResolver> rotation();
    
    ArgumentType<AngleResolver> angle();
    
    ArgumentType<AxisSet> axes();
    
    ArgumentType<BlockState> blockState();
    
    ArgumentType<BlockInWorldPredicate> blockInWorldPredicate();
    
    ArgumentType<ItemStack> itemStack();
    
    ArgumentType<ItemStackPredicate> itemStackPredicate();
    
    ArgumentType<NamedTextColor> namedColor();
    
    ArgumentType<TextColor> hexColor();
    
    ArgumentType<Component> component();
    
    ArgumentType<Style> style();
    
    ArgumentType<SignedMessageResolver> signedMessage();
    
    ArgumentType<DisplaySlot> scoreboardDisplaySlot();
    
    ArgumentType<NamespacedKey> namespacedKey();
    
    ArgumentType<Key> key();
    
    ArgumentType<IntegerRangeProvider> integerRange();
    
    ArgumentType<DoubleRangeProvider> doubleRange();
    
    ArgumentType<World> world();
    
    ArgumentType<GameMode> gameMode();
    
    ArgumentType<HeightMap> heightMap();
    
    ArgumentType<UUID> uuid();
    
    ArgumentType<Criteria> objectiveCriteria();
    
    ArgumentType<LookAnchor> entityAnchor();
    
    ArgumentType<Integer> time(final int p0);
    
    ArgumentType<Mirror> templateMirror();
    
    ArgumentType<StructureRotation> templateRotation();
    
     <T> ArgumentType<TypedKey<T>> resourceKey(final RegistryKey<T> p0);
    
     <T> ArgumentType<T> resource(final RegistryKey<T> p0);
}
