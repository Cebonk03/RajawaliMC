// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import io.papermc.paper.advancement.PaperAdvancementDisplay;
import io.papermc.paper.advancement.AdvancementDisplay;
import net.minecraft.core.ClientAsset;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public class DisplayInfo
{
    public static final Codec<DisplayInfo> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayInfo> STREAM_CODEC;
    private final Component title;
    private final Component description;
    private final ItemStack icon;
    private final Optional<ClientAsset.ResourceTexture> background;
    private final AdvancementType type;
    private final boolean showToast;
    private final boolean announceChat;
    private final boolean hidden;
    private float x;
    private float y;
    public final AdvancementDisplay paper;
    
    public DisplayInfo(final ItemStack icon, final Component title, final Component description, final Optional<ClientAsset.ResourceTexture> background, final AdvancementType type, final boolean showToast, final boolean announceChat, final boolean hidden) {
        this.paper = new PaperAdvancementDisplay(this);
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.background = background;
        this.type = type;
        this.showToast = showToast;
        this.announceChat = announceChat;
        this.hidden = hidden;
    }
    
    public void setLocation(final float x, final float y) {
        this.x = x;
        this.y = y;
    }
    
    public Component getTitle() {
        return this.title;
    }
    
    public Component getDescription() {
        return this.description;
    }
    
    public ItemStack getIcon() {
        return this.icon;
    }
    
    public Optional<ClientAsset.ResourceTexture> getBackground() {
        return this.background;
    }
    
    public AdvancementType getType() {
        return this.type;
    }
    
    public float getX() {
        return this.x;
    }
    
    public float getY() {
        return this.y;
    }
    
    public boolean shouldShowToast() {
        return this.showToast;
    }
    
    public boolean shouldAnnounceChat() {
        return this.announceChat;
    }
    
    public boolean isHidden() {
        return this.hidden;
    }
    
    private void serializeToNetwork(final RegistryFriendlyByteBuf buffer) {
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.title);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.description);
        ItemStack.STREAM_CODEC.encode(buffer, this.icon);
        buffer.writeEnum(this.type);
        int i = 0;
        if (this.background.isPresent()) {
            i |= 0x1;
        }
        if (this.showToast) {
            i |= 0x2;
        }
        if (this.hidden) {
            i |= 0x4;
        }
        buffer.writeInt(i);
        final Optional<Object> map = this.background.map((Function<? super ClientAsset.ResourceTexture, ?>)ClientAsset::id);
        Objects.requireNonNull(buffer);
        map.ifPresent((Consumer<? super Object>)buffer::writeIdentifier);
        buffer.writeFloat(this.x);
        buffer.writeFloat(this.y);
    }
    
    private static DisplayInfo fromNetwork(final RegistryFriendlyByteBuf buffer) {
        final Component component = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
        final Component component2 = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
        final ItemStack itemStack = ItemStack.STREAM_CODEC.decode(buffer);
        final AdvancementType advancementType = buffer.readEnum(AdvancementType.class);
        final int _int = buffer.readInt();
        final Optional<ClientAsset.ResourceTexture> optional = ((_int & 0x1) != 0x0) ? Optional.of(new ClientAsset.ResourceTexture(buffer.readIdentifier())) : Optional.empty();
        final boolean flag = (_int & 0x2) != 0x0;
        final boolean flag2 = (_int & 0x4) != 0x0;
        final DisplayInfo displayInfo = new DisplayInfo(itemStack, component, component2, optional, advancementType, flag, false, flag2);
        displayInfo.setLocation(buffer.readFloat(), buffer.readFloat());
        return displayInfo;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ItemStack.STRICT_CODEC.fieldOf("icon").forGetter(DisplayInfo::getIcon), ComponentSerialization.CODEC.fieldOf("title").forGetter(DisplayInfo::getTitle), ComponentSerialization.CODEC.fieldOf("description").forGetter(DisplayInfo::getDescription), ClientAsset.ResourceTexture.CODEC.optionalFieldOf("background").forGetter(DisplayInfo::getBackground), AdvancementType.CODEC.optionalFieldOf("frame", AdvancementType.TASK).forGetter(DisplayInfo::getType), Codec.BOOL.optionalFieldOf("show_toast", true).forGetter(DisplayInfo::shouldShowToast), Codec.BOOL.optionalFieldOf("announce_to_chat", true).forGetter(DisplayInfo::shouldAnnounceChat), Codec.BOOL.optionalFieldOf("hidden", false).forGetter(DisplayInfo::isHidden)).apply(instance, DisplayInfo::new));
        STREAM_CODEC = StreamCodec.ofMember(DisplayInfo::serializeToNetwork, DisplayInfo::fromNetwork);
    }
}
