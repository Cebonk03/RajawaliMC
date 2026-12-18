// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.registry.set.RegistryValueSetBuilderImpl;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistryValueSetBuilder;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.Dialog;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.data.dialog.type.DialogType;

public class PaperDialogRegistryEntry implements DialogRegistryEntry
{
    protected DialogBase dialogBase;
    protected DialogType dialogType;
    protected final Conversions conversions;
    
    public PaperDialogRegistryEntry(final Conversions conversions, final Dialog internal) {
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        final CommonDialogData common = internal.common();
        this.dialogBase = conversions.convert(common, PaperDialogCodecs.DIALOG_BASE_CODEC, CommonDialogData.MAP_CODEC.codec());
        this.dialogType = PaperDialogs.extractType(internal, conversions);
    }
    
    @Override
    public DialogBase base() {
        return Checks.asConfigured(this.dialogBase, "dialogBase");
    }
    
    @Override
    public DialogType type() {
        return Checks.asConfigured(this.dialogType, "dialogType");
    }
    
    public static final class PaperBuilder extends PaperDialogRegistryEntry implements Builder, PaperRegistryBuilder<Dialog, io.papermc.paper.dialog.Dialog>
    {
        public PaperBuilder(final Conversions conversions, final Dialog internal) {
            super(conversions, internal);
        }
        
        @Override
        public RegistryValueSetBuilder<io.papermc.paper.dialog.Dialog, Builder> registryValueSet() {
            return new RegistryValueSetBuilderImpl<Object, io.papermc.paper.dialog.Dialog, Builder>(RegistryKey.DIALOG, super.conversions);
        }
        
        @Override
        public Builder base(final DialogBase dialogBase) {
            super.dialogBase = Checks.asArgument(dialogBase, "dialogBase");
            return this;
        }
        
        @Override
        public Builder type(final DialogType dialogType) {
            super.dialogType = Checks.asArgument(dialogType, "dialogType");
            return this;
        }
        
        @Override
        public Dialog build() {
            return PaperDialogs.constructDialog(this.base(), this.type(), super.conversions);
        }
    }
}
