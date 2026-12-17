package com.dogpound.prlegacy.fabrication.item.component;

import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class BlueprintDataComponent {

    public static final String TAG_KEY = "blueprint";

    // Editor full compound tag
    private final NBTTagCompound editorTag;
    // Design data
    private final ICDataComponent designData;

    public BlueprintDataComponent(NBTTagCompound editorTag, ICDataComponent designData) {
        this.editorTag = editorTag;
        this.designData = designData;
    }

    public NBTTagCompound getEditorTag() { return editorTag.copy(); }

    public ICDataComponent getICData() { return designData; }

    @Nullable
    public static BlueprintDataComponent getComponent(ItemStack stack) {
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey(TAG_KEY)) return null;
        NBTTagCompound t = stack.getTagCompound().getCompoundTag(TAG_KEY);
        Optional<ICDataComponent> d = ICDataComponent.parse(t.getCompoundTag("designData"));
        return d.map(icData -> new BlueprintDataComponent(t.getCompoundTag("editorTag"), icData)).orElse(null);
    }

    public static void setComponent(ItemStack stack, BlueprintDataComponent component) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        NBTTagCompound t = new NBTTagCompound();
        t.setTag("editorTag", component.editorTag);
        t.setTag("designData", component.designData.save());
        stack.getTagCompound().setTag(TAG_KEY, t);
    }

    public static void removeComponent(ItemStack stack) {
        if (stack.hasTagCompound()) stack.getTagCompound().removeTag(TAG_KEY);
    }

    public void addToTooltip(Consumer<Component> tooltip) {
        designData.addToTooltip(tooltip);
    }
}
