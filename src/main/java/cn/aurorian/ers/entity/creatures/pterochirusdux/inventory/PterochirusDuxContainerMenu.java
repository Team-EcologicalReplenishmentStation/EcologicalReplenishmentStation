package cn.aurorian.ers.entity.creatures.pterochirusdux.inventory;

import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import cn.aurorian.ers.entity.inventory.AbstractMountContainerMenu;
import cn.aurorian.ers.init.ErsContainers;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.item.equipment.MountEquipment;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public class PterochirusDuxContainerMenu extends AbstractMountContainerMenu<PterochirusDuxEntity> {
    private static final int ENTITY_SLOT_START = 36;
    private static final int PLAYER_INV_END = 27;
    private static final int PLAYER_HOTBAR_START = 27;
    private static final int PLAYER_HOTBAR_END = 36;

    public PterochirusDuxContainerMenu(int containerId, Inventory playerInventory, PterochirusDuxEntity entity) {
        super(ErsContainers.PTEROCHIRUS_DUX_CONTAINER.get(), containerId, playerInventory, entity);
    }

    @Override
    protected void addEntitySlots() {
        Container container = entity.getInventory();

        this.addSlot(new Slot(container, 0, 8, 18) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(ErsItems.DUX_SADDLE.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        this.addSlot(new Slot(container, 1, 98, 21) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isEquipment(stack);
            }
        });
        this.addSlot(new Slot(container, 2, 116, 21) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isEquipment(stack);
            }
        });
        if (entity.isElite()) {
            this.addSlot(new Slot(container, 3, 134, 21) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return isEquipment(stack);
                }
            });
        }
        this.addSlot(new Slot(container, 5, 98, 39) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isFeed(stack);
            }
        });
        this.addSlot(new Slot(container, 6, 116, 39) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isFeed(stack);
            }
        });
        if (entity.isElite()) {
            this.addSlot(new Slot(container, 7, 134, 39) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return isFeed(stack);
                }
            });
        }
    }

    @Override
    protected int getEntitySlotCount() {
        return entity.isElite() ? 7 : 5;
    }

    @Override
    protected boolean moveToEntitySlots(ItemStack currentItem, ItemStack slotStack) {
        if (currentItem.is(ErsItems.DUX_SADDLE.get())) {
            return this.moveItemStackTo(slotStack, ENTITY_SLOT_START, ENTITY_SLOT_START + 1, false);
        } else if (isEquipment(currentItem)) {
            return this.moveItemStackTo(
                    slotStack, ENTITY_SLOT_START + 1, ENTITY_SLOT_START + (entity.isElite() ? 4 : 3), false);
        } else if (isFeed(currentItem)) {
            return this.moveItemStackTo(
                    slotStack,
                    ENTITY_SLOT_START + (entity.isElite() ? 4 : 3),
                    ENTITY_SLOT_START + getEntitySlotCount(),
                    false);
        }
        return false;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        int entitySlotEnd = ENTITY_SLOT_START + getEntitySlotCount();
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            result = slotStack.copy();

            if (index >= ENTITY_SLOT_START && index < entitySlotEnd) {
                if (!this.moveItemStackTo(slotStack, 0, PLAYER_HOTBAR_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveToEntitySlots(slotStack.copy(), slotStack)) {
                if (index < PLAYER_INV_END) {
                    if (!this.moveItemStackTo(slotStack, PLAYER_HOTBAR_START, PLAYER_HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < PLAYER_HOTBAR_END) {
                    if (!this.moveItemStackTo(slotStack, 0, PLAYER_INV_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (slotStack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, slotStack);
        }
        return result;
    }

    private boolean isFeed(ItemStack stack) {
        return stack.is(ErsItems.MEAT_FEED.get()) || stack.is(ErsItems.FISH_FEED.get());
    }

    private boolean isEquipment(ItemStack stack) {
        return (stack.getItem() instanceof MountEquipment equipment && equipment.canEquip(entity))
                || stack.is(Items.TOTEM_OF_UNDYING)
                || stack.is(Items.TURTLE_HELMET)
                || stack.is(Items.ENCHANTED_GOLDEN_APPLE)
                || stack.is(Items.SHIELD);
    }
}
