/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import io.papermc.paper.command.brigadier.argument.AxisSet;
import io.papermc.paper.command.brigadier.argument.SignedMessageResolver;
import io.papermc.paper.command.brigadier.argument.predicate.BlockInWorldPredicate;
import io.papermc.paper.command.brigadier.argument.predicate.ItemStackPredicate;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;
import io.papermc.paper.command.brigadier.argument.resolvers.AngleResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnBlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnFinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.RotationResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.GameMode;
import org.bukkit.HeightMap;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface VanillaArgumentProvider {
    public static final Optional<VanillaArgumentProvider> PROVIDER = ServiceLoader.load(VanillaArgumentProvider.class, VanillaArgumentProvider.class.getClassLoader()).findFirst();

    public static VanillaArgumentProvider provider() {
        return PROVIDER.orElseThrow();
    }

    public ArgumentType<EntitySelectorArgumentResolver> entity();

    public ArgumentType<PlayerSelectorArgumentResolver> player();

    public ArgumentType<EntitySelectorArgumentResolver> entities();

    public ArgumentType<PlayerSelectorArgumentResolver> players();

    public ArgumentType<PlayerProfileListResolver> playerProfiles();

    public ArgumentType<BlockPositionResolver> blockPosition();

    public ArgumentType<ColumnBlockPositionResolver> columnBlockPosition();

    public ArgumentType<FinePositionResolver> finePosition(boolean var1);

    public ArgumentType<ColumnFinePositionResolver> columnFinePosition(boolean var1);

    public ArgumentType<RotationResolver> rotation();

    public ArgumentType<AngleResolver> angle();

    public ArgumentType<AxisSet> axes();

    public ArgumentType<BlockState> blockState();

    public ArgumentType<BlockInWorldPredicate> blockInWorldPredicate();

    public ArgumentType<ItemStack> itemStack();

    public ArgumentType<ItemStackPredicate> itemStackPredicate();

    public ArgumentType<NamedTextColor> namedColor();

    public ArgumentType<TextColor> hexColor();

    public ArgumentType<Component> component();

    public ArgumentType<Style> style();

    public ArgumentType<SignedMessageResolver> signedMessage();

    public ArgumentType<DisplaySlot> scoreboardDisplaySlot();

    public ArgumentType<NamespacedKey> namespacedKey();

    public ArgumentType<Key> key();

    public ArgumentType<IntegerRangeProvider> integerRange();

    public ArgumentType<DoubleRangeProvider> doubleRange();

    public ArgumentType<World> world();

    public ArgumentType<GameMode> gameMode();

    public ArgumentType<HeightMap> heightMap();

    public ArgumentType<UUID> uuid();

    public ArgumentType<Criteria> objectiveCriteria();

    public ArgumentType<LookAnchor> entityAnchor();

    public ArgumentType<Integer> time(int var1);

    public ArgumentType<Mirror> templateMirror();

    public ArgumentType<StructureRotation> templateRotation();

    public <T> ArgumentType<TypedKey<T>> resourceKey(RegistryKey<T> var1);

    public <T> ArgumentType<T> resource(RegistryKey<T> var1);
}

