package com.java.c2h.blockentity;

import com.java.c2h.ConversionLogic;
import com.java.c2h.ConversionLogic.Recipe;
import com.java.c2h.init.VsDecoModBlockEntities;
import com.java.c2h.menu.ConversionTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import static com.java.c2h.ConversionLogic.BLUEPRINT_SLOT;
import static com.java.c2h.ConversionLogic.INPUT_SLOT;
import static com.java.c2h.ConversionLogic.OUTPUT_SLOT;
import static com.java.c2h.ConversionLogic.SLOT_COUNT;

public class ConversionTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private ItemStack reverseItem = ItemStack.EMPTY;
    private boolean active;
    private int activeTicks;
    private Recipe activeRecipe;
    private final LazyOptional<IItemHandler> itemHandler = LazyOptional.of(this::createItemHandler);

    public ConversionTableBlockEntity(BlockPos pos, BlockState state) {
        super(VsDecoModBlockEntities.CONVERSION_TABLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConversionTableBlockEntity table) {
        if (table.active) {
            table.tickConversion();
        }
    }

    private void tickConversion() {
        Recipe recipe = findRecipe();
        ItemStack result = availableResult(recipe);
        if (result.isEmpty()) {
            stopConversion();
            setChanged();
            return;
        }
        if (activeRecipe != recipe) {
            activeRecipe = recipe;
            activeTicks = 0;
        }
        if (++activeTicks < recipe.ticks()) {
            return;
        }
        activeTicks = 0;
        ItemStack input = getInputStack();
        if (recipe.remembersPlanks()) {
            reverseItem = input.copyWithCount(1);
        }
        input.shrink(1);
        ItemStack output = getOutputStack();
        if (output.isEmpty()) {
            items.set(OUTPUT_SLOT, result);
        } else {
            output.grow(result.getCount());
        }
        if (input.isEmpty() || availableResult(recipe).isEmpty()) {
            stopConversion();
        }
        playConversionSound();
        setChanged();
    }

    public boolean isActive() {
        return active;
    }

    public boolean toggleActive() {
        if (active) {
            stopConversion();
        } else {
            Recipe recipe = findRecipe();
            if (availableResult(recipe).isEmpty()) {
                return false;
            }
            activeRecipe = recipe;
            active = true;
        }
        setChanged();
        return true;
    }

    private void stopConversion() {
        active = false;
        activeTicks = 0;
        activeRecipe = null;
    }

    private Recipe findRecipe() {
        return ConversionLogic.findRecipe(getInputStack(), getItem(BLUEPRINT_SLOT));
    }

    private ItemStack availableResult(Recipe recipe) {
        if (recipe == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = recipe.result(reverseItem);
        ItemStack output = getOutputStack();
        return (output.isEmpty() || ItemStack.isSameItemSameTags(output, result))
                && output.getCount() + result.getCount() <= slotLimit(OUTPUT_SLOT, result)
                ? result : ItemStack.EMPTY;
    }

    public ItemStack getInputStack() {
        return getItem(INPUT_SLOT);
    }

    public ItemStack getOutputStack() {
        return getItem(OUTPUT_SLOT);
    }

    public void playButtonSound() {
        if (level != null) {
            level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 1.0F);
        }
    }

    public void playConversionSound() {
        if (level != null) {
            level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.UI_STONECUTTER_TAKE_RESULT,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.vs_deco.conversion_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ConversionTableMenu(id, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack result = ContainerHelper.removeItem(items, index, count);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(items, index);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        items.set(index, stack);
        stack.setCount(Math.min(stack.getCount(), slotLimit(index, stack)));
        setChanged();
    }

    private int slotLimit(int slot, ItemStack stack) {
        return slot == BLUEPRINT_SLOT ? 1 : Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        reverseItem = ItemStack.EMPTY;
        stopConversion();
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        return index == BLUEPRINT_SLOT ? ConversionLogic.isBlueprint(stack)
                : index == INPUT_SLOT && ConversionLogic.isConvertible(stack);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        if (!reverseItem.isEmpty()) {
            tag.put("ReverseItem", reverseItem.save(new CompoundTag()));
        }
        tag.putBoolean("Active", active);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        reverseItem = tag.contains("ReverseItem") ? ItemStack.of(tag.getCompound("ReverseItem")) : ItemStack.EMPTY;
        active = tag.getBoolean("Active");
        activeTicks = 0;
        activeRecipe = null;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private ItemStack insertIntoSlot(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !canPlaceItem(slot, stack)) {
            return stack;
        }
        ItemStack existing = getItem(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, stack)) {
            return stack;
        }
        int amount = Math.min(stack.getCount(), slotLimit(slot, stack) - existing.getCount());
        if (amount <= 0) {
            return stack;
        }
        if (!simulate) {
            setItem(slot, stack.copyWithCount(existing.getCount() + amount));
        }
        return stack.copyWithCount(stack.getCount() - amount);
    }

    private IItemHandler createItemHandler() {
        return new IItemHandler() {
            @Override public int getSlots() { return getContainerSize(); }
            @Override public ItemStack getStackInSlot(int slot) { return getItem(slot); }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return insertIntoSlot(slot, stack, simulate);
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot != OUTPUT_SLOT || amount <= 0) return ItemStack.EMPTY;
                return simulate ? getItem(slot).copyWithCount(Math.min(amount, getItem(slot).getCount()))
                        : removeItem(slot, amount);
            }
            @Override public int getSlotLimit(int slot) { return slot == BLUEPRINT_SLOT ? 1 : getMaxStackSize(); }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return canPlaceItem(slot, stack);
            }
        };
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        itemHandler.invalidate();
        super.invalidateCaps();
    }

    public static ConversionTableBlockEntity get(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ConversionTableBlockEntity blockEntity) {
            return blockEntity;
        }
        return null;
    }
}

