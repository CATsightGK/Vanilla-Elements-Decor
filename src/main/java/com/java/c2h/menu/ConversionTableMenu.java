package com.java.c2h.menu;

import com.java.c2h.ConversionLogic;
import com.java.c2h.blockentity.ConversionTableBlockEntity;
import com.java.c2h.init.VsDecoModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import static com.java.c2h.ConversionLogic.BLUEPRINT_SLOT;
import static com.java.c2h.ConversionLogic.INPUT_SLOT;
import static com.java.c2h.ConversionLogic.OUTPUT_SLOT;
import static com.java.c2h.ConversionLogic.SLOT_COUNT;

public class ConversionTableMenu extends AbstractContainerMenu {
    public static final int INPUT_X = 30;
    public static final int OUTPUT_X = 130;
    public static final int MATERIAL_Y = 28;
    public static final int BLUEPRINT_X = 80;
    public static final int BLUEPRINT_Y = 10;

    private final Container container;
    private final ConversionTableBlockEntity blockEntity;
    private boolean active;

    public ConversionTableMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, findContainer(inventory.player.level(), data.readBlockPos()));
    }

    public ConversionTableMenu(int id, Inventory inventory, ConversionTableBlockEntity blockEntity) {
        this(id, inventory, (Container) blockEntity);
    }

    private ConversionTableMenu(int id, Inventory inventory, Container container) {
        super(VsDecoModMenus.CONVERSION_TABLE.get(), id);
        this.container = container;
        this.blockEntity = container instanceof ConversionTableBlockEntity table ? table : null;
        checkContainerSize(container, SLOT_COUNT);
        addSlot(new InputSlot(container, INPUT_SLOT, INPUT_X, MATERIAL_Y));
        addSlot(new OutputSlot(container, OUTPUT_SLOT, OUTPUT_X, MATERIAL_Y));
        addSlot(new BlueprintSlot(container, BLUEPRINT_SLOT, BLUEPRINT_X, BLUEPRINT_Y));
        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
        addDataSlot(new DataSlot() {
            @Override public int get() {
                return blockEntity != null && blockEntity.getLevel() != null && !blockEntity.getLevel().isClientSide
                        ? (blockEntity.isActive() ? 1 : 0) : (active ? 1 : 0);
            }
            @Override public void set(int value) { active = value != 0; }
        });
    }

    private static Container findContainer(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ConversionTableBlockEntity table) {
            return table;
        }
        return new SimpleContainer(SLOT_COUNT);
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 9 + column * 18, 85 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 9 + column * 18, 143));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (blockEntity == null) {
            return false;
        }
        if (buttonId != 0) {
            return false;
        }
        blockEntity.playButtonSound();
        return blockEntity.toggleActive();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack source = slot.getItem();
        result = source.copy();
        if (index < SLOT_COUNT) {
            if (!moveItemStackTo(source, SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            int destination = ConversionLogic.isBlueprint(source) ? BLUEPRINT_SLOT : INPUT_SLOT;
            if (!moveItemStackTo(source, destination, destination + 1, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private static class InputSlot extends Slot {
        public InputSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return ConversionLogic.isConvertible(stack);
        }
    }

    private static class BlueprintSlot extends Slot {
        public BlueprintSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return ConversionLogic.isBlueprint(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    private static class OutputSlot extends Slot {
        public OutputSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
