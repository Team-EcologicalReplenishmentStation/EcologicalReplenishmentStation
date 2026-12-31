package cn.aurorian.ers.entity.inventory;

import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.item.soul.SoulFlute;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public final class MountMenus {
    private MountMenus() {}

    @FunctionalInterface
    public interface Factory<T extends ErsTamableVehicle<?>, M extends AbstractMountContainerMenu<T>> {
        M create(int windowId, Inventory inventory, T mount);
    }

    private interface BoundFactory {
        AbstractMountContainerMenu<?> create(int id, Inventory inventory, ErsTamableVehicle<?> mount);
    }

    private static final Map<Class<?>, BoundFactory> FACTORIES = new HashMap<>();

    // Normal mounts send their entity ID. Flute menus append a model snapshot because
    // the mount may be stored, out of tracking range, or in another dimension.
    public static <T extends ErsTamableVehicle<?>, M extends AbstractMountContainerMenu<T>> MenuType<M> register(
            Class<T> type, Factory<T, M> factory) {
        FACTORIES.put(type, (id, inv, mount) -> factory.create(id, inv, type.cast(mount)));
        return IMenuTypeExtension.create((id, inv, buf) -> {
            int entityId = buf.readInt();
            boolean flutePreview = buf.isReadable();
            T mount = type.cast(flutePreview ? SoulFlute.restore(inv.player.level(), buf.readNbt())
                    : inv.player.level().getEntity(entityId));
            M menu = factory.create(id, inv, mount);
            menu.flutePreview = flutePreview;
            return menu;
        });
    }

    public static boolean supports(Object mount) {
        return mount != null && FACTORIES.containsKey(mount.getClass());
    }

    public static void open(ServerPlayer player, ErsTamableVehicle<?> mount, CompoundTag preview) {
        var factory = FACTORIES.get(mount.getClass());
        if (factory == null) return;
        player.openMenu(new SimpleMenuProvider((id, inv, owner) -> factory.create(id, inv, mount),
                mount.getDisplayName()), buf -> {
                    buf.writeInt(mount.getId());
                    buf.writeNbt(preview);
                });
    }
}
