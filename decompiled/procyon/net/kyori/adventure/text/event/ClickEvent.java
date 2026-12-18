// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.event;

import net.kyori.adventure.util.Index;
import net.kyori.adventure.key.Keyed;
import net.kyori.adventure.internal.Internals;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.builder.AbstractBuilder;
import java.util.function.Consumer;
import net.kyori.adventure.audience.Audience;
import java.util.Objects;
import java.net.URL;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.examination.Examinable;

public final class ClickEvent implements Examinable, StyleBuilderApplicable
{
    private final Action action;
    private final Payload payload;
    
    @NotNull
    public static ClickEvent openUrl(@NotNull final String url) {
        return new ClickEvent(Action.OPEN_URL, Payload.string(url));
    }
    
    @NotNull
    public static ClickEvent openUrl(@NotNull final URL url) {
        return openUrl(url.toExternalForm());
    }
    
    @NotNull
    public static ClickEvent openFile(@NotNull final String file) {
        return new ClickEvent(Action.OPEN_FILE, Payload.string(file));
    }
    
    @NotNull
    public static ClickEvent runCommand(@NotNull final String command) {
        return new ClickEvent(Action.RUN_COMMAND, Payload.string(command));
    }
    
    @NotNull
    public static ClickEvent suggestCommand(@NotNull final String command) {
        return new ClickEvent(Action.SUGGEST_COMMAND, Payload.string(command));
    }
    
    @Deprecated
    @NotNull
    public static ClickEvent changePage(@NotNull final String page) {
        Objects.requireNonNull(page, "page");
        return new ClickEvent(Action.CHANGE_PAGE, Payload.integer(Integer.parseInt(page)));
    }
    
    @NotNull
    public static ClickEvent changePage(final int page) {
        return new ClickEvent(Action.CHANGE_PAGE, Payload.integer(page));
    }
    
    @NotNull
    public static ClickEvent copyToClipboard(@NotNull final String text) {
        return new ClickEvent(Action.COPY_TO_CLIPBOARD, Payload.string(text));
    }
    
