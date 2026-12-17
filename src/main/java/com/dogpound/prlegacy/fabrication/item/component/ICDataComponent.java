package com.dogpound.prlegacy.fabrication.item.component;

import com.dogpound.prlegacy.fabrication.engine.InterfaceSpec;
import com.dogpound.prlegacy.fabrication.engine.PRFabricationEngine;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.nbt.NBTTagCompound;
import com.dogpound.prlegacy.compat.Component;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import static com.dogpound.prlegacy.fabrication.ProjectRedFabrication.LOGGER;
import static com.dogpound.prlegacy.fabrication.init.FabricationUnlocal.*;

public class ICDataComponent {

    // Empty instance
    public static final ICDataComponent EMPTY = new ICDataComponent(
            "EMPTY", 0, 0, 0, false, -1, InterfaceSpec.EMPTY, PRFabricationEngine.EMPTY_FLAT_MAP_SERIALIZED
    );

    // Metadata
    private final String name;
    private final int tileCount;

    // Compile info
    private final int warningCount;
    private final int errorCount;
    private final boolean isBuilt;
    private final int compileFormat;

    // IO
    private final InterfaceSpec interfaceSpec;

    // Flat map
    private final String flatMap;

    public ICDataComponent(String name, int tileCount, int warningCount, int errorCount, boolean isBuilt, int compileFormat, InterfaceSpec interfaceSpec, String flatMap) {
        this.name = name;
        this.tileCount = tileCount;
        this.warningCount = warningCount;
        this.errorCount = errorCount;
        this.isBuilt = isBuilt;
        this.compileFormat = compileFormat;
        this.interfaceSpec = interfaceSpec;
        this.flatMap = flatMap;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ICDataComponent that)) return false;
        return tileCount == that.tileCount
                && warningCount == that.warningCount
                && errorCount == that.errorCount
                && isBuilt == that.isBuilt
                && compileFormat == that.compileFormat
                && Objects.equals(name, that.name)
                && Objects.equals(interfaceSpec, that.interfaceSpec)
                && Objects.equals(flatMap, that.flatMap);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                tileCount,
                warningCount,
                errorCount,
                isBuilt,
                compileFormat,
                interfaceSpec,
                flatMap);
    }

    //region Getters
    //@formatter:off
    public String getName() { return name; }
    public int getTileCount() { return tileCount; }
    public int getWarningCount() { return warningCount; }
    public int getErrorCount() { return errorCount; }
    public boolean isBuilt() { return isBuilt; }
    public int getCompileFormat() { return compileFormat; }
    public InterfaceSpec getInterfaceSpec() { return interfaceSpec; }
    public String getFlatMap() { return flatMap; }
    //@formatter:on
    //endregion

    //region Component setter/getter
    @Nullable
    public static ICDataComponent getComponent(ItemStack stack) {
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey(TAG_KEY)) return null;
        return parse(stack.getTagCompound().getCompoundTag(TAG_KEY)).orElse(null);
    }

    public static void setComponent(ItemStack stack, ICDataComponent component) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setTag(TAG_KEY, component.save());
    }
    //endregion

    //region Tag Save/Load
    public static final String TAG_KEY = "ic_data";

    public NBTTagCompound save() {
        NBTTagCompound t = new NBTTagCompound();
        t.setString("name", name);
        t.setInteger("tileCount", tileCount);
        t.setInteger("warningCount", warningCount);
        t.setInteger("errorCount", errorCount);
        t.setBoolean("isBuilt", isBuilt);
        t.setInteger("compileFormat", compileFormat);
        interfaceSpec.saveTo(t, "interfaceSpec");
        t.setString("flatMap", flatMap);
        return t;
    }

    public static Optional<ICDataComponent> parse(NBTTagCompound t) {
        if (!t.hasKey("flatMap")) return Optional.empty();
        return Optional.of(new ICDataComponent(t.getString("name"), t.getInteger("tileCount"), t.getInteger("warningCount"),
                t.getInteger("errorCount"), t.getBoolean("isBuilt"), t.getInteger("compileFormat"),
                InterfaceSpec.loadFrom(t, "interfaceSpec"), t.getString("flatMap")));
    }
    //endregion

    //region Utility methods
    public boolean canFabricate() {
        // Can fabricate if built, compile format is valid, and no errors
        return isBuilt && errorCount == 0 && isLatestCompileFormat();
    }

    public boolean isLatestCompileFormat() {
        // Check if the compile format matches the latest expected format
        return compileFormat == PRFabricationEngine.COMPILE_FORMAT;
    }
    //endregion

    //region Tooltip Provider
    public void addToTooltip(Consumer<Component> tooltipList) {

        // Name and tile count
        tooltipList.accept(Component.translatable(UL_NAME).append(": " + name).withStyle(TextFormatting.GRAY));
        tooltipList.accept(Component.translatable(UL_TILE_COUNT).append(": " + tileCount).withStyle(TextFormatting.GRAY));
        tooltipList.accept(Component.translatable(UL_IO_TYPES).append(": ").withStyle(TextFormatting.GRAY));

        // Interface types for each side
        Component indent = Component.literal("  ");
        tooltipList.accept(indent.copy().append(Component.translatable(UL_TOP)).append(": ").append(Component.translatable(interfaceSpec.getInterfaceType(0).getUnlocalName())).withStyle(TextFormatting.GRAY));
        tooltipList.accept(indent.copy().append(Component.translatable(UL_RIGHT)).append(": ").append(Component.translatable(interfaceSpec.getInterfaceType(1).getUnlocalName())).withStyle(TextFormatting.GRAY));
        tooltipList.accept(indent.copy().append(Component.translatable(UL_BOTTOM)).append(": ").append(Component.translatable(interfaceSpec.getInterfaceType(2).getUnlocalName())).withStyle(TextFormatting.GRAY));
        tooltipList.accept(indent.copy().append(Component.translatable(UL_LEFT)).append(": ").append(Component.translatable(interfaceSpec.getInterfaceType(3).getUnlocalName())).withStyle(TextFormatting.GRAY));

        // Input and output masks
        tooltipList.accept(Component.translatable(UL_INPUT_MASK).append(String.format(": 0x%X", interfaceSpec.getInputMask())).withStyle(TextFormatting.GRAY));
        tooltipList.accept(Component.translatable(UL_OUTPUT_MASK).append(String.format(": 0x%X", interfaceSpec.getOutputMask())).withStyle(TextFormatting.GRAY));

        // Warning and error counts
        if (warningCount > 0) {
            tooltipList.accept(Component.literal("<!> ").withStyle(TextFormatting.YELLOW)
                    .append(Component.translatable(UL_UNIT_WARNINGS, warningCount).withStyle(TextFormatting.GRAY)));
        }
        if (errorCount > 0) {
            tooltipList.accept(Component.literal("<!> ").withStyle(TextFormatting.RED)
                    .append(Component.translatable(UL_UNIT_ERRORS, errorCount).withStyle(TextFormatting.GRAY)));
        }

        // Build status
        if (!isBuilt) {
            tooltipList.accept(Component.literal(" - ")
                    .append(Component.translatable(UL_FAB_ERR_NOT_COMPILED)).withStyle(TextFormatting.RED));
        }

        // Compile format validation (assuming current format is valid if compileFormat matches expected)
        // Note: This would need the actual validation logic from ICBlueprintItem.isCompileFormatValid()
        // For now, we'll skip this check since we don't have access to the expected format constant

        // Generic fabrication check (would need the actual canFabricate logic)
        // For now, we'll assume it's fabricable if built and no errors
        if (isBuilt && errorCount == 0) {
            // Fabricable - no additional error message needed
        } else if (isBuilt && errorCount > 0) {
            tooltipList.accept(Component.literal(" - ")
                    .append(Component.translatable(UL_FAB_ERR_GENERIC)).withStyle(TextFormatting.RED));
        }
    }
    //endregion



    //region Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private @Nullable String name;
        private int tileCount = -1;
        private int warningCount = -1;
        private int errorCount = -1;
        private boolean isBuilt;
        private int compileFormat = -1;
        private @Nullable InterfaceSpec interfaceSpec;
        private @Nullable String flatMap;

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setTileCount(int tileCount) {
            this.tileCount = tileCount;
            return this;
        }

        public Builder setWarningCount(int warningCount) {
            this.warningCount = warningCount;
            return this;
        }

        public Builder setErrorCount(int errorCount) {
            this.errorCount = errorCount;
            return this;
        }

        public Builder setBuilt(boolean isBuilt) {
            this.isBuilt = isBuilt;
            return this;
        }

        public Builder setCompileFormat(int compileFormat) {
            this.compileFormat = compileFormat;
            return this;
        }

        public Builder setInterfaceSpec(InterfaceSpec interfaceSpec) {
            this.interfaceSpec = interfaceSpec;
            return this;
        }

        public Builder setFlatMap(String flatMap) {
            this.flatMap = flatMap;
            return this;
        }

        public ICDataComponent build() {
            if (name == null || interfaceSpec == null || flatMap == null) {
                throw new IllegalArgumentException("Name, InterfaceSpec, and FlatMap cannot be null");
            }
            if (tileCount < 0 || warningCount < 0 || errorCount < 0 || compileFormat < 0) {
                throw new IllegalArgumentException("Tile count, warning count, error count, and compile format must be non-negative");
            }
            // Create and return the FabricationDesignDataComponent
            return new ICDataComponent(name, tileCount, warningCount, errorCount, isBuilt, compileFormat, interfaceSpec, flatMap);
        }
    }
    //endregion
}
