package cn.aurorian.ers.data.language;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.guide.GuideText;
import cn.aurorian.ers.init.*;
import cn.aurorian.oasis.init.OasisEntities;
import cn.aurorian.oasis.init.OasisItems;
import cn.aurorian.oasis.init.OasisMobEffects;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ErsEnglishLanguageProvider extends LanguageProvider {

    public ErsEnglishLanguageProvider(PackOutput output) {
        super(output, EcologicalReplenishmentStation.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("gui.ers.quests", "Quests");
        add("gui.ers.quests.level", "Taming Lv. %s");
        add("gui.ers.quests.hunt", "Hunt");
        add("gui.ers.quests.observe", "Observe");
        add("gui.ers.quests.feed", "Feed");
        add("gui.ers.quests.hatch", "Hatch");
        add("gui.ers.quests.breed", "Breed");
        add("gui.ers.quests.hunt.detail", "Kill a %s");
        add("gui.ers.quests.observe.detail", "Keep your crosshair on the same %s for 3 seconds");
        add("gui.ers.quests.feed.detail", "Feed a %s a suitable food or feed");
        add("gui.ers.quests.hatch.detail", "Place a %s egg in an artificial nest");
        add("gui.ers.quests.breed.detail", "Successfully breed %s");
        add("gui.ers.quests.done", "Quest complete · %s %s");
        add("gui.ers.quests.reward", "Reward: 1 taming level and a random item");
        add("gui.ers.quests.claim", "Click the check mark for 1 taming level and a random item");
        add("gui.ers.quests.wait", "This quest can refresh after %s:%s online");
        add("gui.ers.quests.claim_first", "Claim your reward before refreshing");
        add("gui.ers.quests.claimed", "Reward claimed");
        add(ErsItems.SWAMP_DRAGON_SADDLE.get(), "SwampDragon Saddle");
        add(ErsItems.DINOSAURIFORMIS_SADDLE.get(), "Dinosauriformis Saddle");
        add(ErsItems.SAEVUS_SADDLE.get(), "Saevus Saddle");
        add(ErsItems.ANTIQUUS_SADDLE.get(), "Antiquus Saddle");
        add(ErsItems.DUX_SADDLE.get(), "Dux Saddle");
        add(ErsItems.CRISTATODROMEUS_BRACHYPTERUS_SADDLE.get(), "Cristatodromeus Brachypterus Saddle");
        add(ErsEntities.DENTISAURUS_LONGIROSTRIS.get(), "Dentisaurus longirostris");
        add(ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(), "Aquicornis dinosauriformis");
        add(ErsEntities.LATIMERIA_PERCOIDES.get(), "Latimeria percoides");
        add(ErsEntities.LATIMERIA_SUCHOMIMUS.get(), "Latimeria suchomimus");
        add(ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(), "Magnidiscumyzon sarcopterus");
        add(ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(), "Argentirhynchus gadiformis");
        add(ErsEntities.MANDGEMARE_LABIUM.get(), "Mandgemare labium");
        add(ErsEntities.BENTHOSUCHUS_PLANIDENS.get(), "Benthosuchus planidens");
        add(ErsEntities.TACHYPLEUS_GLADIUS.get(), "Tachypleus gladius");
        add(ErsEntities.TACHYCARIS_GUSTATUS.get(), "Tachycaris gustatus");
        add(ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(), "Acanthodes chlamydoselachoides");
        add(ErsEntities.TERRIDENSAURUS_SAEVUS.get(), "Terridensaurus saevus");
        add(ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(), "Eosuchosaurus Antiquus");
        add(ErsEntities.ECHINOMORPHUS_CONVERGENS.get(), "Echinomorphus convergens");
        add(ErsEntities.PTEROCHIRUS_DUX.get(), "Pterochirus dux");
        add(ErsEntities.REMIPES_SICARIUS.get(), "Remipes sicarius");
        add(ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(), "Plesiochelys longicollis");
        add(ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.get(), "Cristatodromeus brachypterus");
        add(ErsEntities.DRAGON_CLAW_HARPOON.get(), "Dragon Claw Harpoon");
        add(ErsItems.DENTISAURUS_LONGIROSTRIS_SPAWN_EGG.get(), "Longirostris Spawn Egg");
        add(ErsItems.AQUICORNIS_DINOSAURIFORMIS_SPAWN_EGG.get(), "Aquicornis Spawn Egg");
        add(ErsItems.LATIMERIA_PERCOIDES_SPAWN_EGG.get(), "Percoides Spawn Egg");
        add(ErsItems.TACHYPLEUS_GLADIUS_SPAWN_EGG.get(), "Gladius Spawn Egg");
        add(ErsItems.TACHYCARIS_GUSTATUS_SPAWN_EGG.get(), "Tachycaris Gustatus Spawn Egg");
        add(ErsItems.CHLAMYDOSELACHOIDES_SPAWN_EGG.get(), "Chlamydoselachoides Spawn Egg");
        add(ErsItems.LATIMERIA_SUCHOMIMUS_SPAWN_EGG.get(), "Suchomimus Spawn Egg");
        add(ErsItems.TERRIDENSAURUS_SAEVUS_SPAWN_EGG.get(), "Saevus Spawn Egg");
        add(ErsItems.MAGNIDISCUMYZON_SARCOPTERUS_SPAWN_EGG.get(), "Sarcopterus Spawn Egg");
        add(ErsItems.ARGENTUMNISCUS_ACICULAULAR_SPAWN_EGG.get(), "Aciculular Spawn Egg");
        add(ErsItems.MANDGEMARE_LABIUM_SPAWN_EGG.get(), "Labium Spawn Egg");
        add(ErsItems.BENTHOSUCHUS_PLANIDENS_SPAWN_EGG.get(), "Benthosuchus planidens Spawn Egg");
        add(ErsItems.EOSUCHOSAURUS_ANTIQUUS_SPAWN_EGG.get(), "Eosuchosaurus Antiquus Spawn Egg");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_SPAWN_EGG.get(), "Echinomorphus Convergens Spawn Egg");
        add(ErsItems.PTEROCHIRUS_DUX_SPAWN_EGG.get(), "Pterochirus Dux Spawn Egg");
        add(ErsItems.REMIPES_SICARIUS_SPAWN_EGG.get(), "Remipes Sicarius Spawn Egg");
        add(ErsItems.PLESIOCHELYS_LONGICOLLIS_SPAWN_EGG.get(), "Plesiochelys longicollis Spawn Egg");
        add(ErsItems.CRISTATODROMEUS_BRACHYPTERUS_SPAWN_EGG.get(), "Cristatodromeus Brachypterus Spawn Egg");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_BUCKET.get(), "Echinomorphus Convergens Bucket");
        add(ErsItems.REMIPES_SICARIUS_BUCKET.get(), "Bucket of Remipes Sicarius");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_SHELL.get(), "Echinomorphus Convergens Shell");
        add(ErsCreativeTab.ERS_TAB.get().getDisplayName().getString(), "Ecological Replenishment Station");
        add(ErsKeyBindings.DIVE_KEY.getName(), "Mount Down");
        add(ErsKeyBindings.ATTACK_KEY.getName(), "Attack Skill");
        add(ErsKeyBindings.ATTACK2_KEY.getName(), "Judgement Skill");
        add(ErsKeyBindings.ATTACK3_KEY.getName(), "Special Skill");
        add(ErsKeyBindings.ATTACK4_KEY.getName(), "Turning Attack Skill");
        add(ErsKeyBindings.CATEGORY, "Ecological Replenishment Station");
        add(ErsItems.DENTISARUS_LONGIROSTRIS_LARGE_BUCKET.get(), "SwampDragon Large Bucket");
        add(ErsItems.AQUICORNIS_DINOSAURIFORMIS_LARGE_BUCKET.get(), "Aquicornis Large Bucket");
        add(ErsItems.CHLAMYDOSELACHOIDES_LARGE_BUCKET.get(), "Acanthodii Large Bucket");
        add(ErsItems.SUCHOMIMUS_LARGE_BUCKET.get(), "Suchomimus Large Bucket");
        add(ErsItems.PERCH_BUCKET.get(), "Sarcopterygii Perch Bucket");
        add(ErsItems.SARCOPTERUS_BUCKET.get(), "Sarcopterus Bucket");
        add(ErsItems.TACHYPLEUS_GLADIUS_BUCKET.get(), "Knife Horseshoe Crab Bucket");
        add(ErsItems.TACHYCARIS_GUSTATUS_BUCKET.get(), "Tachycaris Gustatus Bucket");
        add(ErsItems.ACICULABULAR_BUCKET.get(), "Argentirhynchus Bucket");
        add(ErsItems.LABIUM_BUCKET.get(), "Labium Bucket");
        add(ErsItems.BENTHOSUCHUS_PLANIDENS_LARGE_BUCKET.get(), "Benthosuchus planidens Large Bucket");
        add(ErsItems.PLESIOCHELYS_LONGICOLLIS_BUCKET.get(), "Plesiochelys longicollis Bucket");
        add(ErsItems.LARGE_BUCKET.get(), "Large Bucket");
        add(ErsItems.LARGE_WATER_BUCKET.get(), "Water Large Bucket");
        add(ErsItems.GILDED_HORN.get(), "Gilded Horn");
        add(ErsItems.FILLED_GILDED_HORN.get(), "Filled Gilded Horn");
        add(ErsItems.FECES.get(), "Feces");
        add(ErsItems.BONE_FECES.get(), "Bone Feces");
        add(ErsItems.SMALL_FECES.get(), "Small Feces");
        add(ErsItems.LARGE_FECES.get(), "Large Feces");
        add(ErsItems.GLASSES_FECES.get(), "Glasses Feces");
        add(ErsItems.TEL_FECES.get(), "Tel Feces");
        add(ErsItems.SOUL_CUBE.get(), "Soul Cube");
        add(ErsBlocks.SWAMP_DRAGON_NEST.get(), "SwampDragon Nest");
        add(ErsBlocks.SAEVUS_NEST.get(), "Saevus Nest");
        add(ErsBlocks.DINOSAURIFORMIS_NEST.get(), "Dinosauriformis Nest");
        add(ErsBlocks.ANTIQUUS_NEST.get(), "Antiquus Nest");
        add(ErsBlocks.BRACHYPTERUS_NEST.get(), "Brachypterus Nest");
        add(ErsBlocks.DUX_NEST.get(), "Dux Nest");
        add(ErsBlocks.ARTIFICIAL_NEST.get(), "Artificial Nest");
        add(ErsBlocks.EQUISETUM.get(), "Equisetum");
        add(ErsItems.SWAMP_DRAGON_EGG.get(), "SwampDragon Egg");
        add(ErsItems.DINOSAURIFORMIS_EGG.get(), "Dinosauriformis Egg");
        add(ErsItems.SAEVUS_EGG.get(), "Saevus Egg");
        add(ErsItems.ANTIQUUS_EGG.get(), "Antiquus Egg");
        add(ErsItems.BRACHYPTERUS_EGG.get(), "Brachypterus Egg");
        add(ErsItems.DUX_EGG.get(), "Dux Egg");
        add(ErsItems.SOUL_CUBE_GIFT.get(), "Soul Cube Gift");
        add(ErsItems.CLOVER.get(), "Clover");
        add(ErsItems.BAIT_BOX.get(), "Bait Box");
        add(ErsItems.BULLY_STICK.get(), "Bully Stick");
        add(ErsItems.SCRATCHING_BOARD.get(), "Scratching Board");
        add(ErsItems.DRIED_FISH.get(), "Dried Fish");
        add(ErsItems.RIDING_GUIDE.get(), "Riding Guide");
        add(ErsItems.FAST_GROWTH_FEED.get(), "Fast Growth Feed");
        add(ErsItems.INSTANT_TAME_FEED.get(), "Instant Taming Feed");
        add(ErsItems.ELITE_POTION.get(), "Elite Potion");
        add(ErsItems.FISH_FILLET.get(), "Fish Fillet");
        add(ErsItems.COOKED_FISH_FILLET.get(), "Cooked Fish Fillet");
        add(ErsItems.MEAT_FEED.get(), "Meat Feed");
        add(ErsItems.FISH_FEED.get(), "Fish Feed");
        add(ErsItems.FRUIT_FEED.get(), "Fruit Feed");
        add(ErsItems.HAY_FEED.get(), "Hay Feed");
        add(ErsItems.VEGETABLE_FEED.get(), "Vegetable Feed");
        add(ErsItems.WORM_FEED.get(), "Worm Feed");
        add(ErsItems.PERCH.get(), "Perch");
        add(ErsItems.SUCHOMIMUS.get(), "Suchomimus");
        add(ErsItems.COOKED_SUCHOMIMUS.get(), "Cooked Suchomimus");
        add(ErsItems.COOKED_PERCH.get(), "Cooked Perch");
        add(ErsItems.HORSESHOE_CRAB_STINGER.get(), "Horseshoe Crab Stinger");
        add(ErsItems.SWAMP_DRAGON_CLAW.get(), "SwampDragon Claw");
        add(ErsItems.FLUORESCENCE_LENS.get(), "Fluorescence Lens");
        add(ErsItems.SWAMP_DRAGON_MEAT.get(), "SwampDragon Meat");
        add(ErsItems.COOKED_SWAMP_DRAGON_MEAT.get(), "Cooked SwampDragon Meat");
        add(ErsItems.HORSESHOE_CRAB_MEAT.get(), "Horseshoe Crab Meat");
        add(ErsItems.COOKED_HORSESHOE_CRAB_MEAT.get(), "Cooked Horseshoe Crab Meat");
        add(ErsItems.TACHYCARIS_GUSTATUS_MEAT.get(), "Tachycaris Gustatus Meat");
        add(ErsItems.REMIPES_SICARIUS.get(), "Raw Remipes Sicarius");
        add(ErsItems.COOKED_REMIPES_SICARIUS.get(), "Cooked Remipes Sicarius");
        add(ErsItems.CHLAMYDOSELACHOIDES.get(), "Acanthodii");
        add(ErsItems.COOKED_CHLAMYDOSELACHOIDES.get(), "Cooked Acanthodii");
        add(ErsItems.CHLAMYDOSELACHOIDES_TOOTH.get(), "Acanthodii Tooth");
        add(ErsItems.SARCOPETERUS.get(), "Sarcopterus");
        add(ErsItems.COOKED_SARCOPETERUS.get(), "Cooked Sarcopterus");
        add(ErsItems.SAEVUS_MEAT.get(), "Saevus Meat");
        add(ErsItems.COOKED_SAEVUS_MEAT.get(), "Cooked Saevus Meat");
        add(ErsItems.CHLAMYDOSELACHOIDES_TOOTH_SWORD.get(), "Acanthodii Tooth Sword");
        add(ErsItems.DRAGON_BONE.get(), "Dragon Bone");
        add(ErsItems.DRAGON_BONE_FLUTE.get(), "Dragon Bone Flute");
        add(ErsItems.SOUL_FLUTE.get(), "Soul Flute");
        add("soul.ers.use", "Right-click to open your collection");
        add("soul.ers.capture", "Right-click your pet to store it. Its body will vanish.");
        add("soul.ers.saved", "Stored %s");
        add("soul.ers.unavailable", "This soul cannot return right now.");
        add("soul.ers.empty", "No souls yet");
        add("soul.ers.hint", "Right-click your pet");
        add("soul.ers.level", "Level %s");
        add("soul.ers.star", "Add to favorites");
        add("soul.ers.unstar", "Remove from favorites");
        add("soul.ers.wait", "Wait %ss");
        add("soul.ers.rename", "%s · Double-click to rename");
        add("soul.ers.gear", "Open inventory");
        add("soul.ers.no_gear", "This creature has no inventory");
        add("soul.ers.quick", "Set as quick summon");
        add("soul.ers.unquick", "Clear quick summon");
        add("soul.ers.quick_hint", "Sneak and right-click the ground to quick summon");
        add("soul.ers.no_quick", "Choose a quick summon in the creature details first");
        add("soul.ers.release", "Release permanently after 10 minutes online");
        add("soul.ers.cancel_release", "Click again to cancel release");
        add("soul.ers.released", "Soul released and removed from the flute");
        add("soul.ers.upgrade", "Raise soul level by 1 for 1 taming level");
        add("soul.ers.balance", "Taming levels left: %s");
        add("soul.ers.bonus", "Every 5 levels: +1 max health, +0.1 damage");
        add("commands.ers.refresh_quests", "Refreshed %s quests. Kept %s with unclaimed rewards.");
        add("commands.ers.taming_level", "%s has %s taming levels");
        add(ErsItems.ACICULABULAR.get(), "Argentirhynchus");
        add(ErsItems.COOKED_ACICULABULAR.get(), "Cooked Argentirhynchus");
        add(ErsItems.LABIUM.get(), "Labium");
        add(ErsItems.COOKED_LABIUM.get(), "Cooked Labium");
        add(ErsItems.PLANIDENS.get(), "Planidens");
        add(ErsItems.COOKED_PLANIDENS.get(), "Cooked Planidens");
        add(ErsItems.LONGICOLLIS.get(), "Longicollis");
        add(ErsItems.COOKED_LONGICOLLIS.get(), "Cooked Longicollis");
        add(ErsItems.DINOSAURIFORMIS_MEAT.get(), "Dinosauriformis Meat");
        add(ErsItems.COOKED_DINOSAURIFORMIS_MEAT.get(), "Cooked Dinosauriformis Meat");
        add(ErsItems.ANTIQUUS_MEAT.get(), "Antiquus Meat");
        add(ErsItems.COOKED_ANTIQUE_MEAT.get(), "Cooked Antiquus Meat");
        add(ErsItems.BRACHYPTERUS_MEAT.get(), "Brachypterus Meat");
        add(ErsItems.COOKED_BRACHYPTERUS_MEAT.get(), "Cooked Brachypterus Meat");
        add(ErsItems.PTEROCHIRUS_DUX_MEAT.get(), "Dux Meat");
        add(ErsItems.COOKED_PTEROCHIRUS_DUX_MEAT.get(), "Cooked Dux Meat");
        add(ErsItems.DRAGON_CLAW_HARPOON.get(), "Dragon Claw Harpoon");
        add(ErsItems.TOURNIQUET.get(), "Tourniquet");
        add("config.jade.plugin_ers.age", "Show Tamable Age");
        add("config.jade.plugin_ers.food", "Show Tamable Hunger");
        add("config.jade.plugin_ers.hatch", "Show Egg Hatching Progress");
        add("config.jade.plugin_oasis.gender", "Show Creature Gender");
        add("tooltip.ers.age", "Age: %d days");
        add("tooltip.ers.food", "Hunger: %f");
        add("tooltip.ers.hatch", "Hatch Progress: %d%%");
        add("tooltip.oasis.gender.male", "§bMale");
        add("tooltip.oasis.gender.female", "§dFemale");
        add("ers.command.sit", "Siting now");
        add("ers.command.stand", "Standing now");
        add("ers.command.follow", "Following now");
        add("ers.taming.dinosauriformis.wait", "Dinosauriformis doesn't want to eat right now");
        add("ers.taming.dinosauriformis.tip", "Dinosauriformis wants to eat %s");
        add("commands.ers.age.success", "Set %s's age to %d days");
        add("commands.ers.age.failed", "%s is not a valid target, cannot set age.");
        add("commands.ers.elite.success", "Set %s to elite.");
        add("commands.ers.elite.failed", "%s is not a valid target, cannot set elite.");
        add("death.attack.bleeding", "%s bled to death");
        add("death.attack.bleeding.player", "%1$s died from bleeding while fighting %2$s");
        add(ErsMobEffects.BLEEDING.get(), "Bleeding");
        add(ErsMobEffects.COMFORT.get(), "Comfort");
        add(ErsMobEffects.FRACTURE.get(), "Fracture");

        addAdvancement("enter_world", "Enter the World", "Welcome to the world of Ecological Replenishment Station.");
        addAdvancement("swamp_dragon_egg", "Obtain a SwampDragon Egg", "Put it in an artificial nest to hatch it.");
        addAdvancement("tame_swamp_dragon", "Tame a SwampDragon", "feed it fish to raise it.");
        addAdvancement("saevus_egg", "Obtain a Terridensaurus Egg", "Put it in an artificial nest to hatch it.");
        addAdvancement("tame_saevus", "Tame a Terridensaurus Saevus", "feed it meat to raise it.");
        addTooltip(ErsItems.CLOVER.get(), "A symbol of good fortune. Grants the rider the Luck effect while mounted.");
        addTooltip(ErsItems.BULLY_STICK.get(), "A sturdy chew toy. Enhances the mount's bite attack when equipped.");
        addTooltip(
                ErsItems.SCRATCHING_BOARD.get(),
                "A rough scratching surface. Enhances the mount's claw attack when equipped.");
        addTooltip(
                ErsItems.RIDING_GUIDE.get(),
                "A comprehensive manual on proper riding technique. Grants immunity to most direct attacks while mounted.");
        addTooltip(ErsItems.RIDING_GUIDE.get(), "open", "Right-click to open the field guide");
        addRidingGuide();
        addTooltip(
                ErsItems.DRIED_FISH.get(),
                "§ePiscivores Only§r Salted fish jerky. Consumes one fish every 10s to automatically restore hunger and health.");
        addTooltip(
                ErsItems.BAIT_BOX.get(),
                "§ePiscivores Only§r A container full of fragrant bait. Increases fishing success rate when mounted.");

        add("ers.tamable.missing", "§cSeems Like your pet is not loading or missing, Last Tracking Location: %s");

        //
        add("itemGroup.oasis_group", "Oasis");
        add(OasisEntities.TUBUNASUS_DUROVELA.get(), "Tubunasus durovela");
        add(OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(), "Tubunasus clyderotunda");
        add(OasisEntities.PYGOPODUS_ANNULATUM.get(), "Pygopodus annulatum");
        add(OasisEntities.IMPERIOVENATOR_REGIUS.get(), "Imperiovenator regius");
        add(OasisEntities.UNGULA_CRISTOCORNUS.get(), "Ungula Cristocornus");
        add("item.minecraft.potion.effect.embryo_healing", "Embryo Healing");
        add("item.minecraft.splash_potion.effect.embryo_healing", "Splash Embryo Healing");
        add("item.minecraft.lingering_potion.effect.embryo_healing", "Lingering Embryo Healing");
        add(OasisItems.TUBUNASUS_DUROVELA_SPAWN_EGG.get(), "Tubunasus durovela Spawn Egg");
        add(OasisItems.TUBUNASUS_CLYDEROTUNDA_SPAWN_EGG.get(), "Tubunasus clyderotunda Spawn Egg");
        add(OasisItems.PYGOPODUS_ANNULATUM_SPAWN_EGG.get(), "Pygopodus annulatum Spawn Egg");
        add(OasisItems.IMPERIOVENATOR_REGIUS_SPAWN_EGG.get(), "Imperiovenator regius Spawn Egg");
        add(OasisItems.UNGULA_CRISTOCORNUS_SPAWN_EGG.get(), "Ungula Cristocornus Spawn Egg");
        add(OasisItems.CRISTOCORNUS_SADDLE.get(), "Cristocornus Saddle");
        add(OasisItems.TUBUNASUS_DUROVELA_LARGE_BUCKET.get(), "Durovela Large Bucket");
        add(OasisItems.TUBUNASUS_SADDLE.get(), "Tubunasus Saddle");
        add(OasisItems.HORSESHOE.get(), "Horseshoe");
        add(OasisItems.BONE.get(), "??? Bone");
        add(OasisItems.HEART.get(), "??? Heart");
        add(OasisItems.INTESTINES.get(), "??? Intestines");
        add(OasisItems.LEATHER.get(), "??? Leather");
        add(OasisItems.LIVER.get(), "??? Liver");
        add(OasisItems.LUNG.get(), "??? Lung");
        add(OasisItems.EMBRYO.get(), "??? Embryo");
        add(OasisItems.COOKED_LUNG.get(), "Cooked ??? Lung");
        add(OasisItems.KIDNEY.get(), "??? Kidney");
        add(OasisItems.COOKED_KIDNEY.get(), "Cooked ??? Kidney");
        add(OasisItems.ANNULATUM.get(), "Annulatum Meat");
        add(OasisItems.TUBUNASUS_MEAT.get(), "Tubunasus Meat");
        add(OasisItems.COOKED_ANNULATUM.get(), "Cooked Annulatum Meat");
        add(OasisItems.TEASELGOURD.get(), "Teaselgourd");
        add(OasisItems.CUDMILK.get(), "Cudmilk");
        add(OasisItems.EMPTY_MILK_BOTTLE.get(), "Empty Milk Bottle");
        add(OasisItems.DUROVELA_SPECIMEN.get(), "Durovela Specimen");
        add(OasisItems.CLYDEROTUNDA_SPECIMEN.get(), "Clyderotunda Specimen");
        add(OasisMobEffects.APHRODISIAC.get(), "Aphrodisiac");
        add(OasisMobEffects.BREATH_HOLD.get(), "BreathHold");
    }

    private void addRidingGuide() {
        add("gui.ers.riding_guide", "Field Guide");
        add("gui.ers.riding_guide.intro", "Hover to preview a creature. Click to read its entry and scroll to turn pages.");
        add("gui.ers.riding_guide.ers", "Ecological Replenishment Station");
        add("gui.ers.riding_guide.oasis", "Oasis");
        add("gui.ers.riding_guide.index", "Back to index");
        add("gui.ers.riding_guide.track.start", "Locate a wild creature (costs 1 taming level)");
        add("gui.ers.riding_guide.track.insufficient", "You need 1 taming level to search");
        add("gui.ers.riding_guide.track.stop", "Click to stop tracking");
        add("gui.ers.riding_guide.track.searching", "Searching for habitat. Click to cancel.");
        add("gui.ers.riding_guide.track.habitat", "Distant habitat marked");
        add("gui.ers.riding_guide.track.wild", "Tracking a wild creature");
        add("gui.ers.riding_guide.track.cancelled", "Tracking cancelled");
        add("gui.ers.riding_guide.track.arrived", "The creature is nearby");
        add("gui.ers.riding_guide.track.locked", "Compass locked. Reach taming level %s to unlock. Personal best: %s");
        add("gui.ers.riding_guide.track.lost", "The creature is gone or has been tamed. Refunded 1 taming level");
        add("gui.ers.riding_guide.track.no_habitat", "No natural habitat in this dimension. Refunded 1 taming level");
        add("gui.ers.riding_guide.track.not_found", "No suitable biome in search range. Refunded 1 taming level");
        add("gui.ers.riding_guide.track.spawn_failed", "No suitable spawn location found. Refunded 1 taming level");
        add("gui.ers.riding_guide.track.disabled", "Mob spawning is disabled. Refunded 1 taming level");
        add("gui.ers.riding_guide.track.unavailable", "Species not registered on the server");
        add("gui.ers.riding_guide.form.baby", "Juvenile");
        add("gui.ers.riding_guide.form.adult", "Adult");
        add("gui.ers.riding_guide.form.elite", "Elite");
        add("gui.ers.riding_guide.form.female", "Female");
        add("gui.ers.riding_guide.form.male", "Male");
        add("gui.ers.riding_guide.spawn", "Where to find it");
        add("gui.ers.riding_guide.taming", "Taming and feeding");
        add("gui.ers.riding_guide.riding", "Riding and saddles");
        add("gui.ers.riding_guide.habits", "Habits");
        add("gui.ers.riding_guide.skills", "Abilities");

        GuideText.add(this::add, ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.getId(),
                "All ocean biomes, within 19 blocks below sea level.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "A solitary hunter that goes after squid and picks up the trail of wounded animals.",
                "It tracks bleeding creatures of other species and inflicts fresh bleeding with its bite. Wait for bleeding to stop before diving.");

        GuideText.add(this::add, ErsEntities.AQUICORNIS_DINOSAURIFORMIS.getId(),
                "Swamps, mangrove swamps and beaches.",
                "Start with Fruit Feed. Wait between requests and match three in all, or just one before day 1. It accepts Fruit, Fish, Worm, Vegetable and Hay Feed once tame.",
                "Ride at 10 days with a Dinosauriformis Saddle.",
                "It moves between shallows and dry land. Its owner can carry it across dry stretches in a large water bucket.",
                "Strike ahead with its horns or jump to clear the bank.");

        GuideText.add(this::add, ErsEntities.ARGENTUMNISCUS_ACICULAULAR.getId(),
                "Upper waters of all oceans, in groups of two to four.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "Once a leader emerges, the other fish follow its course. Watch the front of the school to see where it will turn.",
                "The leader steers the school away from danger. These fish have no active attack.");

        GuideText.add(this::add, ErsEntities.BENTHOSUCHUS_PLANIDENS.getId(),
                "Rivers, swamps and mangrove swamps.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "It hunts Gladius, Gustatus and Convergens. Use a large water bucket to move it and keep its prey in a separate pool.",
                "It clamps down on prey, holding it still while it bites repeatedly.");

        GuideText.add(this::add, ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.getId(),
                "Savannas, in groups of three to five.",
                "Vegetable Feed or Hay Feed has a one-in-three chance to tame it. Keep using either feed after taming.",
                "Ride at 10 days with a Cristatodromeus Brachypterus Saddle.",
                "It rests at night. When ridden near a predator, it can sprint without spending stamina.",
                "Jump over obstacles or kick nearby enemies. Falls of less than six blocks cause no fall damage.");

        GuideText.add(this::add, ErsEntities.DENTISAURUS_LONGIROSTRIS.getId(),
                "Swamps and mangrove swamps, often near the water's edge.",
                "Only hatchlings under one day old can be tamed. Each Fish Feed has a one-in-three chance. Once tame, it eats fish or Fish Feed.",
                "Ride at 20 days with a SwampDragon Saddle.",
                "It pursues fish underwater and can chase prey onto land. Its bite changes with swimming speed and depth.",
                "Bites, turning sweeps and chained strikes cause bleeding. A leaping attack can knock down prey. It can also catch fish in water.");

        GuideText.add(this::add, ErsEntities.ECHINOMORPHUS_CONVERGENS.getId(),
                "All oceans and mangrove swamps.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "Small groups drift together. Shell colors vary. It does not pursue swimmers, but give its spines room.",
                "Touching its spines or striking it up close can hurt you. Use a water bucket to collect it.");

        GuideText.add(this::add, ErsEntities.EOSUCHOSAURUS_ANTIQUUS.getId(),
                "Plains, savannas, deserts and badlands.",
                "Before day 1 or below 40%% health, offer raw chicken, beef, pork, mutton or Meat Feed. Each try has a one-in-three chance. It also eats fish and rotten flesh after taming.",
                "Ride at 10 days with an Antiquus Saddle.",
                "A hunter that follows and defends its owner. Feeding a healthy wild adult will not tame it.",
                "Both the forward bite and turning strike cause bleeding. Turn and strike when a pursuer gets behind you.");

        GuideText.add(this::add, ErsEntities.LATIMERIA_PERCOIDES.getId(),
                "Coastal waters along beaches, swamps and mangrove swamps.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "Several may share a stretch of water. They flop on land, so carry them in water buckets.",
                "No active attack. Once released, they stay in the world even when players move far away.");

        GuideText.add(this::add, ErsEntities.LATIMERIA_SUCHOMIMUS.getId(),
                "Rivers, swamps and mangrove swamps.",
                "Raw mutton or raw beef gives a one-in-three chance to tame it. Feed it raw or cooked meat and fish afterward.",
                "Cannot be ridden.",
                "Wild individuals attack players and other animals. Tamed ones turn on monsters and make good waterside guards.",
                "It locks its jaws around prey, immobilizing it and dealing repeated damage. A trapped victim cannot steer it.");

        GuideText.add(this::add, ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.getId(),
                "Rivers, swamps and mangrove swamps.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "Look close to the riverbed for a small bottom feeder. A puff of sediment often gives it away.",
                "It settles on the bottom and stirs up particles as it feeds. It has no active attack.");

        GuideText.add(this::add, ErsEntities.MANDGEMARE_LABIUM.getId(),
                "Swamps and mangrove swamps.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "Colors, markings and tail shapes vary. Two males may approach one another for a contest.",
                "Males compare strength in a face-off. The loser avoids another contest for a while.");

        GuideText.add(this::add, ErsEntities.PLESIOCHELYS_LONGICOLLIS.getId(),
                "Rivers, swamps and mangrove swamps.",
                "Lure it with fish or Fish Feed. Each feeding has a one-in-three chance to tame it. Both foods work afterward.",
                "Cannot be ridden.",
                "It basks on well-lit banks and retreats to water if a stranger approaches without food. Tamed turtles can sit or follow.",
                "Basking grants Comfort to nearby tameable mod creatures within 16 blocks. Several turtles can raise the effect to level III.");

        GuideText.add(this::add, ErsEntities.PTEROCHIRUS_DUX.getId(),
                "Savanna plateaus. Look for young near adults.",
                "Offer Meat Feed or Fish Feed once before day 20. Wild adults cannot be tamed. Both feeds work for adults in your care.",
                "Ride at 20 days with a Dux Saddle.",
                "Young seek out adults. On long flights, watch the stamina gauge while hovering or sprinting.",
                "Use the jump action again in midair to fly. Hover, accelerate or attack a nearby target.");

        GuideText.add(this::add, ErsEntities.REMIPES_SICARIUS.getId(),
                "Upper waters of all oceans, usually alone.",
                "Offer fish for a one-in-three chance to tame it. Afterward, it accepts fish only from its owner.",
                "Cannot be ridden.",
                "Wild ones attack swimmers. A tame one follows and fights alongside its owner, who can carry it in a water bucket.",
                "Its sickle-like limbs strike at close range. A hit can pull a player out of a boat.");

        GuideText.add(this::add, ErsEntities.TACHYCARIS_GUSTATUS.getId(),
                "Beaches, mangrove swamps, warm oceans, lukewarm oceans and deep lukewarm oceans.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "It swims in shallow water and flees danger. A water bucket lets you carry it safely.",
                "Use an empty hand to tip it over for two seconds. Its armor drops from 8 to 4 until it rights itself.");

        GuideText.add(this::add, ErsEntities.TACHYPLEUS_GLADIUS.getId(),
                "Swamps and mangrove swamps, in groups of two to four.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "It waits on the bottom for prey to come close. A motionless one may be ready to spring.",
                "It resists knockback while waiting, then strikes from ambush. Close attacks can trigger damage from its spines.");

        GuideText.add(this::add, ErsEntities.TERRIDENSAURUS_SAEVUS.getId(),
                "Savannas, usually alone.",
                "Only hatchlings under one day old can be tamed. Meat Feed gives a one-in-three chance. Later, offer Meat Feed or raw or cooked meat and fish.",
                "Ride at 20 days with a Saevus Saddle.",
                "Wild adults hunt players and animals. Ordinary meat satisfies hunger but cannot tame a hatchling.",
                "Bites and heavy strikes cause bleeding and have a 33%% chance to fracture bones. Roar for 30 seconds of resistance or turn and sweep to weaken nearby foes.");

        GuideText.add(this::add, OasisEntities.CAERULEUS.getId(),
                "Plains, sunflower plains and all badlands. Look on well-lit grass, red sand or terracotta.",
                "One carrot or beetroot tames it. Use the same foods for breeding.",
                "Cannot be ridden.",
                "Groups of three to five keep clear of strangers. Hold a favorite food to coax them closer.",
                "Sneak and interact to pick up your pet. Use it on the ground to distract nearby pursuers for 30 seconds.");

        GuideText.add(this::add, OasisEntities.IMPERIOVENATOR_REGIUS.getId(),
                "Badlands. A male and a female appear together, sometimes with a single youngster.",
                "Only young can be tamed. Give Cudmilk five times, waiting about 60 seconds between feeds. Tamed animals eat raw or cooked Annulatum Meat.",
                "Ride a tame adult without a saddle.",
                "It hunts Tubunasus. Calm a wild adult with Tubunasus Meat, then offer Annulatum Meat while it is satisfied to encourage breeding.",
                "Bite or turn and strike. A leaping grapple spends stamina to keep prey bleeding. Roaring briefly replenishes stamina. Raise the sail to recover stamina faster.");

        GuideText.add(this::add, OasisEntities.KUIYUS_ICHTHYOIDES.getId(),
                "Warm oceans, within 19 blocks below sea level.",
                "Cannot be tamed. No special feed.",
                "Cannot be ridden.",
                "A lone squid hunter in warm water. It flops on land and can be carried in a water bucket.",
                "It detects bleeding creatures of other species and rushes in with a bite that causes bleeding. Leave the water to break its pursuit.");

        GuideText.add(this::add, OasisEntities.PTEROCURSOR_XIANLUO.getId(),
                "Deserts and all badlands, on sunlit sand or terracotta.",
                "Offer a captured Caeruleus. Each attempt has a one-in-three chance to tame it. No prepared feed is needed.",
                "Cannot be ridden.",
                "It hunts in packs. Hitting a wild one alerts its neighbors. A tame one can sit or follow.",
                "It leaps onto prey on land, clings and bites to inflict bleeding, then retreats. Water interrupts the pounce.");

        GuideText.add(this::add, OasisEntities.PYGOPODUS_ANNULATUM.getId(),
                "Plains, in groups of three to five among the grass.",
                "Cannot be tamed. It grazes on short and tall grass without player feeding.",
                "Cannot be ridden.",
                "It avoids approaching players and sprints when startled. Keep your distance to watch it graze.",
                "Moving adults have a one-in-four chance to dodge damage. The advantage disappears when they stand still.");

        GuideText.add(this::add, OasisEntities.TUBUNASUS_CLYDEROTUNDA.getId(),
                "Plains, snowy plains, savannas, deserts and badlands.",
                "Give an adult wheat, then mount empty-handed while hearts show. Taming has a 5%% chance each second. Retry if bucked off. Feed carrots, beetroot or potatoes afterward.",
                "Ride and steer a tame adult without a saddle.",
                "Young follow their parents and the herd travels behind a leader. A startled animal can alert the herd.",
                "Basic attacks and sprinting tramples inflict one stack of Bleeding. Repeated hits do not add stacks. Thrash or turn for a double hit. Stop sprinting before turning to strike.");

        GuideText.add(this::add, OasisEntities.TUBUNASUS_DUROVELA.getId(),
                "Beaches, in groups of two to four.",
                "Give an adult Teaselgourd, then mount empty-handed while hearts show. Taming has a 5%% chance each second. Retry if bucked off. Feed carrots, beetroot or potatoes afterward.",
                "Equip a Tubunasus Saddle to steer. It carries two riders.",
                "Herds follow a leader between shore and water. Raise the sail to swim faster or lower it to sprint faster on land.",
                "Strike forward, turn for a double hit or thrash. A sustained charge can fracture bones when it tramples a target.");

        GuideText.add(this::add, OasisEntities.UNGULA_CRISTOCORNUS.getId(),
                "Plains and deserts, in groups of three to five.",
                "Breed wild adults with flowers. Only offspring can be tamed, with a one-in-three chance per flower. Avoid wither roses. Feed flowers afterward. Cudmilk speeds up growth.",
                "Equip a tame, fully grown offspring with a Cristocornus Saddle to steer.",
                "Flowers draw it close. Sneak and interact with both hands empty on dry ground to have a tame adult sit or stand.",
                "Hold jump to charge and release to leap. Longer charges give higher jumps, reaching full power in about one second.");
    }

    private void addAdvancement(String name, String title, String desc) {
        add("advancements." + EcologicalReplenishmentStation.MODID + "." + name + ".title", title);
        add("advancements." + EcologicalReplenishmentStation.MODID + "." + name + ".desc", desc);
    }

    private void addTooltip(Item item, String translation) {
        var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        if (key != null) add("tooltip." + key.getNamespace() + "." + key.getPath(), translation);
    }

    private void addTooltip(Item item, String suffix, String translation) {
        var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        if (key != null) add("tooltip." + key.getNamespace() + "." + key.getPath() + "." + suffix, translation);
    }
}
