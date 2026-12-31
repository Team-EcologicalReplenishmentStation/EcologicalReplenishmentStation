package cn.aurorian.ers.data;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.init.ErsTagKeys;
import cn.aurorian.oasis.init.OasisItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ErsItemTagProvider extends ItemTagsProvider {

    public ErsItemTagProvider(
            PackOutput p_275343_,
            CompletableFuture<HolderLookup.Provider> p_275729_,
            CompletableFuture<TagLookup<Block>> p_275322_,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(p_275343_, p_275729_, p_275322_, EcologicalReplenishmentStation.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        cn.aurorian.oasis.data.OasisTreeTags.items(this::tag);
        this.tag(ItemTags.SWORDS).add(ErsItems.CHLAMYDOSELACHOIDES_TOOTH_SWORD.get());
        this.tag(ItemTags.TRIDENT_ENCHANTABLE).add(ErsItems.DRAGON_CLAW_HARPOON.get());
        this.tag(ItemTags.DURABILITY_ENCHANTABLE).add(ErsItems.DRAGON_CLAW_HARPOON.get());

        this.tag(ErsTagKeys.KNOWN_FISH)
                .add(Items.SALMON)
                .add(Items.COD)
                .add(ErsItems.PERCH.get())
                .add(ErsItems.CHLAMYDOSELACHOIDES.get())
                .add(ErsItems.SUCHOMIMUS.get())
                .add(ErsItems.SARCOPETERUS.get())
                .add(ErsItems.ACICULABULAR.get())
                .add(ErsItems.LABIUM.get());

        this.tag(ItemTags.FISHES).addTag(ErsTagKeys.KNOWN_FISH);

        this.tag(ErsTagKeys.MEAT)
                .add(ErsItems.SWAMP_DRAGON_MEAT.get())
                .add(ErsItems.SAEVUS_MEAT.get())
                .add(ErsItems.DINOSAURIFORMIS_MEAT.get())
                .add(ErsItems.ANTIQUUS_MEAT.get())
                .add(ErsItems.BRACHYPTERUS_MEAT.get())
                .add(ErsItems.PTEROCHIRUS_DUX_MEAT.get())
                .add(OasisItems.TUBUNASUS_MEAT.get())
                .add(Items.MUTTON)
                .add(Items.BEEF)
                .add(Items.PORKCHOP);
    }
}
