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

public class ErsChineseLanguageProvider extends LanguageProvider {
    public ErsChineseLanguageProvider(PackOutput output) {
        super(output, EcologicalReplenishmentStation.MODID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        add("gui.ers.quests", "任务栏");
        add("gui.ers.quests.level", "驯养等级 %s");
        add("gui.ers.quests.hunt", "狩猎");
        add("gui.ers.quests.observe", "观察");
        add("gui.ers.quests.feed", "喂食");
        add("gui.ers.quests.hatch", "孵化");
        add("gui.ers.quests.breed", "繁育");
        add("gui.ers.quests.hunt.detail", "击杀一只%s");
        add("gui.ers.quests.observe.detail", "连续瞄准同一只%s 3 秒");
        add("gui.ers.quests.feed.detail", "给%s喂食相应的饲料或食物");
        add("gui.ers.quests.hatch.detail", "将%s的蛋放入人工巢穴");
        add("gui.ers.quests.breed.detail", "成功繁育一次%s");
        add("gui.ers.quests.done", "任务达成 · %s %s");
        add("gui.ers.quests.reward", "奖励为 1 级驯养等级和 1 份随机物品");
        add("gui.ers.quests.claim", "点击对勾领取 1 级驯养等级和随机物品");
        add("gui.ers.quests.wait", "本行刷新冷却剩余 %s:%s（仅在线计时）");
        add("gui.ers.quests.claim_first", "请先领取奖励再刷新");
        add("gui.ers.quests.claimed", "已结算");
        add(ErsItems.SWAMP_DRAGON_SADDLE.get(), "泽龙鞍");
        add(ErsItems.DINOSAURIFORMIS_SADDLE.get(), "水角龙鞍");
        add(ErsItems.SAEVUS_SADDLE.get(), "恐齿龙鞍");
        add(ErsItems.ANTIQUUS_SADDLE.get(), "始鳄龙鞍");
        add(ErsItems.DUX_SADDLE.get(), "领航蝠翼龙鞍");
        add(ErsItems.CRISTATODROMEUS_BRACHYPTERUS_SADDLE.get(), "短翅冠龙鞍");
        add(ErsEntities.DENTISAURUS_LONGIROSTRIS.get(), "裳尾泽龙");
        add(ErsEntities.AQUICORNIS_DINOSAURIFORMIS.get(), "水角龙");
        add(ErsEntities.LATIMERIA_PERCOIDES.get(), "肉鳍鳜");
        add(ErsEntities.LATIMERIA_SUCHOMIMUS.get(), "肉鳍鳄䲢");
        add(ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.get(), "大攀鳅");
        add(ErsEntities.ARGENTUMNISCUS_ACICULAULAR.get(), "银光鱵鳕");
        add(ErsEntities.MANDGEMARE_LABIUM.get(), "迷宫宝石鲷");
        add(ErsEntities.BENTHOSUCHUS_PLANIDENS.get(), "平齿恐鰧");
        add(ErsEntities.TACHYPLEUS_GLADIUS.get(), "匕首鲎");
        add(ErsEntities.TACHYCARIS_GUSTATUS.get(), "鲜美鲎虾");
        add(ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.get(), "绞口棘鱼");
        add(ErsEntities.EOSUCHOSAURUS_ANTIQUUS.get(), "始鳄龙");
        add(ErsEntities.TERRIDENSAURUS_SAEVUS.get(), "恐齿龙");
        add(ErsEntities.ECHINOMORPHUS_CONVERGENS.get(), "伪海胆");
        add(ErsEntities.PTEROCHIRUS_DUX.get(), "领航蝠翼龙");
        add(ErsEntities.REMIPES_SICARIUS.get(), "巨镰桨足虫");
        add(ErsEntities.PLESIOCHELYS_LONGICOLLIS.get(), "长颈龟龙");
        add(ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.get(), "短翅冠龙");
        add(ErsEntities.DRAGON_CLAW_HARPOON.get(), "龙爪鱼叉");
        add(ErsItems.DENTISAURUS_LONGIROSTRIS_SPAWN_EGG.get(), "泽龙生成蛋");
        add(ErsItems.AQUICORNIS_DINOSAURIFORMIS_SPAWN_EGG.get(), "水角龙生成蛋");
        add(ErsItems.LATIMERIA_PERCOIDES_SPAWN_EGG.get(), "肉鳍鳜生成蛋");
        add(ErsItems.TACHYPLEUS_GLADIUS_SPAWN_EGG.get(), "匕首鲎生成蛋");
        add(ErsItems.TACHYCARIS_GUSTATUS_SPAWN_EGG.get(), "鲜美鲎虾生成蛋");
        add(ErsItems.CHLAMYDOSELACHOIDES_SPAWN_EGG.get(), "绞口棘鱼生成蛋");
        add(ErsItems.LATIMERIA_SUCHOMIMUS_SPAWN_EGG.get(), "肉鳍鳄䲢生成蛋");
        add(ErsItems.TERRIDENSAURUS_SAEVUS_SPAWN_EGG.get(), "恐齿龙生成蛋");
        add(ErsItems.MAGNIDISCUMYZON_SARCOPTERUS_SPAWN_EGG.get(), "大攀鳅生成蛋");
        add(ErsItems.ARGENTUMNISCUS_ACICULAULAR_SPAWN_EGG.get(), "银光鱵鳕生成蛋");
        add(ErsItems.MANDGEMARE_LABIUM_SPAWN_EGG.get(), "迷宫宝石鲷生成蛋");
        add(ErsItems.BENTHOSUCHUS_PLANIDENS_SPAWN_EGG.get(), "平齿恐鰧生成蛋");
        add(ErsItems.EOSUCHOSAURUS_ANTIQUUS_SPAWN_EGG.get(), "始鳄龙生成蛋");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_SPAWN_EGG.get(), "伪海胆生成蛋");
        add(ErsItems.PTEROCHIRUS_DUX_SPAWN_EGG.get(), "领航蝠翼龙生成蛋");
        add(ErsItems.REMIPES_SICARIUS_SPAWN_EGG.get(), "巨镰桨足虫生成蛋");
        add(ErsItems.PLESIOCHELYS_LONGICOLLIS_SPAWN_EGG.get(), "长颈龟龙生成蛋");
        add(ErsItems.CRISTATODROMEUS_BRACHYPTERUS_SPAWN_EGG.get(), "短翅冠龙生成蛋");
        add(ErsCreativeTab.ERS_TAB.get().getDisplayName().getString(), "生态补给站");
        add(ErsKeyBindings.DIVE_KEY.getName(), "坐骑 下潜");
        add(ErsKeyBindings.ATTACK_KEY.getName(), "攻击技能");
        add(ErsKeyBindings.ATTACK2_KEY.getName(), "处决技能");
        add(ErsKeyBindings.ATTACK3_KEY.getName(), "特殊攻击技能");
        add(ErsKeyBindings.ATTACK4_KEY.getName(), "转向攻击技能");
        add(ErsKeyBindings.CATEGORY, "生态补给站");
        add(ErsItems.DENTISARUS_LONGIROSTRIS_LARGE_BUCKET.get(), "泽龙大桶");
        add(ErsItems.AQUICORNIS_DINOSAURIFORMIS_LARGE_BUCKET.get(), "水角龙大桶");
        add(ErsItems.CHLAMYDOSELACHOIDES_LARGE_BUCKET.get(), "绞口棘鱼大桶");
        add(ErsItems.SUCHOMIMUS_LARGE_BUCKET.get(), "肉鳍鳄䲢大桶");
        add(ErsItems.SARCOPTERUS_BUCKET.get(), "大攀鳅桶");
        add(ErsItems.PERCH_BUCKET.get(), "肉鳍鳜桶");
        add(ErsItems.TACHYPLEUS_GLADIUS_BUCKET.get(), "匕首鲎桶");
        add(ErsItems.TACHYCARIS_GUSTATUS_BUCKET.get(), "鲜美鲎虾桶");
        add(ErsItems.ACICULABULAR_BUCKET.get(), "银光鱵鳕桶");
        add(ErsItems.LABIUM_BUCKET.get(), "迷宫宝石鲷桶");
        add(ErsItems.BENTHOSUCHUS_PLANIDENS_LARGE_BUCKET.get(), "平齿恐鰧大桶");
        add(ErsItems.PLESIOCHELYS_LONGICOLLIS_BUCKET.get(), "长颈龟龙桶");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_BUCKET.get(), "伪海胆桶");
        add(ErsItems.REMIPES_SICARIUS_BUCKET.get(), "巨镰桨足虫桶");
        add(ErsItems.LARGE_BUCKET.get(), "大桶");
        add(ErsItems.LARGE_WATER_BUCKET.get(), "大水桶");
        add(ErsItems.GILDED_HORN.get(), "镶金号角");
        add(ErsItems.FILLED_GILDED_HORN.get(), "填充的镶金号角");
        add(ErsItems.FECES.get(), "粪便");
        add(ErsItems.BONE_FECES.get(), "带骨粪便");
        add(ErsItems.SMALL_FECES.get(), "小型粪便");
        add(ErsItems.LARGE_FECES.get(), "大型粪便");
        add(ErsItems.GLASSES_FECES.get(), "带眼镜粪便");
        add(ErsItems.TEL_FECES.get(), "带电话粪便");
        add(ErsItems.SOUL_CUBE.get(), "灵魂魔方");
        add(ErsBlocks.SWAMP_DRAGON_NEST.get(), "泽龙巢穴");
        add(ErsBlocks.SAEVUS_NEST.get(), "恐齿龙巢穴");
        add(ErsBlocks.DINOSAURIFORMIS_NEST.get(), "水角龙巢穴");
        add(ErsBlocks.ANTIQUUS_NEST.get(), "始鳄龙巢穴");
        add(ErsBlocks.BRACHYPTERUS_NEST.get(), "短翅冠龙巢穴");
        add(ErsBlocks.DUX_NEST.get(), "领航蝠翼龙巢穴");
        add(ErsBlocks.ARTIFICIAL_NEST.get(), "人工巢穴");
        add(ErsBlocks.EQUISETUM.get(), "木贼");
        add(ErsItems.SWAMP_DRAGON_EGG.get(), "泽龙蛋");
        add(ErsItems.DINOSAURIFORMIS_EGG.get(), "水角龙蛋");
        add(ErsItems.SAEVUS_EGG.get(), "恐齿龙蛋");
        add(ErsItems.ANTIQUUS_EGG.get(), "始鳄龙蛋");
        add(ErsItems.BRACHYPTERUS_EGG.get(), "短翅冠龙蛋");
        add(ErsItems.DUX_EGG.get(), "领航蝠翼龙蛋");
        add(ErsItems.SOUL_CUBE_GIFT.get(), "灵魂魔方赐物");
        add(ErsItems.CLOVER.get(), "幸运草");
        add(ErsItems.BAIT_BOX.get(), "鱼饵箱");
        add(ErsItems.BULLY_STICK.get(), "磨牙棒");
        add(ErsItems.SCRATCHING_BOARD.get(), "抓挠板");
        add(ErsItems.DRIED_FISH.get(), "小鱼干");
        add(ErsItems.RIDING_GUIDE.get(), "骑乘指南");
        add(ErsItems.FAST_GROWTH_FEED.get(), "快长饲料");
        add(ErsItems.INSTANT_TAME_FEED.get(), "创造驯服饲料");
        add(ErsItems.ELITE_POTION.get(), "精英药剂");
        add(ErsItems.FISH_FILLET.get(), "鱼段");
        add(ErsItems.COOKED_FISH_FILLET.get(), "熟鱼段");
        add(ErsItems.MEAT_FEED.get(), "肉饲料");
        add(ErsItems.FISH_FEED.get(), "鱼肉饲料");
        add(ErsItems.FRUIT_FEED.get(), "水果饲料");
        add(ErsItems.HAY_FEED.get(), "干草饲料");
        add(ErsItems.VEGETABLE_FEED.get(), "蔬菜饲料");
        add(ErsItems.WORM_FEED.get(), "蠕虫饲料");
        add(ErsItems.PERCH.get(), "肉鳍鳜");
        add(ErsItems.SUCHOMIMUS.get(), "肉鳍鳄䲢");
        add(ErsItems.COOKED_SUCHOMIMUS.get(), "熟肉鳍鳄䲢");
        add(ErsItems.COOKED_PERCH.get(), "熟肉鳍鳜");
        add(ErsItems.HORSESHOE_CRAB_STINGER.get(), "鲎刺");
        add(ErsItems.SWAMP_DRAGON_CLAW.get(), "泽龙尖爪");
        add(ErsItems.FLUORESCENCE_LENS.get(), "荧光晶状体");
        add(ErsItems.SWAMP_DRAGON_MEAT.get(), "泽龙肉");
        add(ErsItems.COOKED_SWAMP_DRAGON_MEAT.get(), "熟泽龙肉");
        add(ErsItems.HORSESHOE_CRAB_MEAT.get(), "鲎肉");
        add(ErsItems.COOKED_HORSESHOE_CRAB_MEAT.get(), "熟鲎肉");
        add(ErsItems.TACHYCARIS_GUSTATUS_MEAT.get(), "鲜美鲎虾肉");
        add(ErsItems.REMIPES_SICARIUS.get(), "生巨镰桨足虫");
        add(ErsItems.COOKED_REMIPES_SICARIUS.get(), "熟巨镰桨足虫");
        add(ErsItems.CHLAMYDOSELACHOIDES.get(), "绞口棘鱼");
        add(ErsItems.COOKED_CHLAMYDOSELACHOIDES.get(), "熟绞口棘鱼");
        add(ErsItems.CHLAMYDOSELACHOIDES_TOOTH.get(), "棘鱼牙齿");
        add(ErsItems.SARCOPETERUS.get(), "大攀鳅");
        add(ErsItems.COOKED_SARCOPETERUS.get(), "熟大攀鳅");
        add(ErsItems.SAEVUS_MEAT.get(), "恐齿龙肉");
        add(ErsItems.COOKED_SAEVUS_MEAT.get(), "熟恐齿龙肉");
        add(ErsItems.ECHINOMORPHUS_CONVERGENS_SHELL.get(), "伪海胆壳");
        add(ErsItems.DRAGON_BONE.get(), "龙骨");
        add(ErsItems.DRAGON_BONE_FLUTE.get(), "龙骨笛");
        add(ErsItems.SOUL_FLUTE.get(), "灵魂笛");
        add("soul.ers.use", "右键打开灵魂图鉴");
        add("soul.ers.capture", "对自己的驯服生物右键收录，原生物会消失");
        add("soul.ers.saved", "已收录 %s");
        add("soul.ers.unavailable", "该灵魂暂时无法召回");
        add("soul.ers.empty", "尚未收录生物");
        add("soul.ers.hint", "右键自己的宠物收录");
        add("soul.ers.level", "等级 %s");
        add("soul.ers.star", "收藏并置顶");
        add("soul.ers.unstar", "取消收藏");
        add("soul.ers.wait", "冷却 %s秒");
        add("soul.ers.rename", "%s · 双击改名");
        add("soul.ers.gear", "打开背包");
        add("soul.ers.no_gear", "该生物没有背包");
        add("soul.ers.quick", "设为快捷召唤生物");
        add("soul.ers.unquick", "取消快捷召唤");
        add("soul.ers.quick_hint", "蹲下右键地面快捷召唤");
        add("soul.ers.no_quick", "请先在生物详情中设置快捷召唤");
        add("soul.ers.release", "放生：倒计时 10 分钟后永久删除此灵魂");
        add("soul.ers.cancel_release", "再次点击取消放生");
        add("soul.ers.released", "已放生，灵魂已从灵魂笛中移除");
        add("soul.ers.upgrade", "灵魂升 1 级，消耗 1 级驯养等级");
        add("soul.ers.balance", "剩余驯养等级 %s");
        add("soul.ers.bonus", "每 5 级增加 1 点最大生命值和 0.1 点攻击力");
        add("commands.ers.refresh_quests", "已刷新 %s 条任务，保留 %s 条待领奖任务");
        add("commands.ers.taming_level", "%s 的驯养等级为 %s");
        add(ErsItems.ACICULABULAR.get(), "银光鱵鳕");
        add(ErsItems.COOKED_ACICULABULAR.get(), "熟银光鱵鳕");
        add(ErsItems.LABIUM.get(), "迷宫宝石鲷");
        add(ErsItems.COOKED_LABIUM.get(), "熟迷宫宝石鲷");
        add(ErsItems.PLANIDENS.get(), "平齿恐鰧");
        add(ErsItems.COOKED_PLANIDENS.get(), "熟平齿恐鰧");
        add(ErsItems.LONGICOLLIS.get(), "长颈龟龙");
        add(ErsItems.COOKED_LONGICOLLIS.get(), "熟长颈龟龙");
        add(ErsItems.DINOSAURIFORMIS_MEAT.get(), "水角龙肉");
        add(ErsItems.COOKED_DINOSAURIFORMIS_MEAT.get(), "熟水角龙肉");
        add(ErsItems.ANTIQUUS_MEAT.get(), "始鳄龙肉");
        add(ErsItems.COOKED_ANTIQUE_MEAT.get(), "熟始鳄龙肉");
        add(ErsItems.BRACHYPTERUS_MEAT.get(), "短翅冠龙肉");
        add(ErsItems.COOKED_BRACHYPTERUS_MEAT.get(), "熟短翅冠龙肉");
        add(ErsItems.PTEROCHIRUS_DUX_MEAT.get(), "领航蝠翼龙肉");
        add(ErsItems.COOKED_PTEROCHIRUS_DUX_MEAT.get(), "熟领航蝠翼龙肉");
        add(ErsItems.CHLAMYDOSELACHOIDES_TOOTH_SWORD.get(), "棘齿剑");
        add(ErsItems.DRAGON_CLAW_HARPOON.get(), "龙爪鱼叉");
        add(ErsItems.TOURNIQUET.get(), "止血带");
        add("config.jade.plugin_ers.age", "显示驯服生物年龄");
        add("config.jade.plugin_ers.food", "显示驯服生物饥饿值");
        add("config.jade.plugin_ers.hatch", "显示孵化进度");
        add("config.jade.plugin_oasis.gender", "显示生物性别");
        add("tooltip.ers.age", "年龄: %d 天");
        add("tooltip.ers.food", "食物值: %f");
        add("tooltip.ers.hatch", "孵化进度: %d%%");
        add("tooltip.oasis.gender.male", "§b雄性");
        add("tooltip.oasis.gender.female", "§d雌性");
        add("ers.command.sit", "坐下");
        add("ers.command.stand", "站立");
        add("ers.command.follow", "跟随");
        add("ers.taming.dinosauriformis.wait", "水角龙现在不想吃东西");
        add("ers.taming.dinosauriformis.tip", "水角龙现在想吃 %s");
        add("commands.ers.age.success", "设置 %s 年龄至 %d 天");
        add("commands.ers.age.failed", "非法对象 %s ,无法设置年龄.");
        add("commands.ers.elite.success", "设置 %s 为精英个体.");
        add("commands.ers.elite.failed", "非法对象 %s ,无法设置为精英个体.");
        add("death.attack.bleeding", "%s流血而死");
        add("death.attack.bleeding.player", "%1$s在与%2$s战斗时流血而死");
        add(ErsMobEffects.BLEEDING.get(), "流血");
        add(ErsMobEffects.COMFORT.get(), "惬意");
        add(ErsMobEffects.FRACTURE.get(), "骨折");

