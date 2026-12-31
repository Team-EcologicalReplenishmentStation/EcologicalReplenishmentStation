package cn.aurorian.ers.data;

import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsTagKeys;
import cn.aurorian.oasis.init.OasisEntities;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ErsEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ErsEntityTypeTagsProvider(
            PackOutput pOutput,
            CompletableFuture<HolderLookup.Provider> pProvider,
            String modId,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, modId, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider pProvider) {
        this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                .add(
                        ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(),
                        ErsEntities.BENTHOSUCHUS_PLANIDENS.get(),
                        ErsEntities.DENTISAURUS_LONGIROSTRIS.get(),
                        ErsEntities.LATIMERIA_SUCHOMIMUS.get(),
                        ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(),
                        ErsEntities.REMIPES_SICARIUS.get(),
                        ErsEntities.TACHYPLEUS_GLADIUS.get(),
                        ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(),
                        OasisEntities.KUIYUS_ICHTHYOIDES.get(),
                        ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(),
                        ErsEntities.ECHINOMORPHUS_CONVERGENS.get(),
                        ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(),
                        ErsEntities.MANDGEMARE_LABIUM.get(),
                        ErsEntities.TACHYCARIS_GUSTATUS.get(),
                        OasisEntities.TUBUNASUS_DUROVELA.get());
        this.tag(ErsTagKeys.PISCIVOROUS).add(ErsEntities.DENTISAURUS_LONGIROSTRIS.get());
        this.tag(ErsTagKeys.ARMORED)
                .add(ErsEntities.DENTISAURUS_LONGIROSTRIS.get(), ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get());
        this.tag(ErsTagKeys.SCAVENGER)
                .add(ErsEntities.LATIMERIA_SUCHOMIMUS.get(), ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get());
        this.tag(ErsTagKeys.PREDATOR)
                .add(ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(), ErsEntities.TERRIDENSAURUS_SAEVUS.get());
    }
}
