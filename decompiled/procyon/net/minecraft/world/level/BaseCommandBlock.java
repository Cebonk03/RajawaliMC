// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.Locale;
import java.time.temporal.TemporalAccessor;
import java.time.ZonedDateTime;
import org.spigotmc.AsyncCatcher;
import net.minecraft.world.level.gamerules.GameRules;
import io.papermc.paper.annotation.DoNotUse;
import java.time.format.DateTimeFormatter;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import org.bukkit.event.server.ServerCommandEvent;
import net.minecraft.commands.Commands;
import java.util.Objects;
import net.minecraft.commands.CommandSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public abstract class BaseCommandBlock
{
    private static final Component DEFAULT_NAME;
    private static final int NO_LAST_EXECUTION = -1;
    private long lastExecution;
    private boolean updateLastExecution;
    private int successCount;
    private boolean trackOutput;
    Component lastOutput;
    private String command;
    private Component customName;
    
    public BaseCommandBlock() {
        this.lastExecution = -1L;
        this.updateLastExecution = true;
        this.trackOutput = true;
        this.command = "";
    }
    
    protected abstract CommandSender getBukkitSender(final CommandSourceStack p0);
    
    public abstract ServerLevel getLevel();
    
    public int getSuccessCount() {
        return this.successCount;
    }
    
    public void setSuccessCount(final int successCount) {
        this.successCount = successCount;
    }
    
    public Component getLastOutput() {
        return (this.lastOutput == null) ? CommonComponents.EMPTY : this.lastOutput;
    }
    
    public void save(final ValueOutput output) {
        output.putString("Command", this.command);
        output.putInt("SuccessCount", this.successCount);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.customName);
        output.putBoolean("TrackOutput", this.trackOutput);
        if (this.trackOutput) {
            output.storeNullable("LastOutput", ComponentSerialization.CODEC, this.lastOutput);
        }
        output.putBoolean("UpdateLastExecution", this.updateLastExecution);
        if (this.updateLastExecution && this.lastExecution != -1L) {
            output.putLong("LastExecution", this.lastExecution);
        }
    }
    
    public void load(final ValueInput input) {
        this.command = input.getStringOr("Command", "");
        this.successCount = input.getIntOr("SuccessCount", 0);
        this.setCustomName(BlockEntity.parseCustomNameSafe(input, "CustomName"));
        this.trackOutput = input.getBooleanOr("TrackOutput", true);
        if (this.trackOutput) {
            this.lastOutput = BlockEntity.parseCustomNameSafe(input, "LastOutput");
        }
        else {
            this.lastOutput = null;
        }
        this.updateLastExecution = input.getBooleanOr("UpdateLastExecution", true);
        if (this.updateLastExecution) {
            this.lastExecution = input.getLongOr("LastExecution", -1L);
        }
        else {
            this.lastExecution = -1L;
        }
    }
    
    public void setCommand(final String command) {
        this.command = command;
        this.successCount = 0;
    }
    
    public String getCommand() {
        return this.command;
    }
    
    public boolean performCommand(final ServerLevel level) {
        if (level.getGameTime() == this.lastExecution) {
            return false;
        }
        if ("Searge".equalsIgnoreCase(this.command)) {
            this.lastOutput = Component.literal("#itzlipofutzli");
            this.successCount = 1;
            return true;
        }
        this.successCount = 0;
        if (level.isCommandBlockEnabled() && !StringUtil.isNullOrEmpty(this.command)) {
            try {
                this.lastOutput = null;
                try (final CloseableCommandBlockSource closeableCommandBlockSource = this.createSource(level)) {
                    final CommandSource commandSource = Objects.requireNonNullElse(closeableCommandBlockSource, CommandSource.NULL);
                    final CommandSourceStack commandSourceStack = this.createCommandSourceStack(level, commandSource).withCallback((success, result) -> {
                        if (success) {
                            ++this.successCount;
                        }
                        return;
                    });
                    final ServerCommandEvent event = new ServerCommandEvent(commandSourceStack.getBukkitSender(), Commands.trimOptionalPrefix(this.command));
                    if (!event.callEvent()) {
                        final boolean b = true;
                        if (closeableCommandBlockSource != null) {
                            closeableCommandBlockSource.close();
                        }
                        return b;
                    }
                    level.getServer().getCommands().performPrefixedCommand(commandSourceStack, event.getCommand());
                }
            }
            catch (final Throwable var7) {
                final CrashReport crashReport = CrashReport.forThrowable(var7, "Executing command block");
                final CrashReportCategory crashReportCategory = crashReport.addCategory("Command to be executed");
                crashReportCategory.setDetail("Command", this::getCommand);
                crashReportCategory.setDetail("Name", () -> this.getName().getString());
                throw new ReportedException(crashReport);
            }
        }
        if (this.updateLastExecution) {
            this.lastExecution = level.getGameTime();
        }
        else {
            this.lastExecution = -1L;
        }
        return true;
    }
    
    public CloseableCommandBlockSource createSource(final ServerLevel level) {
        return new CloseableCommandBlockSource(level, this.trackOutput);
    }
    
    public Component getName() {
        return (this.customName != null) ? this.customName : BaseCommandBlock.DEFAULT_NAME;
    }
    
    public Component getCustomName() {
        return this.customName;
    }
    
    public void setCustomName(final Component customName) {
        this.customName = customName;
    }
    
    public abstract void onUpdated(final ServerLevel p0);
    
    public void setLastOutput(final Component lastOutputMessage) {
        this.lastOutput = lastOutputMessage;
    }
    
    public void setTrackOutput(final boolean shouldTrackOutput) {
        this.trackOutput = shouldTrackOutput;
    }
    
    public boolean isTrackOutput() {
        return this.trackOutput;
    }
    
    public abstract CommandSourceStack createCommandSourceStack(final ServerLevel p0, final CommandSource p1);
    
    public abstract boolean isValid();
    
    static {
        DEFAULT_NAME = Component.literal("@");
    }
    
    public class CloseableCommandBlockSource implements CommandSource, AutoCloseable
    {
        private final ServerLevel level;
        private static final DateTimeFormatter TIME_FORMAT;
        private boolean closed;
        private final boolean trackOutput;
        
        public CloseableCommandBlockSource(final ServerLevel level, final boolean trackOutput) {
            this.level = level;
            this.trackOutput = trackOutput;
        }
        
        @DoNotUse
        @Deprecated
        public CloseableCommandBlockSource(final BaseCommandBlock this$0, final ServerLevel level) {
            this(this$0, level, true);
        }
        
        @Override
        public boolean acceptsSuccess() {
            return !this.closed && this.level.getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK);
        }
        
        @Override
        public boolean acceptsFailure() {
            return this.trackOutput && !this.closed;
        }
        
        @Override
        public boolean shouldInformAdmins() {
            return !this.closed && this.level.getGameRules().get(GameRules.COMMAND_BLOCK_OUTPUT);
        }
        
        @Override
        public void sendSystemMessage(final Component message) {
            if (this.trackOutput && !this.closed) {
                AsyncCatcher.catchOp("sendSystemMessage to a command block");
                BaseCommandBlock.this.lastOutput = Component.literal("[" + CloseableCommandBlockSource.TIME_FORMAT.format(ZonedDateTime.now()) + "] ").append(message);
                BaseCommandBlock.this.onUpdated(this.level);
            }
        }
        
        @Override
        public void close() throws Exception {
            this.closed = true;
        }
        
        @Override
        public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
            return BaseCommandBlock.this.getBukkitSender(wrapper);
        }
        
        static {
            TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
        }
    }
}