        add("ers.tamable.missing", "§c你的宠物似乎消失或者卸载了,最后追踪位置: %s");

        addAdvancement("enter_world", "生态补给站", "欢迎来到生态补给站的世界!");
        addAdvancement("swamp_dragon_egg", "获得泽龙蛋", "将其放入人工巢穴中孵化.");
        addAdvancement("tame_swamp_dragon", "驯服泽龙", "使用鱼肉或食鱼动物饲料喂养它.");
        addAdvancement("saevus_egg", "获得恐齿龙蛋", "将其放入人工巢穴中孵化.");
        addAdvancement("tame_saevus", "驯服恐齿龙", "使用肉类或肉食动物饲料喂养它.");
        addTooltip(ErsItems.CLOVER.get(), "好运的象征。骑乘时赋予骑手幸运效果。");
        addTooltip(ErsItems.BULLY_STICK.get(), "坚固的咀嚼玩具。装备后加强坐骑的咬合攻击。");
        addTooltip(ErsItems.SCRATCHING_BOARD.get(), "粗糙的磨爪表面。装备后加强坐骑的爪击攻击。");
        addTooltip(ErsItems.RIDING_GUIDE.get(), "正确骑乘技巧手册。骑乘时免疫大多数直接攻击。");
        addTooltip(ErsItems.RIDING_GUIDE.get(), "open", "右键打开生物图鉴");
        addRidingGuide();
        addTooltip(ErsItems.DRIED_FISH.get(), "§e食鱼动物专用§r 腌制鱼干零食。每10秒消耗一条，自动恢复饱食度和生命值。");
        addTooltip(ErsItems.BAIT_BOX.get(), "§e食鱼动物专用§r 装满鱼饵的容器。骑乘钓鱼时提高钓鱼成功率。");