    @NotNull
    public static ClickEvent callback(@NotNull final ClickCallback<Audience> function) {
        return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), ClickCallbackOptionsImpl.DEFAULT);
    }
    
    @NotNull
    public static ClickEvent callback(@NotNull final ClickCallback<Audience> function, final ClickCallback.Options options) {
        return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), (ClickCallback.Options)Objects.requireNonNull(options, "options"));
    }
    
    @NotNull
    public static ClickEvent callback(@NotNull final ClickCallback<Audience> function, @NotNull final Consumer<ClickCallback.Options.Builder> optionsBuilder) {
        return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), (ClickCallback.Options)AbstractBuilder.configureAndBuild(ClickCallback.Options.builder(), (Consumer<? super ClickCallback.Options.Builder>)Objects.requireNonNull((Consumer<? super B>)optionsBuilder, "optionsBuilder")));
    }
    
    @NotNull
    public static ClickEvent showDialog(@NotNull final DialogLike dialog) {
        Objects.requireNonNull(dialog, "dialog");
        return new ClickEvent(Action.SHOW_DIALOG, Payload.dialog(dialog));
    }
    
    @Deprecated
    @NotNull
    public static ClickEvent custom(@NotNull final Key key, @NotNull final String data) {
        return custom(key, BinaryTagHolder.binaryTagHolder(data));
    }
    
    @NotNull
    public static ClickEvent custom(@NotNull final Key key, @NotNull final BinaryTagHolder nbt) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(nbt, "nbt");
        return new ClickEvent(Action.CUSTOM, Payload.custom(key, nbt));
    }
    
    @Deprecated
    @NotNull
    public static ClickEvent clickEvent(@NotNull final Action action, @NotNull final String value) {
        if (action == Action.CHANGE_PAGE) {
            return changePage(value);
        }
        if (!action.payloadType().equals(Payload.Text.class)) {
            throw new IllegalArgumentException("Action " + action + " does not support string payloads");
        }
        return new ClickEvent(action, Payload.string(value));
    }
    
    @NotNull
    public static ClickEvent clickEvent(@NotNull final Action action, @NotNull final Payload payload) {
        return new ClickEvent(action, payload);
    }
    
    private ClickEvent(@NotNull final Action action, @NotNull final Payload payload) {
        if (!action.supports(payload)) {
            throw new IllegalArgumentException("Action " + action + " does not support payload " + payload);
        }
        this.action = Objects.requireNonNull(action, "action");
        this.payload = Objects.requireNonNull(payload, "payload");
    }
    
    @NotNull
    public Action action() {
        return this.action;
    }
    
    @Deprecated
    @NotNull
    public String value() {
        if (this.payload instanceof Payload.Text) {
            return ((Payload.Text)this.payload).value();
        }
        if (this.action == Action.CHANGE_PAGE) {
            return String.valueOf(((Payload.Int)this.payload).integer());
        }
        throw new IllegalStateException("Payload is not a string payload, is " + this.payload);
    }
    
    @NotNull
    public Payload payload() {
        return this.payload;
    }
    
    @Override
    public void styleApply(final Style.Builder style) {
        style.clickEvent(this);
    }
    
    @Override
    public boolean equals(@Nullable final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final ClickEvent that = (ClickEvent)other;
        return this.action == that.action && Objects.equals(this.payload, that.payload);
    }
    
    @Override
    public int hashCode() {
        int result = this.action.hashCode();
        result = 31 * result + this.payload.hashCode();
        return result;
    }
    
    @NotNull
    @Override
    public Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("action", (Object)this.action), ExaminableProperty.of("payload", (Object)this.payload) });
    }
    
    @Override
    public String toString() {
        return Internals.toString((Examinable)this);
    }
    
    public interface Payload extends Examinable
    {
        default Text string(@NotNull final String value) {
            Objects.requireNonNull(value, "value");
            return new PayloadImpl.TextImpl(value);
        }
        
        default Int integer(final int integer) {
            return (Int)new PayloadImpl.IntImpl(integer);
        }
        
        default Dialog dialog(@NotNull final DialogLike dialog) {
            Objects.requireNonNull(dialog, "dialog");
            return (Dialog)new PayloadImpl.DialogImpl(dialog);
        }
        
        @Deprecated
        default Custom custom(@NotNull final Key key, @NotNull final String data) {
            return custom(key, BinaryTagHolder.binaryTagHolder(data));
        }
        
        default Custom custom(@NotNull final Key key, @NotNull final BinaryTagHolder nbt) {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(nbt, "nbt");
            return (Custom)new PayloadImpl.CustomImpl(key, nbt);
        }
        
        public interface Text extends Payload
        {
            @NotNull
            String value();
        }
        
        public interface Custom extends Payload, Keyed
        {
            @Deprecated
            @NotNull
            String data();
            
            @NotNull
            BinaryTagHolder nbt();
        }
        
        public interface Dialog extends Payload
        {
            @NotNull
            DialogLike dialog();
        }
        
        public interface Int extends Payload
        {
            int integer();
        }
    }
    
    public enum Action
    {
        OPEN_URL("open_url", true, (Class<? extends Payload>)Payload.Text.class), 
        OPEN_FILE("open_file", false, (Class<? extends Payload>)Payload.Text.class), 
        RUN_COMMAND("run_command", true, (Class<? extends Payload>)Payload.Text.class), 
        SUGGEST_COMMAND("suggest_command", true, (Class<? extends Payload>)Payload.Text.class), 
        CHANGE_PAGE("change_page", true, (Class<? extends Payload>)Payload.Int.class), 
        COPY_TO_CLIPBOARD("copy_to_clipboard", true, (Class<? extends Payload>)Payload.Text.class), 
        SHOW_DIALOG("show_dialog", false, (Class<? extends Payload>)Payload.Dialog.class), 
        CUSTOM("custom", true, (Class<? extends Payload>)Payload.Custom.class);
        
        public static final Index<String, Action> NAMES;
        private final String name;
        private final boolean readable;
        private final Class<? extends Payload> payloadType;
        
        private Action(@NotNull final String name, final boolean readable, final Class<? extends Payload> payloadType) {
            this.name = name;
            this.readable = readable;
            this.payloadType = payloadType;
        }
        
        public boolean readable() {
            return this.readable;
        }
        
        public boolean supports(@NotNull final Payload payload) {
            Objects.requireNonNull(payload, "payload");
            return this.payloadType.isAssignableFrom(payload.getClass());
        }
        
        @NotNull
        public Class<? extends Payload> payloadType() {
            return this.payloadType;
        }
        
        @NotNull
        @Override
        public String toString() {
            return this.name;
        }
        
        static {
            NAMES = Index.create(Action.class, constant -> constant.name);
        }
    }
}
