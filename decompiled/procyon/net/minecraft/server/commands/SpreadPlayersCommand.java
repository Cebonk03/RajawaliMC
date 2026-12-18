// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import com.mojang.brigadier.Message;
import java.util.Map;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.util.Mth;
import com.google.common.collect.Maps;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.scores.Team;
import net.minecraft.world.entity.player.Player;
import com.google.common.collect.Sets;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import net.minecraft.world.phys.Vec2;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic4CommandExceptionType;

public class SpreadPlayersCommand
{
    private static final int MAX_ITERATION_COUNT = 10000;
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_TEAMS;
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_ENTITIES;
    private static final Dynamic2CommandExceptionType ERROR_INVALID_MAX_HEIGHT;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("spreadplayers").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("center", (ArgumentType<Object>)Vec2Argument.vec2()).then(Commands.argument("spreadDistance", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f)).then(Commands.argument("maxRange", (ArgumentType<Object>)FloatArgumentType.floatArg(1.0f)).then(Commands.argument("respectTeams", (ArgumentType<Object>)BoolArgumentType.bool()).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).executes(commandContext -> spreadPlayers(commandContext.getSource(), Vec2Argument.getVec2(commandContext, "center"), FloatArgumentType.getFloat(commandContext, "spreadDistance"), FloatArgumentType.getFloat(commandContext, "maxRange"), commandContext.getSource().getLevel().getMaxY() + 1, BoolArgumentType.getBool(commandContext, "respectTeams"), EntityArgument.getEntities(commandContext, "targets"))))).then(Commands.literal("under").then(Commands.argument("maxHeight", (ArgumentType<Object>)IntegerArgumentType.integer()).then(Commands.argument("respectTeams", (ArgumentType<Object>)BoolArgumentType.bool()).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).executes(context -> spreadPlayers(context.getSource(), Vec2Argument.getVec2(context, "center"), FloatArgumentType.getFloat(context, "spreadDistance"), FloatArgumentType.getFloat(context, "maxRange"), IntegerArgumentType.getInteger(context, "maxHeight"), BoolArgumentType.getBool(context, "respectTeams"), EntityArgument.getEntities(context, "targets")))))))))));
    }
    
    private static int spreadPlayers(final CommandSourceStack source, final Vec2 center, final float spreadDistance, final float maxRange, final int maxHeight, final boolean respectTeams, final Collection<? extends Entity> targets) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        final int minY = level.getMinY();
        if (maxHeight < minY) {
            throw SpreadPlayersCommand.ERROR_INVALID_MAX_HEIGHT.create(maxHeight, minY);
        }
        final RandomSource randomSource = RandomSource.create();
        final double d = center.x - maxRange;
        final double d2 = center.y - maxRange;
        final double d3 = center.x + maxRange;
        final double d4 = center.y + maxRange;
        final Position[] positions = createInitialPositions(randomSource, respectTeams ? getNumberOfTeams(targets) : targets.size(), d, d2, d3, d4);
        spreadPositions(center, spreadDistance, level, randomSource, d, d2, d3, d4, maxHeight, positions, respectTeams);
        final double d5 = setPlayerPositions(targets, level, positions, maxHeight, respectTeams);
        source.sendSuccess(() -> Component.translatable("commands.spreadplayers.success." + (respectTeams ? "teams" : "entities"), positions.length, center.x, center.y, String.format(Locale.ROOT, "%.2f", d4)), true);
        return positions.length;
    }
    
    private static int getNumberOfTeams(final Collection<? extends Entity> entities) {
        final Set<Team> set = (Set<Team>)Sets.newHashSet();
        for (final Entity entity : entities) {
            if (entity instanceof Player) {
                set.add(entity.getTeam());
            }
            else {
                set.add(null);
            }
        }
        return set.size();
    }
    
    private static void spreadPositions(final Vec2 center, final double spreadDistance, final ServerLevel level, final RandomSource random, final double minX, final double minZ, final double maxX, final double maxZ, final int maxHeight, final Position[] positions, final boolean respectTeams) throws CommandSyntaxException {
        boolean flag = true;
        double d = 3.4028234663852886E38;
        int i;
        for (i = 0; i < 10000 && flag; ++i) {
            flag = false;
            d = 3.4028234663852886E38;
            for (int i2 = 0; i2 < positions.length; ++i2) {
                final Position position = positions[i2];
                int i3 = 0;
                final Position position2 = new Position();
                for (int i4 = 0; i4 < positions.length; ++i4) {
                    if (i2 != i4) {
                        final Position position3 = positions[i4];
                        final double d2 = position.dist(position3);
                        d = Math.min(d2, d);
                        if (d2 < spreadDistance) {
                            ++i3;
                            position2.x += position3.x - position.x;
                            position2.z += position3.z - position.z;
                        }
                    }
                }
                if (i3 > 0) {
                    final Position position4 = position2;
                    position4.x /= i3;
                    final Position position5 = position2;
                    position5.z /= i3;
                    final double length = position2.getLength();
                    if (length > 0.0) {
                        position2.normalize();
                        position.moveAway(position2);
                    }
                    else {
                        position.randomize(random, minX, minZ, maxX, maxZ);
                    }
                    flag = true;
                }
                if (position.clamp(minX, minZ, maxX, maxZ)) {
                    flag = true;
                }
            }
            if (!flag) {
                for (final Position position2 : positions) {
                    if (!position2.isSafe(level, maxHeight)) {
                        position2.randomize(random, minX, minZ, maxX, maxZ);
                        flag = true;
                    }
                }
            }
        }
        if (d == 3.4028234663852886E38) {
            d = 0.0;
        }
        if (i < 10000) {
            return;
        }
        if (respectTeams) {
            throw SpreadPlayersCommand.ERROR_FAILED_TO_SPREAD_TEAMS.create(positions.length, center.x, center.y, String.format(Locale.ROOT, "%.2f", d));
        }
        throw SpreadPlayersCommand.ERROR_FAILED_TO_SPREAD_ENTITIES.create(positions.length, center.x, center.y, String.format(Locale.ROOT, "%.2f", d));
    }
    
    private static double setPlayerPositions(final Collection<? extends Entity> targets, final ServerLevel level, final Position[] positions, final int maxHeight, final boolean respectTeams) {
        double d = 0.0;
        int i = 0;
        final Map<Team, Position> map = (Map<Team, Position>)Maps.newHashMap();
        for (final Entity entity : targets) {
            Position position;
            if (respectTeams) {
                final Team team = (entity instanceof Player) ? entity.getTeam() : null;
                if (!map.containsKey(team)) {
                    map.put(team, positions[i++]);
                }
                position = map.get(team);
            }
            else {
                position = positions[i++];
            }
            entity.teleportTo(level, Mth.floor(position.x) + 0.5, position.getSpawnY(level, maxHeight), Mth.floor(position.z) + 0.5, Set.of(), entity.getYRot(), entity.getXRot(), true, PlayerTeleportEvent.TeleportCause.COMMAND);
            double d2 = Double.MAX_VALUE;
            for (final Position position2 : positions) {
                if (position != position2) {
                    final double d3 = position.dist(position2);
                    d2 = Math.min(d3, d2);
                }
            }
            d += d2;
        }
        return (targets.size() < 2) ? 0.0 : (d / targets.size());
    }
    
    private static Position[] createInitialPositions(final RandomSource random, final int count, final double minX, final double minZ, final double maxX, final double maxZ) {
        final Position[] positions = new Position[count];
        for (int i = 0; i < positions.length; ++i) {
            final Position position = new Position();
            position.randomize(random, minX, minZ, maxX, maxZ);
            positions[i] = position;
        }
        return positions;
    }
    
    static {
        ERROR_FAILED_TO_SPREAD_TEAMS = new Dynamic4CommandExceptionType((teamCount, x, z, suggestedSpread) -> Component.translatableEscape("commands.spreadplayers.failed.teams", teamCount, x, z, suggestedSpread));
        ERROR_FAILED_TO_SPREAD_ENTITIES = new Dynamic4CommandExceptionType((entityCount, x, z, suggestedSpread) -> Component.translatableEscape("commands.spreadplayers.failed.entities", entityCount, x, z, suggestedSpread));
        ERROR_INVALID_MAX_HEIGHT = new Dynamic2CommandExceptionType((maxHeight, worldMin) -> Component.translatableEscape("commands.spreadplayers.failed.invalid.height", maxHeight, worldMin));
    }
    
    static class Position
    {
        double x;
        double z;
        
        double dist(final Position other) {
            final double d = this.x - other.x;
            final double d2 = this.z - other.z;
            return Math.sqrt(d * d + d2 * d2);
        }
        
        void normalize() {
            final double length = this.getLength();
            this.x /= length;
            this.z /= length;
        }
        
        double getLength() {
            return Math.sqrt(this.x * this.x + this.z * this.z);
        }
        
        public void moveAway(final Position other) {
            this.x -= other.x;
            this.z -= other.z;
        }
        
        public boolean clamp(final double minX, final double minZ, final double maxX, final double maxZ) {
            boolean flag = false;
            if (this.x < minX) {
                this.x = minX;
                flag = true;
            }
            else if (this.x > maxX) {
                this.x = maxX;
                flag = true;
            }
            if (this.z < minZ) {
                this.z = minZ;
                flag = true;
            }
            else if (this.z > maxZ) {
                this.z = maxZ;
                flag = true;
            }
            return flag;
        }
        
        public int getSpawnY(final BlockGetter level, final int y) {
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(this.x, y + 1, this.z);
            boolean isAir = level.getBlockState(mutableBlockPos).isAir();
            mutableBlockPos.move(Direction.DOWN);
            boolean isAir2 = level.getBlockState(mutableBlockPos).isAir();
            while (mutableBlockPos.getY() > level.getMinY()) {
                mutableBlockPos.move(Direction.DOWN);
                final boolean isAir3 = level.getBlockState(mutableBlockPos).isAir();
                if (!isAir3 && isAir2 && isAir) {
                    return mutableBlockPos.getY() + 1;
                }
                isAir = isAir2;
                isAir2 = isAir3;
            }
            return y + 1;
        }
        
        public boolean isSafe(final BlockGetter level, final int y) {
            final BlockPos blockPos = BlockPos.containing(this.x, this.getSpawnY(level, y) - 1, this.z);
            final BlockState blockState = level.getBlockState(blockPos);
            return blockPos.getY() < y && !blockState.liquid() && !blockState.is(BlockTags.FIRE);
        }
        
        public void randomize(final RandomSource random, final double minX, final double minZ, final double maxX, final double maxZ) {
            this.x = Mth.nextDouble(random, minX, maxX);
            this.z = Mth.nextDouble(random, minZ, maxZ);
        }
    }
}