        add("itemGroup.oasis_group", "绿洲");
        add("item.minecraft.potion.effect.embryo_healing", "胚胎治疗");
        add("item.minecraft.splash_potion.effect.embryo_healing", "溅射型胚胎治疗");
        add("item.minecraft.lingering_potion.effect.embryo_healing", "滞留型胚胎治疗");
        add(OasisEntities.TUBUNASUS_DUROVELA.get(), "杜拉帆管兽");
        add(OasisEntities.TUBUNASUS_CLYDEROTUNDA.get(), "圆盾管鼻兽");
        add(OasisEntities.PYGOPODUS_ANNULATUM.get(), "环颈合足兽");
        add(OasisEntities.IMPERIOVENATOR_REGIUS.get(), "暴君冠鮀");
        add(OasisEntities.UNGULA_CRISTOCORNUS.get(), "嵴冠騉蹄");
        add(OasisItems.TUBUNASUS_DUROVELA_SPAWN_EGG.get(), "杜拉帆管兽生成蛋");
        add(OasisItems.TUBUNASUS_CLYDEROTUNDA_SPAWN_EGG.get(), "圆盾管鼻兽生成蛋");
        add(OasisItems.PYGOPODUS_ANNULATUM_SPAWN_EGG.get(), "环颈合足兽生成蛋");
        add(OasisItems.IMPERIOVENATOR_REGIUS_SPAWN_EGG.get(), "暴君冠鮀生成蛋");
        add(OasisItems.UNGULA_CRISTOCORNUS_SPAWN_EGG.get(), "嵴冠騉蹄生成蛋");
        add(OasisItems.CRISTOCORNUS_SADDLE.get(), "鲲蹄鞍");
        add(OasisItems.TUBUNASUS_DUROVELA_LARGE_BUCKET.get(), "杜拉帆管兽大桶");
        add(OasisItems.TUBUNASUS_SADDLE.get(), "杜拉帆管兽鞍");
        add(OasisItems.HORSESHOE.get(), "马蹄铁");
        add(OasisItems.BONE.get(), "???兽骨");
        add(OasisItems.HEART.get(), "???心脏");
        add(OasisItems.INTESTINES.get(), "???肠子");
        add(OasisItems.LEATHER.get(), "???皮革");
        add(OasisItems.LIVER.get(), "???肝脏");
        add(OasisItems.LUNG.get(), "???肺");
        add(OasisItems.EMBRYO.get(), "???胚胎");
        add(OasisItems.COOKED_LUNG.get(), "烤???肺");
        add(OasisItems.KIDNEY.get(), "???肾脏");
        add(OasisItems.COOKED_KIDNEY.get(), "烤???肾脏");
        add(OasisItems.ANNULATUM.get(), "合足兽肉");
        add(OasisItems.TUBUNASUS_MEAT.get(), "管鼻兽肉");
        add(OasisItems.COOKED_ANNULATUM.get(), "烤合足兽肉");
        add(OasisItems.TEASELGOURD.get(), "黄刺瓜");
        add(OasisItems.CUDMILK.get(), "反刍乳");
        add(OasisItems.EMPTY_MILK_BOTTLE.get(), "空奶瓶");

