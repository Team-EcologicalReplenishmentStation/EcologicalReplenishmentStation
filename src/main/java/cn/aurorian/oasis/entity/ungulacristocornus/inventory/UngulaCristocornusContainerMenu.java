package cn.aurorian.oasis.entity.ungulacristocornus.inventory;

import cn.aurorian.ers.entity.inventory.AbstractMountContainerMenu;
import cn.aurorian.ers.item.equipment.MountEquipment;
import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import cn.aurorian.oasis.init.OasisContainers;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public class UngulaCristocornusContainerMenu extends AbstractMountContainerMenu<UngulaCristocornusEntity> {
    public UngulaCristocornusContainerMenu(int id, Inventory inv, UngulaCristocornusEntity entity) {
        super(OasisContainers.UNGULA_CRISTOCORNUS_CONTAINER.get(), id, inv, entity);
    }

    @Override
    protected void addEntitySlots() {
        Container c = entity.getInventory();

        addSlot(new Slot(c, 0, 8, 18) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(cn.aurorian.oasis.init.OasisItems.CRISTOCORNUS_SADDLE.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        this.addSlot(new Slot(c, 1, 82, 18) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isEquipment(stack);
            }
        });
        this.addSlot(new Slot(c, 2, 82 + 18, 18) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isEquipment(stack);
            }
        });

        // The entity inventory has slots 0-8 (size 9); slot 9 would make the
        // client fail while applying the server's container contents packet.
        for (int i = 4; i < entity.getInventory().getContainerSize(); i++) {
            this.addSlot(new Slot(c, i, 82 + (i - 4) % 3 * 18, 36 + (i - 4) / 3 * 18));
        }
    }

    @Override
    protected int getEntitySlotCount() {
        return 14;
    }

    @Override
    protected boolean moveToEntitySlots(ItemStack current, ItemStack slot) {
        if (current.is(cn.aurorian.oasis.init.OasisItems.CRISTOCORNUS_SADDLE.get())) {
            return moveItemStackTo(slot, 0, 1, false);
        }
        return isEquipment(current) && moveItemStackTo(slot, 1, 4, false);
    }

    private boolean isEquipment(ItemStack s) {
        return (s.getItem() instanceof MountEquipment e && e.canEquip(entity))
                || s.is(Items.TOTEM_OF_UNDYING)
                || s.is(Items.ENCHANTED_GOLDEN_APPLE)
                || s.is(Items.SHIELD);
    }
}
