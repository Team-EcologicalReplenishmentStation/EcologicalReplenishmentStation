package cn.aurorian.ers.entity.creatures.pterochirusdux.inventory;

import cn.aurorian.ers.entity.creatures.pterochirusdux.PterochirusDuxEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;

public class PterochirusDuxMenuProvider implements MenuProvider {
    private final PterochirusDuxEntity entity;

    public PterochirusDuxMenuProvider(PterochirusDuxEntity entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return entity.getDisplayName();
    }

    @Override
    public AbstractContainerMenu createMenu(
            int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new PterochirusDuxContainerMenu(containerId, playerInventory, entity);
    }
}