        add(OasisItems.DUROVELA_SPECIMEN.get(), "杜拉帆管兽标本");
        add(OasisItems.CLYDEROTUNDA_SPECIMEN.get(), "圆盾管鼻兽标本");
        add(OasisMobEffects.APHRODISIAC.get(), "壮阳");
        add(OasisMobEffects.BREATH_HOLD.get(), "屏息");
    }

    private void addRidingGuide() {
        add("gui.ers.riding_guide", "生物图鉴");
        add("gui.ers.riding_guide.intro", "悬停预览，点击查看出没地点、驯服方法、骑乘条件、习性和技能。用滚轮翻页。");
        add("gui.ers.riding_guide.ers", "生态补给站");
        add("gui.ers.riding_guide.oasis", "绿洲");
        add("gui.ers.riding_guide.index", "返回目录");
        add("gui.ers.riding_guide.track.start", "定位野生个体（消耗 1 级驯养者等级）");
        add("gui.ers.riding_guide.track.insufficient", "驯养者等级不足，搜索需要 1 级");
        add("gui.ers.riding_guide.track.stop", "点击取消追踪");
        add("gui.ers.riding_guide.track.searching", "正在搜索栖息地，点击取消");
        add("gui.ers.riding_guide.track.habitat", "已标记远处的栖息地");
        add("gui.ers.riding_guide.track.wild", "正在追踪野生个体");
        add("gui.ers.riding_guide.track.cancelled", "已取消追踪");
        add("gui.ers.riding_guide.track.arrived", "目标就在附近");
        add("gui.ers.riding_guide.track.locked", "罗盘未解锁：驯养者等级需曾达到 %s 级（历史最高 %s 级）");
        add("gui.ers.riding_guide.track.lost", "目标已消失或被驯服，已返还 1 级驯养者等级");
        add("gui.ers.riding_guide.track.no_habitat", "本维度没有可用的自然刷新群系，已返还 1 级驯养者等级");
        add("gui.ers.riding_guide.track.not_found", "搜索范围内未找到合适的群系，已返还 1 级驯养者等级");
        add("gui.ers.riding_guide.track.spawn_failed", "未找到合适的生成位置，已返还 1 级驯养者等级");
        add("gui.ers.riding_guide.track.disabled", "服务器已关闭生物生成，已返还 1 级驯养者等级");
        add("gui.ers.riding_guide.track.unavailable", "服务器未登记该物种");
        add("gui.ers.riding_guide.form.baby", "幼年");
        add("gui.ers.riding_guide.form.adult", "成年");
        add("gui.ers.riding_guide.form.elite", "精英");
        add("gui.ers.riding_guide.form.female", "雌性");
        add("gui.ers.riding_guide.form.male", "雄性");
        add("gui.ers.riding_guide.spawn", "刷新位置");
        add("gui.ers.riding_guide.taming", "驯服与喂食");
        add("gui.ers.riding_guide.riding", "骑乘与鞍具");
        add("gui.ers.riding_guide.habits", "习性");
        add("gui.ers.riding_guide.skills", "技能");

        GuideText.add(this::add, ErsEntities.ACANTHODES_CHLAMYDOSELACHOIDES.getId(),
                "各类海洋，从海平面往下 19 格内的水域。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "常独自游弋，捕食鱿鱼。附近有生物受伤流血时，它也会改变追猎目标。",
                "追踪流血的异种生物，游近后撕咬，令伤口继续流血。带着流血效果下海时要格外小心。");

        GuideText.add(this::add, ErsEntities.AQUICORNIS_DINOSAURIFORMIS.getId(),
                "沼泽、红树林沼泽和沙滩。",
                "可驯服。先喂水果饲料，等它再次索食，按提示喂满 3 次。未满 1 天只需 1 次。驯后可喂水果、鱼肉、蠕虫、蔬菜或干草饲料。",
                "10 天成年，装上水角龙鞍即可驾驭。",
                "常在岸边和浅水之间往返。驯服后，主人能用大水桶将它带走，跨过干旱地带再放出。",
                "可用角迎击前方的敌人，也能在陆地上起跳。靠近河岸时，先对准落脚点再起跳。");

        GuideText.add(this::add, ErsEntities.ARGENTUMNISCUS_ACICULAULAR.getId(),
                "各类海洋的上层水域，常有 2 至 4 条同行。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "认准一条领头鱼后，其余个体会跟着它游。想观察整群鱼，先看领头鱼的去向。",
                "遇险时由领头鱼选择逃跑路线，跟随者一起转向。没有主动攻击技能。");

        GuideText.add(this::add, ErsEntities.BENTHOSUCHUS_PLANIDENS.getId(),
                "河流、沼泽和红树林沼泽的水中。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "会捕食匕首鲎、鲜美鲎虾和伪海胆。用大水桶搬运时，记得将它与这些猎物分开养。",
                "咬住猎物后限制其移动，接连啃咬。被它夹住的生物很难自行游开。");

        GuideText.add(this::add, ErsEntities.CRISTATODROMEUS_BRACHYPTERUS.getId(),
                "热带草原，常有 3 至 5 只结伴出现。",
                "可驯服。用蔬菜饲料或干草饲料喂食，每次有三分之一概率成功。驯后仍吃这两种饲料。",
                "10 天成年，使用短翅冠龙鞍。",
                "入夜休息，遇到捕食者时擅长奔逃。骑乘疾跑时，附近若有天敌，便不会因疾跑消耗体力。",
                "能跳过障碍，也能踢开身边的敌人。从不足 6 格的高度落下不会受摔落伤害。");

        GuideText.add(this::add, ErsEntities.DENTISAURUS_LONGIROSTRIS.getId(),
                "沼泽与红树林沼泽，常在水陆交界处活动。",
                "仅能驯服未满 1 天的幼崽。喂鱼肉饲料，每次有三分之一概率成功。驯后可喂鱼或鱼肉饲料。",
                "20 天成年，使用泽龙鞍。",
                "会潜入水中追鱼。游动速度和水深都会影响它出击的姿势，上岸后也能追击猎物。",
                "撕咬、回身扫击和连续猛攻都能撕开伤口，造成流血。跃起后可扑向目标，将对手击倒。水中还能捕捉鱼类。");

        GuideText.add(this::add, ErsEntities.ECHINOMORPHUS_CONVERGENS.getId(),
                "各类海洋和红树林沼泽的水中。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "常有几只聚在一起，外壳有不同的颜色。它不会主动追人，近距离观察时要留出空隙。",
                "碰到尖刺会受伤，近身攻击它也可能被反刺。想带走它可以用水桶。");

        GuideText.add(this::add, ErsEntities.EOSUCHOSAURUS_ANTIQUUS.getId(),
                "平原、热带草原、沙漠和恶地。",
                "未满 1 天或生命值低于四成时，喂生鸡肉、生牛肉、生猪排、生羊肉或肉饲料，每次有三分之一概率驯服。驯后也吃鱼肉和腐肉。",
                "10 天成年，使用始鳄龙鞍。",
                "会主动追猎，驯服后能跟随主人并参与反击。给健康的野生成体喂肉，无法让它认主。",
                "正面撕咬和回身攻击都能让目标流血。对付绕到身后的敌人时，可直接回身反击。");

        GuideText.add(this::add, ErsEntities.LATIMERIA_PERCOIDES.getId(),
                "沙滩沿岸、沼泽和红树林沼泽的水中。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "常能在同一片水域见到几条。离水后会拍打身体，搬运时可用水桶收起。",
                "没有主动攻击技能。放回水中后，即使玩家走远也不会因距离过远而消失。");

        GuideText.add(this::add, ErsEntities.LATIMERIA_SUCHOMIMUS.getId(),
                "河流、沼泽和红树林沼泽的水中。",
                "可驯服。喂生羊肉或生牛肉，每次有三分之一概率成功。驯后可喂生熟肉类与鱼类。",
                "不可骑乘。",
                "野生个体会攻击玩家和其他动物，驯服后转而追击怪物。适合守在水边。",
                "一口咬住猎物，限制其移动并持续造成伤害。被咬住只是受困，无法操控它。");

        GuideText.add(this::add, ErsEntities.MAGNIDISCUMYZON_SARCOPTERUS.getId(),
                "河流、沼泽与红树林沼泽的水中。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "习惯贴近河床觅食。观察时不妨沿水底寻找，留意偶尔扬起的泥沙。",
                "落到水底后会停下来拱食，搅起脚下的沙泥。没有主动攻击技能。");

        GuideText.add(this::add, ErsEntities.MANDGEMARE_LABIUM.getId(),
                "沼泽和红树林沼泽的水中。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "体色、斑纹和尾形各有差异。雄鱼相遇后会靠近对方，展开一场较量。",
                "雄鱼通过比拼力量分出胜负。落败的一方会暂时避战，过一段时间才会再度应战。");

        GuideText.add(this::add, ErsEntities.PLESIOCHELYS_LONGICOLLIS.getId(),
                "河流、沼泽和红树林沼泽的水中。",
                "可驯服。手持鱼或鱼肉饲料引它靠近，每次喂食有三分之一概率成功。驯后也吃这两种食物。",
                "不可骑乘。",
                "会到明亮的岸上晒背。野生个体怕人，空手靠近会把它吓回水里。驯服后可以让它坐下或跟随。",
                "晒背时为周围 16 格内的模组驯养类生物提供「惬意」。多只同时晒背，效果最高可叠到三级。");

        GuideText.add(this::add, ErsEntities.PTEROCHIRUS_DUX.getId(),
                "热带草原高原。寻找成体时，也留意附近的幼崽。",
                "仅幼年可驯服。未满 20 天时喂一次肉饲料或鱼肉饲料即可，成年后也吃这两种饲料。",
                "20 天成年，使用领航蝠翼龙鞍。",
                "幼崽会寻找附近的成体。成年后适合长途飞行，悬停和疾飞时要留意剩余体力。",
                "离地后再次使用跳跃动作展开双翼。可悬停、加速飞行，也能在近距离攻击目标。");

        GuideText.add(this::add, ErsEntities.REMIPES_SICARIUS.getId(),
                "各类海洋的上层水域，通常单独出现。",
                "可驯服。直接喂鱼，每次有三分之一概率成功。驯后只接受主人喂的鱼。",
                "不可骑乘。",
                "野生个体会袭击游泳者。驯服后会跟随主人并协助战斗，主人可以用水桶携带它。",
                "挥动镰状前肢近身攻击。若击中正在乘船的玩家，能将对方从船上拖下来。");

        GuideText.add(this::add, ErsEntities.TACHYCARIS_GUSTATUS.getId(),
                "沙滩、红树林沼泽、暖水海洋、温水海洋和温水深海。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "在浅水中游动，受惊会逃跑。手持水桶可以将它收起。",
                "空手右键会让它翻倒约 2 秒。此时它停止游动，护甲从 8 点降至 4 点，翻身后恢复。");

        GuideText.add(this::add, ErsEntities.TACHYPLEUS_GLADIUS.getId(),
                "沼泽和红树林沼泽的水中，常有 2 至 4 只。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "会停在水底等待猎物。看似一动不动时，恰恰是它准备伏击的时候。",
                "埋伏时很难被推开。猎物靠近便突然出击，近身攻击它还可能遭到尖刺反伤。");

        GuideText.add(this::add, ErsEntities.TERRIDENSAURUS_SAEVUS.getId(),
                "热带草原，通常单独出没。",
                "仅能驯服未满 1 天的幼崽。喂肉饲料，每次有三分之一概率成功。驯后可喂肉饲料、生熟肉类或鱼类。",
                "20 天成年，使用恐齿龙鞍。",
                "野生个体会追猎玩家和动物。给它普通肉食能补充饥饿值，但无法凭此驯服。",
                "撕咬和重击会造成流血，并有约三分之一的概率造成骨折。咆哮能提高自身抗性 30 秒，回身扫击则能削弱身边的敌人。");

        GuideText.add(this::add, OasisEntities.CAERULEUS.getId(),
                "平原、向日葵平原及各类恶地。留意光照充足的草地、红沙和陶瓦地面。",
                "可驯服。喂一次胡萝卜或甜菜根即可。驯服后可用同样的食物繁殖。",
                "不可骑乘。",
                "常有 3 至 5 只结伴活动。它会躲开陌生人，手持喜欢的食物便能引它靠近。",
                "主人潜行右键可将它收起。再对地面使用，便能放出它吸引附近追兵，持续 30 秒。");

        GuideText.add(this::add, OasisEntities.IMPERIOVENATOR_REGIUS.getId(),
                "恶地，成年暴君冠鮀一公一母成对出现，有时会带着一只幼崽。",
                "仅幼崽可驯服。每次等饱足消退再喂反刍乳，约隔 60 秒，共喂 5 次。驯后喂合足兽肉或烤合足兽肉。",
                "驯服后成年即可骑乘，无需鞍具。",
                "会猎捕管鼻兽等动物。给野生成体喂管鼻兽肉可暂时安抚它，趁这时喂合足兽肉可促使繁殖。",
                "能撕咬和回身攻击。飞扑擒住猎物后，会消耗体力使猎物持续流血。咆哮后短时间内体力充沛，竖起背帆能加快体力恢复。");

        GuideText.add(this::add, OasisEntities.KUIYUS_ICHTHYOIDES.getId(),
                "暖水海洋，海平面以下 19 格以内的水域。",
                "无法驯服，没有专用饲料。",
                "不可骑乘。",
                "常独自在暖海里猎食鱿鱼。离水后会不停扑腾，可用水桶将它带走。",
                "能察觉水中流血的异种生物，加速靠近，咬伤目标使其流血。受伤时先离开水域，能摆脱它的追咬。");

        GuideText.add(this::add, OasisEntities.PTEROCURSOR_XIANLUO.getId(),
                "沙漠和各类恶地。常在光照充足的沙地和陶瓦上成群出现。",
                "可驯服。手持已收起的蓝耳跀喂它，每次有三分之一概率成功。无需制作饲料。",
                "不可骑乘。",
                "常三五成群猎食。袭击野生个体会惊动附近同伴。驯服后可让它跟随或坐下。",
                "跃上陆地猎物并紧紧攀住，连续撕咬造成流血，随后脱离。猎物入水能打断扑击。");

        GuideText.add(this::add, OasisEntities.PYGOPODUS_ANNULATUM.getId(),
                "平原，常在草丛中成群出现，每群 3 至 5 只。",
                "无法驯服。会自行啃食矮草和高草，无需投喂饲料。",
                "不可骑乘。",
                "玩家走近时会避开，受惊后加速逃跑。在远处停下脚步，便能看到它低头吃草。",
                "成年个体在移动中有四分之一概率闪避伤害。停下觅食时，便失去了这层保护。");

        GuideText.add(this::add, OasisEntities.TUBUNASUS_CLYDEROTUNDA.getId(),
                "平原、积雪的平原、热带草原、沙漠和恶地。",
                "可驯服。喂成年个体小麦，趁冒爱心时空手骑上。每秒有 5%% 概率成功，被甩下后可重试。驯后喂胡萝卜、甜菜根或马铃薯。",
                "驯服后即可驾驭，无需鞍具。",
                "幼崽跟随亲本，成群的个体会跟着首领移动。惊动其中一只，附近的同伴也会警觉。",
                "普通攻击和疾跑踩踏都会造成 1 层流血，重复命中不叠加。还能回身连击或挣扎反击，回身攻击前需先停止冲刺。");

        GuideText.add(this::add, OasisEntities.TUBUNASUS_DUROVELA.getId(),
                "沙滩，常有 2 至 4 只结伴出现。",
                "可驯服。喂成年个体黄刺瓜，趁冒爱心时空手骑上。每秒有 5%% 概率成功，被甩下后可重试。驯后喂胡萝卜、甜菜根或马铃薯。",
                "驯服后装上杜拉帆管兽鞍即可操控，可载两人。",
                "族群跟随首领往来于岸边和水中。在水中竖起背帆能游得更快，上岸后收帆更利于冲刺。",
                "能正面撞击、回身连击和挣扎反击。持续冲刺后，踩踏还可能让目标骨折。");

        GuideText.add(this::add, OasisEntities.UNGULA_CRISTOCORNUS.getId(),
                "平原与沙漠，常有 3 至 5 只同行。",
                "先用花让野生个体繁殖。只有繁殖出的后代可驯服，每次喂花有三分之一概率成功。凋灵玫瑰除外。驯后仍吃花，幼崽喝反刍乳可加快成长。",
                "驯服的后代成年后，装上鲲蹄鞍即可驾驭。",
                "会被手中的花吸引。让成体在干燥地面停下，双手空着潜行右键可让它坐下或起身。",
                "骑乘时按住跳跃键蓄力，松开后起跳。蓄力越久跳得越高，约 1 秒蓄满。");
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
