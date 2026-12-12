package vectorwing.farmersdelight.inventory;

import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.ICrafting;
import net.minecraft.ItemStack;
import net.minecraft.Slot;

public final class ContainerCookingPot extends Container {

    private final TileEntityCookingPot pot;
    private int lastCookTime;
    private int lastCookTimeTotal;

    public ContainerCookingPot(EntityPlayer player, TileEntityCookingPot pot) {
        super(player);
        this.pot = pot;
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                addSlotToContainer(new SlotInput(pot, row * 3 + column,
                        30 + column * 18, 17 + row * 18));
            }
        }
        addSlotToContainer(new SlotReadOnly(pot, TileEntityCookingPot.MEAL_SLOT, 124, 26));
        addSlotToContainer(new Slot(pot, TileEntityCookingPot.CONTAINER_SLOT, 92, 55));
        addSlotToContainer(new SlotOutput(pot, TileEntityCookingPot.OUTPUT_SLOT, 124, 55));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(player.inventory, column + row * 9 + 9,
                        8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(player.inventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        crafter.sendProgressBarUpdate(this, 0, pot.cookTime);
        crafter.sendProgressBarUpdate(this, 1, pot.cookTimeTotal);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (Object value : crafters) {
            ICrafting crafter = (ICrafting) value;
            if (lastCookTime != pot.cookTime) crafter.sendProgressBarUpdate(this, 0, pot.cookTime);
            if (lastCookTimeTotal != pot.cookTimeTotal) crafter.sendProgressBarUpdate(this, 1, pot.cookTimeTotal);
        }
        lastCookTime = pot.cookTime;
        lastCookTimeTotal = pot.cookTimeTotal;
    }

    @Override
    public void updateProgressBar(int id, int value) {
        if (id == 0) pot.cookTime = value;
        if (id == 1) pot.cookTimeTotal = value;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return pot.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        if (index < 9) {
            if (!mergeItemStack(stack, 9, 45, true)) return null;
        } else if (!mergeItemStack(stack, 0, 6, false)) {
            if (index < 36) {
                if (!mergeItemStack(stack, 36, 45, false)) return null;
            } else if (!mergeItemStack(stack, 9, 36, false)) return null;
        }
        if (stack.stackSize <= 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (stack.stackSize == original.stackSize) return null;
        slot.onPickupFromSlot(player, stack);
        return original;
    }

    public TileEntityCookingPot getPot() {
        return pot;
    }

    private static class SlotReadOnly extends Slot {
        private SlotReadOnly(TileEntityCookingPot inventory, int slot, int x, int y) {
            super(inventory, slot, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }
    }

    private static final class SlotInput extends Slot {
        private SlotInput(TileEntityCookingPot inventory, int slot, int x, int y) {
            super(inventory, slot, x, y);
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }

    private static final class SlotOutput extends SlotReadOnly {
        private final TileEntityCookingPot pot;

        private SlotOutput(TileEntityCookingPot pot, int slot, int x, int y) {
            super(pot, slot, x, y);
            this.pot = pot;
        }

        @Override
        public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
            super.onPickupFromSlot(player, stack);
            pot.awardStoredExperience(player);
        }
    }
}
