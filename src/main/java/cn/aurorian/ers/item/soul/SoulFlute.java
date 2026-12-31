package cn.aurorian.ers.item.soul;

import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.SoulProgression;
import cn.aurorian.ers.entity.inventory.AbstractMountContainerMenu;
import cn.aurorian.ers.entity.inventory.MountMenus;
import cn.aurorian.ers.init.ErsAttachments;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.packet.SoulFlutePackets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.network.PacketDistributor;

public class SoulFlute extends Item {
    private static final String COLLECTION = "ers:SoulCollection";
    private static final String INVENTORY_VERSION = "ers:SoulInventoryVersion";
    private static final String QUICK = "ers:SoulQuick";
    private static final String HAS_RELEASES = "ers:PendingSoulReleases";
    private static final String READY_AT = "ers:SoulReadyAt";

    public SoulFlute(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("soul.ers.use"));
        lines.add(Component.translatable("soul.ers.capture"));
        lines.add(Component.translatable("soul.ers.quick_hint"));
    }

    // NeoForge copies PlayerPersisted on respawn. Keep the full snapshots server-side.
    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
            root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static ListTag collection(ServerPlayer player) {
        CompoundTag data = data(player);
        if (!data.contains(COLLECTION, Tag.TAG_LIST)) data.put(COLLECTION, new ListTag());
        return data.getList(COLLECTION, Tag.TAG_COMPOUND);
    }

    private static CompoundTag find(ServerPlayer player, String id) {
        for (Tag entry : collection(player)) {
            CompoundTag tag = (CompoundTag) entry;
            if (id.equals(tag.getString("StringUUID"))) return tag;
        }
        return null;
    }

    private static void migrate(ServerPlayer player, ItemStack stack) {
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        if (legacy == null) return;
        CompoundTag tag = legacy.copyTag();
        if (!tag.hasUUID("Owner") || !player.getUUID().equals(tag.getUUID("Owner"))
                || !tag.contains("EntityType") || !tag.contains("StringUUID")) return;
        String id = tag.getString("StringUUID");
        try {
            UUID.fromString(id);
        } catch (IllegalArgumentException invalidId) {
            return;
        }
        if (find(player, id) == null) {
            tag.putInt(ErsTamable.SOUL_LEVEL_KEY, ErsTamable.storedSoulLevel(tag));
            collection(player).add(tag);
        }
        stack.remove(DataComponents.CUSTOM_DATA);
    }

    public static void capture(ServerPlayer player, ItemStack stack, ErsTamable<?> pet) {
        if (player.isSpectator() || !pet.isAlive() || pet.isSoul() || !pet.isOwnedBy(player)
                || pet.isVehicle() || pet.isPassenger()) return;
        migrate(player, stack);
        if (find(player, pet.getStringUUID()) != null) return;

        pet.dropLeash(true, false);
        CompoundTag tag = new CompoundTag();
        pet.addAdditionalSaveData(tag);
        tag.putInt(ErsTamable.SOUL_LEVEL_KEY, 1);
        tag.putString("EntityType", BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString());
        collection(player).add(tag);
        player.displayClientMessage(Component.translatable("soul.ers.saved", pet.getName()), true);
        pet.discard();
        playSound(player);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown() || context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server && !server.isSpectator()) {
            migrate(server, context.getItemInHand());
            CompoundTag root = data(server);
            if (root.hasUUID(QUICK)) summon(server, root.getUUID(QUICK));
            else server.displayClientMessage(Component.translatable("soul.ers.no_quick"), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server && !server.isSpectator()) {
            migrate(server, stack);
            ListTag previews = new ListTag();
            for (Tag entry : collection(server)) {
                previews.add(preview((CompoundTag) entry));
            }
            CompoundTag menu = new CompoundTag();
            menu.put("Entries", previews);
            menu.putInt("TamingLevel", server.getData(ErsAttachments.TAMING_LEVEL));
            if (data(server).hasUUID(QUICK)) menu.putUUID("Quick", data(server).getUUID(QUICK));
            PacketDistributor.sendToPlayer(server, new SoulFlutePackets.Open(menu));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static final List<String> PREVIEW_KEYS = List.of(
            "StringUUID", "EntityType", "CustomName", "Favorite", "Hunger", "Variant",
            "Mature", "Elite", "RenderSize", "AgeTicks", "Age", "saddled", "Armored", "Owner");

    private static CompoundTag preview(CompoundTag stored) {
        CompoundTag preview = new CompoundTag();
        for (String key : PREVIEW_KEYS) {
            if (stored.contains(key)) preview.put(key, stored.get(key).copy());
        }
        preview.putInt("ReleaseSeconds", SoulRelease.seconds(stored));
        preview.putInt(ErsTamable.SOUL_LEVEL_KEY, ErsTamable.storedSoulLevel(stored));
        return preview;
    }

    private static long remaining(ServerPlayer player) {
        return Math.max(0, data(player).getLong(READY_AT) - player.level().getGameTime());
    }

    public static void rename(ServerPlayer player, UUID id, String input) {
        if (!player.isAlive() || player.isSpectator() || !player.isHolding(ErsItems.SOUL_FLUTE.get())) return;
        CompoundTag tag = find(player, id.toString());
        if (tag == null) return;
        String name = StringUtil.filterText(input).strip();
        Component custom = name.isEmpty() ? null : Component.literal(name);
        if (custom == null) tag.remove("CustomName");
        else tag.putString("CustomName", Component.Serializer.toJson(custom, player.registryAccess()));
        for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
            if (world.getEntity(id) instanceof ErsTamable<?> pet && pet.isSoul()
                    && player.getUUID().equals(pet.getOwnerUUID())) {
                pet.setCustomName(custom);
            }
        }
    }

    public static void act(ServerPlayer player, UUID id, SoulFlutePackets.Action action) {
        if (!player.isAlive() || player.isSpectator() || !player.isHolding(ErsItems.SOUL_FLUTE.get())) return;
        CompoundTag tag = find(player, id.toString());
        if (tag == null) return;
        if (action == SoulFlutePackets.Action.FAVORITE) {
            tag.putBoolean("Favorite", !tag.getBoolean("Favorite"));
            return;
        }
        if (action == SoulFlutePackets.Action.QUICK) {
            CompoundTag root = data(player);
            if (root.hasUUID(QUICK) && id.equals(root.getUUID(QUICK))) root.remove(QUICK);
            else root.putUUID(QUICK, id);
            return;
        }
        if (player.containerMenu != player.inventoryMenu) return;
        if (action == SoulFlutePackets.Action.RELEASE || action == SoulFlutePackets.Action.CANCEL_RELEASE) {
            SoulRelease.setPending(tag, action == SoulFlutePackets.Action.RELEASE);
            if (SoulRelease.seconds(tag) > 0) data(player).putBoolean(HAS_RELEASES, true);
            sendRelease(player, id, SoulRelease.seconds(tag));
        } else if (action == SoulFlutePackets.Action.INVENTORY) {
            openInventory(player, id, tag);
        } else if (action == SoulFlutePackets.Action.UPGRADE) {
            requestUpgrade(player, id, tag);
        }
    }

    private static void sendRelease(ServerPlayer player, UUID id, int seconds) {
        PacketDistributor.sendToPlayer(player, new SoulFlutePackets.ReleaseUpdate(id, seconds));
    }

    public static void tickReleases(ServerPlayer player) {
        CompoundTag root = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.getBoolean(HAS_RELEASES) || !player.isAlive()) return;
        ListTag entries = collection(player);
        boolean pending = false;
        for (int i = entries.size() - 1; i >= 0; i--) {
            CompoundTag entry = entries.getCompound(i);
            int ticks = SoulRelease.tick(entry);
            if (ticks < 0) continue;
            if (ticks > 0) {
                pending = true;
                if (ticks % 20 == 0) sendRelease(player, UUID.fromString(entry.getString("StringUUID")), ticks / 20);
                continue;
            }
            UUID id = UUID.fromString(entry.getString("StringUUID"));
            entries.remove(i);
            if (root.hasUUID(QUICK) && id.equals(root.getUUID(QUICK))) root.remove(QUICK);
            release(player, id, entry);
        }
        if (!pending) root.remove(HAS_RELEASES);
    }

    private static void release(ServerPlayer player, UUID id, CompoundTag entry) {
        if (player.containerMenu instanceof AbstractMountContainerMenu<?> menu && menu.entity.getUUID().equals(id)) {
            player.closeContainer();
        }
        SoulSummons.release(player.serverLevel(), id);
        for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
            if (world.getEntity(id) instanceof ErsTamable<?> pet && pet.isSoul()
                    && player.getUUID().equals(pet.getOwnerUUID())) {
                pet.discard();
            }
        }
        // The stored inventory mirrors live and detached edits. Return it only once.
        for (Tag item : entry.getList("Items", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.parseOptional(player.registryAccess(), (CompoundTag) item);
            if (!stack.isEmpty() && !player.addItem(stack)) player.drop(stack, false);
        }
        sendRelease(player, id, -1);
        player.displayClientMessage(Component.translatable("soul.ers.released"), true);
    }

    private static void requestUpgrade(ServerPlayer player, UUID id, CompoundTag tag) {
        int balance = player.getData(ErsAttachments.TAMING_LEVEL);
        int level = ErsTamable.storedSoulLevel(tag);
        var result = SoulProgression.upgrade(level, balance);
        if (result.soulLevel() != level) {
            ErsAttachments.setTamingLevel(player, result.tamingLevel());
            tag.putInt(ErsTamable.SOUL_LEVEL_KEY, result.soulLevel());
            for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
                if (world.getEntity(id) instanceof ErsTamable<?> pet && pet.isSoul()
                        && player.getUUID().equals(pet.getOwnerUUID())) {
                    pet.setSoulLevel(result.soulLevel());
                }
            }
            playSound(player);
        }
        PacketDistributor.sendToPlayer(player,
                new SoulFlutePackets.LevelUpdate(id, result.soulLevel(), result.tamingLevel()));
    }

    private static void summon(ServerPlayer player, UUID id) {
        if (!player.isAlive() || player.containerMenu != player.inventoryMenu) return;
        CompoundTag tag = find(player, id.toString());
        if (tag == null) return;
        if (remaining(player) > 0) {
            player.displayClientMessage(Component.translatable("soul.ers.wait", (remaining(player) + 19) / 20), true);
            return;
        }
        ServerLevel level = player.serverLevel();
        List<ErsTamable<?>> loaded = new ArrayList<>();
        ErsTamable<?> source = null;
        for (ServerLevel world : level.getServer().getAllLevels()) {
            Entity existing = world.getEntity(id);
            if (existing == null) continue;
            if (!(existing instanceof ErsTamable<?> pet) || !pet.isSoul()
                    || !player.getUUID().equals(pet.getOwnerUUID()) || !pet.isAlive()
                    || pet.isVehicle() || pet.isPassenger()
                    || !BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString().equals(tag.getString("EntityType"))) {
                player.displayClientMessage(Component.translatable("soul.ers.unavailable"), true);
                return;
            }
            loaded.add(pet);
            // Pre-fix saves can already have copies in several dimensions.
            if (source == null || world == level) source = pet;
        }

        ErsTamable<?> summoned;
        if (source != null && source.level() == level) {
            summoned = source;
            summoned.moveTo(player.getX(), player.getY(), player.getZ(), source.getYRot(), source.getXRot());
        } else {
            if (source == null) {
                summoned = restore(level, tag);
            } else {
                if (!CommonHooks.onTravelToDimension(source, level.dimension())) {
                    player.displayClientMessage(Component.translatable("soul.ers.unavailable"), true);
                    return;
                }
                // Preserve live health, equipment and addon data. Keep the source until insertion succeeds.
                if (!(source.getType().create(level) instanceof ErsTamable<?> copy)) return;
                copy.restoreFrom(source);
                summoned = copy;
            }
            if (summoned == null || !summoned.isOwnedBy(player) || !summoned.getUUID().equals(id)) return;
            summoned.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
            summoned.setDeltaMovement(0, 0, 0);
            if (!level.addFreshEntity(summoned)) {
                player.displayClientMessage(Component.translatable("soul.ers.unavailable"), true);
                return;
            }
            level.gameEvent(player, GameEvent.ENTITY_PLACE, player.blockPosition());
        }

        SoulSummons.commit(level, summoned);
        for (ErsTamable<?> old : loaded) {
            if (old != summoned) old.discard();
        }
        summoned.setSoulLevel(ErsTamable.storedSoulLevel(tag));
        summoned.setCustomName(tag.contains("CustomName")
                ? Component.Serializer.fromJson(tag.getString("CustomName"), player.registryAccess()) : null);
        finish(player);
    }

    private static void openInventory(ServerPlayer player, UUID id, CompoundTag tag) {
        for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
            Entity existing = world.getEntity(id);
            if (existing == null) continue;
            if (existing instanceof ErsTamableVehicle<?> mount && mount.isAlive() && mount.isSoul()
                    && player.getUUID().equals(mount.getOwnerUUID())) {
                mount.saveMountInventory(tag);
                MountMenus.open(player, mount, preview(tag));
            }
            return;
        }

        // A detached mount supplies the original slot rules. Never spawn it just to edit equipment.
        if (restore(player.serverLevel(), tag) instanceof ErsTamableVehicle<?> mount
                && mount.isOwnedBy(player) && mount.getUUID().equals(id) && mount.getInventory() != null) {
            mount.getInventory().addListener(container -> {
                mount.saveMountInventory(tag);
                tag.putLong(INVENTORY_VERSION, tag.getLong(INVENTORY_VERSION) + 1);
            });
            MountMenus.open(player, mount, preview(tag));
        }
    }

    public static void onSoulJoin(ServerLevel level, ErsTamable<?> pet) {
        UUID owner = pet.getOwnerUUID();
        if (owner == null) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        CompoundTag stored = player == null ? null : find(player, pet.getStringUUID());
        if (stored != null) pet.setSoulLevel(ErsTamable.storedSoulLevel(stored));
        if (!(pet instanceof ErsTamableVehicle<?> mount) || mount.getInventory() == null) return;
        if (player != null) {
            // Stop edits to a detached copy if the actual mount comes back into tracking.
            if (player.containerMenu instanceof AbstractMountContainerMenu<?> menu
                    && menu.entity != mount && menu.entity.getUUID().equals(mount.getUUID())) {
                player.closeContainer();
            }
            reconcileInventory(mount, stored);
        }
        mount.getInventory().addListener(container -> {
            if (mount.isRemoved()) return;
            ServerPlayer current = level.getServer().getPlayerList().getPlayer(owner);
            if (current == null) return;
            CompoundTag tag = find(current, mount.getStringUUID());
            if (tag != null) {
                mount.saveMountInventory(tag);
                long next = tag.getLong(INVENTORY_VERSION) + 1;
                tag.putLong(INVENTORY_VERSION, next);
                mount.getPersistentData().putLong(INVENTORY_VERSION, next);
            }
        });
    }

    // The mount can load before its owner. A newer stored version means the player
    // edited the backpack while the mount's chunk was unloaded.
    public static void onLogin(ServerPlayer player) {
        for (Tag entry : collection(player)) {
            CompoundTag tag = (CompoundTag) entry;
            UUID id = UUID.fromString(tag.getString("StringUUID"));
            for (ServerLevel world : player.serverLevel().getServer().getAllLevels()) {
                if (world.getEntity(id) instanceof ErsTamable<?> pet && pet.isSoul()
                        && player.getUUID().equals(pet.getOwnerUUID())) {
                    pet.setSoulLevel(ErsTamable.storedSoulLevel(tag));
                    if (pet instanceof ErsTamableVehicle<?> mount) reconcileInventory(mount, tag);
                }
            }
        }
    }

    private static void reconcileInventory(ErsTamableVehicle<?> mount, CompoundTag tag) {
        if (tag == null) return;
        long version = tag.getLong(INVENTORY_VERSION);
        if (version > mount.getPersistentData().getLong(INVENTORY_VERSION)) {
            // Inventory listeners write through to tag, so read from a snapshot.
            mount.loadMountInventory(tag.copy());
            mount.getPersistentData().putLong(INVENTORY_VERSION, tag.getLong(INVENTORY_VERSION));
        } else {
            mount.saveMountInventory(tag);
        }
    }

    public static ErsTamable<?> restore(Level level, CompoundTag tag) {
        ResourceLocation key = ResourceLocation.tryParse(tag.getString("EntityType"));
        if (key == null || !(BuiltInRegistries.ENTITY_TYPE.get(key).create(level) instanceof ErsTamable<?> pet)) {
            return null;
        }
        CompoundTag soul = tag.copy();
        soul.putBoolean("Soul", true);
        pet.readAdditionalSaveData(soul);
        if (tag.contains(INVENTORY_VERSION)) {
            pet.getPersistentData().putLong(INVENTORY_VERSION, tag.getLong(INVENTORY_VERSION));
        }
        return pet;
    }

    private static void finish(ServerPlayer player) {
        // Only summoning has a cooldown. The collection stays accessible.
        data(player).putLong(READY_AT, player.level().getGameTime() + 1200);
        player.awardStat(Stats.ITEM_USED.get(ErsItems.SOUL_FLUTE.get()));
        playSound(player);
    }

    private static void playSound(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS, 1, 1);
    }
}
