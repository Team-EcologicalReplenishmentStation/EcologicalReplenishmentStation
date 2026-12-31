package cn.aurorian.oasis.data;

import cn.aurorian.oasis.Oasis;
import cn.aurorian.oasis.init.OasisBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class OasisLanguageProvider extends LanguageProvider {
    private final boolean chinese;

    public OasisLanguageProvider(PackOutput output, boolean chinese) {
        super(output, Oasis.MODID, chinese ? "zh_cn" : "en_us");
        this.chinese = chinese;
    }

    @Override
    public String getName() {
        return "Oasis tree languages: " + (chinese ? "zh_cn" : "en_us");
    }

    @Override
    protected void addTranslations() {
        add("entity.oasis.kuiyus_ichthyoides", chinese ? "魁蝓" : "Kuiyus ichthyoides");
        add("item.oasis.kuiyus_ichthyoides_spawn_egg", chinese ? "魁蝓刷怪蛋" : "Kuiyus ichthyoides Spawn Egg");
        add("item.oasis.kuiyus_ichthyoides_bucket", chinese ? "魁蝓桶" : "Bucket of Kuiyus ichthyoides");
        add("entity.oasis.caeruleus", chinese ? "蓝耳跀" : "Caeruleus");
        add("item.oasis.caeruleus", chinese ? "蓝耳跀" : "Caeruleus");
        add("item.oasis.caeruleus_baby", chinese ? "蓝耳跀幼崽" : "Caeruleus Kit");
        add("item.oasis.caeruleus_spawn_egg", chinese ? "蓝耳跀刷怪蛋" : "Caeruleus Spawn Egg");
        add("entity.oasis.pterocursor_xianluo", chinese ? "暹罗驰㝐" : "Pterocursor xianluo");
        add("item.oasis.pterocursor_xianluo_spawn_egg", chinese ? "暹罗驰㝐刷怪蛋" : "Pterocursor xianluo Spawn Egg");
        add("tooltip.oasis.caeruleus", chinese ? "右键地面释放，吸引附近追击你的生物，持续30秒" : "Use on ground to distract nearby pursuers for 30 seconds");
        add("tooltip.oasis.caeruleus_baby", chinese ? "在玩家背包中累计成长20分钟后变为成年蓝耳跀" : "Matures after 20 minutes in a player inventory");
        add("tooltip.oasis.caeruleus_growth", chinese ? "距离成年约 %s 分钟" : "About %s minutes until mature");
        add("biome.oasis.giant_umbrella_tree_forest", chinese ? "巨型伞树林" : "Giant Umbrella-Tree Forest");
        add("structure.oasis.leaning_umbrella_tree", chinese ? "倾斜伞树" : "Leaning Umbrella-Tree");
        add("structure.oasis.hollow_umbrella_tree", chinese ? "空心伞树" : "Hollow Umbrella-Tree");
        add("structure.oasis.main_umbrella_tree", chinese ? "主伞树" : "Main Umbrella-Tree");
        add(OasisBlocks.UMBRELLA_TREE.get(), chinese ? "伞树树皮" : "Umbrella-Tree Bark");
        add(OasisBlocks.UMBRELLA_TREE_WOOD.get(), chinese ? "伞树树木" : "Umbrella-Tree Wood");
        add(OasisBlocks.UMBRELLA_TREE_LEAVES.get(), chinese ? "伞树树叶" : "Umbrella-Tree Leaves");
    }
}
