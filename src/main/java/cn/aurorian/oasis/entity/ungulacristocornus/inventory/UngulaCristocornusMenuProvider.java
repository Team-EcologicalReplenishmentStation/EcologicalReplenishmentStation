package cn.aurorian.oasis.entity.ungulacristocornus.inventory;

import cn.aurorian.oasis.entity.ungulacristocornus.UngulaCristocornusEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;

public class UngulaCristocornusMenuProvider implements MenuProvider {
    private final UngulaCristocornusEntity entity;

    public UngulaCristocornusMenuProvider(UngulaCristocornusEntity entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return entity.getDisplayName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new UngulaCristocornusContainerMenu(id, inv, entity);
    }
}
