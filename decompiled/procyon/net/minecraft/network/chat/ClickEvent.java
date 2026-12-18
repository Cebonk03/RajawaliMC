// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.server.dialog.Dialog;
import net.minecraft.core.Holder;
import java.net.URI;
import java.nio.file.Path;
import java.io.File;
import java.util.function.BiFunction;
import net.minecraft.nbt.Tag;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import net.minecraft.util.StringRepresentable;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface ClickEvent
{
    public static final Codec<ClickEvent> CODEC = Action.CODEC.dispatch("action", (Function<? super ClickEvent, ? extends Action>)ClickEvent::action, action -> action.codec);
    
    Action action();
    
    public enum Action implements StringRepresentable
    {
        OPEN_URL("open_url", true, (MapCodec<? extends ClickEvent>)OpenUrl.CODEC), 
        OPEN_FILE("open_file", false, (MapCodec<? extends ClickEvent>)OpenFile.CODEC), 
        RUN_COMMAND("run_command", true, (MapCodec<? extends ClickEvent>)RunCommand.CODEC), 
        SUGGEST_COMMAND("suggest_command", true, (MapCodec<? extends ClickEvent>)SuggestCommand.CODEC), 
        SHOW_DIALOG("show_dialog", true, (MapCodec<? extends ClickEvent>)ShowDialog.CODEC), 
        CHANGE_PAGE("change_page", true, (MapCodec<? extends ClickEvent>)ChangePage.CODEC), 
        COPY_TO_CLIPBOARD("copy_to_clipboard", true, (MapCodec<? extends ClickEvent>)CopyToClipboard.CODEC), 
        CUSTOM("custom", true, (MapCodec<? extends ClickEvent>)Custom.CODEC);
        
        public static final Codec<Action> UNSAFE_CODEC;
        public static final Codec<Action> CODEC;
        private final boolean allowFromServer;
        private final String name;
        final MapCodec<? extends ClickEvent> codec;
        
        private Action(final String name, final boolean allowFromServer, final MapCodec<? extends ClickEvent> codec) {
            this.name = name;
            this.allowFromServer = allowFromServer;
            this.codec = codec;
        }
        
        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public MapCodec<? extends ClickEvent> valueCodec() {
            return this.codec;
        }
        
        public static DataResult<Action> filterForSerialization(final Action action) {
            return action.isAllowedFromServer() ? DataResult.success(action, Lifecycle.stable()) : DataResult.error(() -> "Click event type not allowed: " + String.valueOf(action));
        }
        
        static {
            UNSAFE_CODEC = StringRepresentable.fromEnum(Action::values);
            CODEC = Action.UNSAFE_CODEC.validate(Action::filterForSerialization);
        }
    }
    
    record ChangePage(int page) implements ClickEvent {
        public static final MapCodec<ChangePage> CODEC;
        
        @Override
        public Action action() {
            return Action.CHANGE_PAGE;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("page").forGetter(ChangePage::page)).apply(instance, ChangePage::new));
        }
    }
    
    record CopyToClipboard(String value) implements ClickEvent {
        public static final MapCodec<CopyToClipboard> CODEC;
        
        @Override
        public Action action() {
            return Action.COPY_TO_CLIPBOARD;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("value").forGetter(CopyToClipboard::value)).apply(instance, CopyToClipboard::new));
        }
    }
    
    record Custom(Identifier id, Optional<Tag> payload) implements ClickEvent {
        public static final MapCodec<Custom> CODEC;
        
        @Override
        public Action action() {
            return Action.CUSTOM;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(Custom::id), ExtraCodecs.NBT.optionalFieldOf("payload").forGetter(Custom::payload)).apply(instance, Custom::new));
        }
    }
    
    record OpenFile(String path) implements ClickEvent {
        public static final MapCodec<OpenFile> CODEC;
        
        public OpenFile(final File file) {
            this(file.toString());
        }
        
        public OpenFile(final Path file) {
            this(file.toFile());
        }
        
        public File file() {
            return new File(this.path);
        }
        
        @Override
        public Action action() {
            return Action.OPEN_FILE;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("path").forGetter(OpenFile::path)).apply(instance, OpenFile::new));
        }
    }
    
    record OpenUrl(URI uri) implements ClickEvent {
        public static final MapCodec<OpenUrl> CODEC;
        
        @Override
        public Action action() {
            return Action.OPEN_URL;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.UNTRUSTED_URI.fieldOf("url").forGetter(OpenUrl::uri)).apply(instance, OpenUrl::new));
        }
    }
    
    record RunCommand(String command) implements ClickEvent {
        public static final MapCodec<RunCommand> CODEC;
        
        @Override
        public Action action() {
            return Action.RUN_COMMAND;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(RunCommand::command)).apply(instance, RunCommand::new));
        }
    }
    
    record ShowDialog(Holder<Dialog> dialog) implements ClickEvent {
        public static final MapCodec<ShowDialog> CODEC;
        
        @Override
        public Action action() {
            return Action.SHOW_DIALOG;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Dialog.CODEC.fieldOf("dialog").forGetter(ShowDialog::dialog)).apply(instance, ShowDialog::new));
        }
    }
    
    record SuggestCommand(String command) implements ClickEvent {
        public static final MapCodec<SuggestCommand> CODEC;
        
        @Override
        public Action action() {
            return Action.SUGGEST_COMMAND;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(SuggestCommand::command)).apply(instance, SuggestCommand::new));
        }
    }
}
