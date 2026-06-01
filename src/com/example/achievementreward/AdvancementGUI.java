package com.example.achievementreward;

import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class AdvancementGUI implements Listener {

    private static final String MAIN_TITLE = "成就进度 - 选择分类";
    private static final String CAT_TITLE_PREFIX = "成就进度 - ";
    private static final String[] CATEGORIES = {"story", "nether", "end", "adventure", "husbandry"};
    private static final String[] CATEGORY_NAMES = {"故事 Story", "下界 Nether", "终末 The End", "冒险 Adventure", "农牧 Husbandry"};
    private static final Material[] CATEGORY_ICONS = {
        Material.GRASS_BLOCK, Material.NETHERRACK, Material.END_STONE, Material.MAP, Material.WHEAT
    };

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final Map<UUID, Integer> pageMap = new HashMap<>();
    private final Map<UUID, String> categoryMap = new HashMap<>();

    public AdvancementGUI(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        scanMissingTranslations();
    }

    /** Scan all vanilla advancements and log any missing Chinese translations */
    private void scanMissingTranslations() {
        var iter = Bukkit.advancementIterator();
        Set<String> missingNames = new TreeSet<>();
        Set<String> missingDescs = new TreeSet<>();
        while (iter.hasNext()) {
            Advancement adv = iter.next();
            String key = adv.getKey().toString();
            if (!key.startsWith("minecraft:") || key.startsWith("minecraft:recipes/")) continue;
            if (key.endsWith("/root")) continue;
            if (!CHINESE_NAMES.containsKey(key)) missingNames.add(key);
            if (!CHINESE_DESCRIPTIONS.containsKey(key)) missingDescs.add(key);
        }
        if (!missingNames.isEmpty()) {
            plugin.getLogger().warning("=== Missing Chinese NAMEs (" + missingNames.size() + "): ===");
            for (String k : missingNames) plugin.getLogger().warning("  " + k);
        }
        if (!missingDescs.isEmpty()) {
            plugin.getLogger().warning("=== Missing Chinese DESCs (" + missingDescs.size() + "): ===");
            for (String k : missingDescs) plugin.getLogger().warning("  " + k);
        }
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(MAIN_TITLE));
        for (int i = 0; i < CATEGORIES.length; i++) {
            int count = getAdvancementsInCategory(CATEGORIES[i]).size();
            int completed = countCompleted(player, CATEGORIES[i]);
            inv.setItem(11 + i, createCategoryItem(CATEGORY_ICONS[i], CATEGORY_NAMES[i], count, completed));
        }
        player.openInventory(inv);
    }

    public void openCategory(Player player, String category, int page) {
        List<Advancement> advancements = getAdvancementsInCategory(category);
        int totalPages = Math.max(1, (int) Math.ceil((double) advancements.size() / 28));
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        categoryMap.put(player.getUniqueId(), category);
        pageMap.put(player.getUniqueId(), page);

        String title = CAT_TITLE_PREFIX + getCategoryName(category);
        if (title.length() > 32) title = title.substring(0, 32);
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(title));

        // Fill border with gray glass
        for (int i = 0; i < 9; i++) {
            inv.setItem(i, createBorder());
        }
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, createBorder());
        }
        // Left/right borders
        inv.setItem(9, createBorder());
        inv.setItem(17, createBorder());
        inv.setItem(18, createBorder());
        inv.setItem(26, createBorder());
        inv.setItem(27, createBorder());
        inv.setItem(35, createBorder());
        inv.setItem(36, createBorder());
        inv.setItem(44, createBorder());

        // Back button
        inv.setItem(49, createBackButton());

        // Page navigation
        if (page > 0) {
            inv.setItem(48, createPageArrow("§a上一页", Material.ARROW, page - 1));
        }
        if (page < totalPages - 1) {
            inv.setItem(50, createPageArrow("§a下一页", Material.ARROW, page + 1));
        }

        // Page indicator
        inv.setItem(53, createPageIndicator(page + 1, totalPages));

        // Fill advancement slots
        int start = page * 28;
        int end = Math.min(start + 28, advancements.size());
        // Slots 10-16, 19-25, 28-34, 37-43 (avoiding borders and nav)
        int[] slots = {10,11,12,13,14,15,16, 19,20,21,22,23,24,25, 28,29,30,31,32,33,34, 37,38,39,40,41,42,43};
        int slotIdx = 0;
        for (int i = start; i < end && slotIdx < slots.length; i++, slotIdx++) {
            Advancement adv = advancements.get(i);
            inv.setItem(slots[slotIdx], createAdvancementItem(player, adv));
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = PlainTextComponentSerializer.plainText().serialize(event.getView().title());

        if (title.equals(MAIN_TITLE)) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            int idx = slot - 11;
            if (idx >= 0 && idx < CATEGORIES.length) {
                openCategory(player, CATEGORIES[idx], 0);
            }
        } else if (title.startsWith(CAT_TITLE_PREFIX)) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            String category = categoryMap.get(player.getUniqueId());
            if (category == null) return;
            int page = pageMap.getOrDefault(player.getUniqueId(), 0);

            if (slot == 49) {
                openMainMenu(player); // Back
            } else if (slot == 48) {
                openCategory(player, category, page - 1);
            } else if (slot == 50) {
                openCategory(player, category, page + 1);
            }
        }
    }

    // ---- Helper methods ----

    /** Create a non-italic Component from a string */
    private Component text(String content) {
        return Component.text(content).decoration(TextDecoration.ITALIC, false);
    }

    private ItemStack createBorder() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text(" "));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBackButton() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text("§c返回分类"));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPageArrow(String name, Material material, int targetPage) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text(name));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createPageIndicator(int page, int total) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text("§7第 " + page + " / " + total + " 页"));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createCategoryItem(Material icon, String name, int total, int completed) {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text("§6" + name));
        meta.lore(Arrays.asList(
            text("§7完成进度: §e" + completed + "§7/§e" + total),
            text("§7点击查看详情")
        ));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAdvancementItem(Player player, Advancement advancement) {
        AdvancementDisplay display = advancement.getDisplay();
        ItemStack icon;
        String advKey = advancement.getKey().toString();
        String advName = getChineseName(advKey);
        String advDesc = "";

        if (display != null) {
            icon = display.icon().clone();
            if (advName == null) {
                advName = PlainTextComponentSerializer.plainText().serialize(display.title());
            }
            String chineseDesc = getChineseDescription(advKey);
            if (chineseDesc != null) {
                advDesc = chineseDesc;
            } else {
                Component descComponent = display.description();
                if (descComponent != null) {
                    advDesc = PlainTextComponentSerializer.plainText().serialize(descComponent);
                }
            }
        } else {
            icon = new ItemStack(Material.KNOWLEDGE_BOOK);
            advName = advancement.getKey().getKey();
        }

        boolean done = player.getAdvancementProgress(advancement).isDone();
        String fullKey = advancement.getKey().toString();
        String rewardStr = getRewardAmount(fullKey);

        ItemMeta meta = icon.getItemMeta();

        // Display name
        String statusIcon = done ? "§a✔ " : "§7✗ ";
        meta.displayName(text(statusIcon + "§r" + advName));

        // Lore
        List<Component> lore = new ArrayList<>();
        if (!advDesc.isEmpty()) {
            lore.add(text("§7" + advDesc));
        }
        lore.add(text("§7成就ID: §8" + fullKey));
        if (!rewardStr.isEmpty()) {
            lore.add(text("§7奖励: §e" + rewardStr + " 秋币"));
        } else {
            lore.add(text("§7奖励: §8无"));
        }
        lore.add(text(done ? "§a已完成" : "§8未完成"));
        meta.lore(lore);

        // Glow if completed
        if (done) {
            meta.setEnchantmentGlintOverride(true);
        }

        icon.setItemMeta(meta);
        return icon;
    }

    private List<Advancement> getAdvancementsInCategory(String category) {
        List<Advancement> result = new ArrayList<>();
        var iter = Bukkit.advancementIterator();
        String prefix = "minecraft:" + category + "/";
        while (iter.hasNext()) {
            Advancement adv = iter.next();
            String key = adv.getKey().toString();
            if (key.startsWith(prefix) && !key.equals("minecraft:" + category + "/root")) {
                result.add(adv);
            }
        }
        // Sort by key for consistent ordering
        result.sort(Comparator.comparing(a -> a.getKey().toString()));
        return result;
    }

    private int countCompleted(Player player, String category) {
        int count = 0;
        for (Advancement adv : getAdvancementsInCategory(category)) {
            if (player.getAdvancementProgress(adv).isDone()) {
                count++;
            }
        }
        return count;
    }

    private String getCategoryName(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) return CATEGORY_NAMES[i];
        }
        return category;
    }

    /**
     * Get Chinese display name for an advancement key.
     * Returns null if no mapping exists (caller should fall back to display title).
     */
    private String getChineseName(String key) {
        String name = CHINESE_NAMES.get(key);
        if (name == null) {
            plugin.getLogger().warning("Missing Chinese NAME for: " + key);
        }
        return name;
    }

    private String getChineseDescription(String key) {
        String desc = CHINESE_DESCRIPTIONS.get(key);
        if (desc == null) {
            plugin.getLogger().warning("Missing Chinese DESC for: " + key);
        }
        return desc;
    }

    // ==================== Chinese Translations ====================

    static final Map<String, String> CHINESE_NAMES = new HashMap<>();
    private static final Map<String, String> CHINESE_DESCRIPTIONS = new HashMap<>();
    static {
        // ===== Story / 故事 =====
        add("minecraft:story/mine_stone", "石器时代", "在物品栏中获得圆石、花岗岩、闪长岩或安山岩");
        add("minecraft:story/upgrade_tools", "获得升级", "制作一把石镐");
        add("minecraft:story/smelt_iron", "来硬的", "烧炼出一个铁锭");
        add("minecraft:story/obtain_armor", "整装上阵", "用铁盔甲保护自己");
        add("minecraft:story/lava_bucket", "热腾腾的", "用铁桶装一桶熔岩");
        add("minecraft:story/iron_tools", "这不是铁镐吗", "制作一把铁镐");
        add("minecraft:story/deflect_arrow", "抱歉，今天不行", "用盾牌反弹一支箭");
        add("minecraft:story/form_obsidian", "冰桶挑战", "获得一块黑曜石");
        add("minecraft:story/mine_diamond", "钻石！", "获得钻石");
        add("minecraft:story/enter_the_nether", "我们需要再深入些", "建造并激活下界传送门");
        add("minecraft:story/enchant_item", "附魔师", "在附魔台上附魔一个物品");
        add("minecraft:story/cure_zombie_villager", "僵尸医生", "治愈一个僵尸村民");
        add("minecraft:story/follow_ender_eye", "隔墙有眼", "跟随末影之眼找到要塞");
        add("minecraft:story/enter_the_end", "结束了？", "进入末地传送门");
        add("minecraft:story/shiny_gear", "闪亮登场", "用锻造模板锻造一件装备");

        // ===== Nether / 下界 =====
        add("minecraft:nether/return_to_sender", "见鬼去吧", "用火球杀死一只恶魂");
        add("minecraft:nether/find_bastion", "光辉夺目", "进入堡垒遗迹");
        add("minecraft:nether/obtain_ancient_debris", "深藏不露", "获得远古残骸");
        add("minecraft:nether/fast_travel", "曲速泡", "利用下界移动对应主世界 7000 米的距离");
        add("minecraft:nether/find_fortress", "可怕的要塞", "用你的方式进入下界要塞");
        add("minecraft:nether/obtain_crying_obsidian", "谁切了洋葱", "获得哭泣的黑曜石");
        add("minecraft:nether/distract_piglin", "金光闪闪", "用金质物品吸引猪灵");
        add("minecraft:nether/ride_strider", "画船添足", "骑乘炽足兽并用诡异菌钓竿控制方向");
        add("minecraft:nether/uneasy_alliance", "脆弱的同盟", "从下界救出一只恶魂并安全带回主世界...然后干掉它");
        add("minecraft:nether/loot_bastion", "战猪", "搜刮堡垒遗迹的宝箱");
        add("minecraft:nether/use_lodestone", "天涯共此石", "对着磁石使用指南针");
        add("minecraft:nether/netherite_armor", "残骸裹身", "获得一整套下界合金盔甲");
        add("minecraft:nether/get_wither_skull", "惊悚恐怖骷髅头", "获得凋灵骷髅头颅");
        add("minecraft:nether/obtain_blaze_rod", "与火共舞", "从烈焰人手中获得烈焰棒");
        add("minecraft:nether/brew_potion", "本地酿造厂", "酿造一瓶药水");
        add("minecraft:nether/create_beacon", "带信标回家", "建造并放置一个信标");
        add("minecraft:nether/create_full_beacon", "信标工程师", "让信标满级运作");
        add("minecraft:nether/all_potions", "猛烈的鸡尾酒", "同时拥有所有药水效果");
        add("minecraft:nether/all_effects", "为什么会变成这样呢", "同时拥有所有状态效果");
        add("minecraft:nether/charge_respawn_anchor", "锚没有九条命", "将重生锚充满能量");
        add("minecraft:nether/explore_nether", "热门景点", "探索所有下界生物群系");

        // ===== The End / 终末 =====
        add("minecraft:end/kill_dragon", "解放末地", "杀死末影龙");
        add("minecraft:end/dragon_egg", "下一世代", "获得龙蛋");
        add("minecraft:end/enter_end_gateway", "远程折跃", "逃离这座岛屿");
        add("minecraft:end/respawn_dragon", "结束了...再续...", "复活末影龙");
        add("minecraft:end/dragon_breath", "你需要来点薄荷糖", "收集龙息到玻璃瓶中");
        add("minecraft:end/find_end_city", "在游戏尽头的城市", "进入末地城");
        add("minecraft:end/elytra", "天空即为极限", "找到鞘翅");
        add("minecraft:end/levitate", "这上面的风景不错", "被潜影贝发射的导弹击中并浮空 50 米");

        // ===== Adventure / 冒险 =====
        add("minecraft:adventure/voluntary_exile", "自我放逐", "杀死一名袭击队长");
        add("minecraft:adventure/kill_a_mob", "怪物猎人", "杀死任意敌对型生物");
        add("minecraft:adventure/kill_all_mobs", "资深怪物猎人", "每种敌对型生物至少杀死一只");
        add("minecraft:adventure/trade", "成交！", "成功与村民进行一次交易");
        add("minecraft:adventure/trade_at_world_height", "空中交易", "在建筑高度限制处与村民交易");
        add("minecraft:adventure/trim_with_any_armor_pattern", "旧貌锻新颜", "使用锻造模板锻造一件盔甲");
        add("minecraft:adventure/trim_with_all_exclusive_armor_patterns", "匠心独具", "用所有锻造模板锻造盔甲至少一次");
        add("minecraft:adventure/honey_block_slide", "胶着状态", "跳入蜂蜜块以减缓下落");
        add("minecraft:adventure/ol_betsy", "扣下扳机", "用弩射出一支箭");
        add("minecraft:adventure/lightning_rod_with_villager_no_fire", "电涌保护器", "用避雷针保护村民免受雷击且不起火");
        add("minecraft:adventure/fall_from_world_height", "上天入地", "从世界顶端（建筑高度限制处）自由落体坠落到世界底部并存活");
        add("minecraft:adventure/avoid_vibration", "潜行 100 级", "在幽匿感测体或监守者附近潜行以防被检测到");
        add("minecraft:adventure/sleep_in_bed", "甜蜜的梦", "在床上睡觉以改变你的重生点");
        add("minecraft:adventure/hero_of_the_village", "村庄英雄", "成功抵御一次袭击");
        add("minecraft:adventure/throw_trident", "抖包袱", "向任意生物投掷三叉戟");
        add("minecraft:adventure/kill_mob_near_sculk_catalyst", "它蔓延了", "在幽匿催发体附近杀死生物");
        add("minecraft:adventure/shoot_arrow", "瞄准目标", "用弓箭射中任意生物");
        add("minecraft:adventure/totem_of_undying", "超越生死", "使用不死图腾逃避死亡");
        add("minecraft:adventure/summon_iron_golem", "招募援助", "召唤一只铁傀儡来协助防卫村庄");
        add("minecraft:adventure/two_birds_one_arrow", "一箭双雕", "用一支穿透箭射杀两只幻翼");
        add("minecraft:adventure/whos_the_pillager_now", "现在谁才是掠夺者？", "用弩射杀一名掠夺者");
        add("minecraft:adventure/arbalistic", "劲弩手", "用弩一箭射杀五种不同的生物");
        add("minecraft:adventure/adventuring_time", "探索的时光", "发现所有的生物群系");
        add("minecraft:adventure/play_jukebox_in_meadows", "音乐之声", "在草甸生物群系用唱片机播放音乐");
        add("minecraft:adventure/walk_on_powder_snow_with_leather_boots", "轻功雪上飘", "穿着皮革靴子在细雪上行走且不下陷");
        add("minecraft:adventure/spyglass_at_parrot", "那是鸟吗？", "用望远镜观察鹦鹉");
        add("minecraft:adventure/spyglass_at_ghast", "那是气球吗？", "用望远镜观察恶魂");
        add("minecraft:adventure/spyglass_at_dragon", "那是飞机吗？", "用望远镜观察末影龙");
        add("minecraft:adventure/brush_armadillo", "这不是鳞甲么？", "用刷子从犰狳身上刷下犰狳鳞甲");
        add("minecraft:adventure/very_very_frightening", "非常惊恐", "用闪电击中村民");
        add("minecraft:adventure/sniper_duel", "狙击手的对决", "在 50 米开外射杀一只骷髅");
        add("minecraft:adventure/bullseye", "正中靶心", "在 30 米开外击中靶心");
        add("minecraft:adventure/revaulting", "重新储存", "用不祥试炼钥匙打开不祥宝库");
        add("minecraft:adventure/crafters_crafting_crafters", "合成器合成合成器", "靠近合成器时合成一个合成器");
        add("minecraft:adventure/under_lock_and_key", "锁与钥", "用试炼钥匙打开宝库");
        add("minecraft:adventure/blowback", "逆风翻盘", "用风弹反弹旋风人的风弹并杀死它");
        add("minecraft:adventure/overoverkill", "过量伤害", "一次攻击造成 50 颗心的伤害");
        add("minecraft:adventure/minecraft_trials_edition", "试炼版本", "踏入试炼密室");
        add("minecraft:adventure/craft_decorated_pot_using_only_sherds", "精工细作", "用 4 个纹样陶片合成一个饰纹陶罐");
        add("minecraft:adventure/heart_transplanter", "心脏移植", "在两个幽匿催发体之间放置一个生物体");
        add("minecraft:adventure/lighten_up", "除锈", "用斧给铜块除锈");
        add("minecraft:adventure/read_power_of_chiseled_bookshelf", "知识就是力量", "用红石比较器读取雕纹书架的信号强度");
        add("minecraft:adventure/salvage_sherd", "考古发掘", "用刷子刷可疑的方块获得纹样陶片");
        add("minecraft:adventure/spear_many_mobs", "一网打尽", "用一支穿透弩箭击杀多个生物");
        add("minecraft:adventure/use_lodestone", "天涯共此石", "对着磁石使用指南针");
        add("minecraft:adventure/who_needs_rockets", "谁还需要火箭", "用风弹将自己弹射到 8 格以上高度");

        // ===== Husbandry / 农牧 =====
        add("minecraft:husbandry/safely_harvest_honey", "待客蜂范", "用营火从蜂箱中安全收集蜂蜜");
        add("minecraft:husbandry/breed_an_animal", "我从哪儿来？", "喂养两只相同的动物使其繁殖");
        add("minecraft:husbandry/breed_all_animals", "成双成对", "繁殖所有种类的动物各一对");
        add("minecraft:husbandry/allay_deliver_item_to_player", "生日快乐歌", "让悦灵向你投掷物品");
        add("minecraft:husbandry/allay_deliver_cake_to_note_block", "到处都是悦灵", "让悦灵将蛋糕放在音符盒上");
        add("minecraft:husbandry/tame_an_animal", "永远的好朋友", "驯服一只动物");
        add("minecraft:husbandry/fishy_business", "腥味十足的生意", "钓到一条鱼");
        add("minecraft:husbandry/tactical_fishing", "战术性捕鱼", "不用钓鱼竿钓到一条鱼...！");
        add("minecraft:husbandry/plant_seed", "开垦荒地", "种植一颗种子并看着它成长");
        add("minecraft:husbandry/balanced_diet", "均衡饮食", "吃遍所有能吃的东西，即使它们对你有害");
        add("minecraft:husbandry/obtain_netherite_hoe", "终极奉献", "用下界合金锭升级一把锄头，重新思考人生选择");
        add("minecraft:husbandry/complete_catalogue", "百猫全书", "驯服所有种类的猫");
        add("minecraft:husbandry/wax_on", "涂蜡", "给铜块涂上蜂蜡");
        add("minecraft:husbandry/wax_off", "脱蜡", "给铜块脱蜡");
        add("minecraft:husbandry/axolotl_in_a_bucket", "最萌捕食者", "用铁桶捕获一只美西螈");
        add("minecraft:husbandry/kill_axolotl_target", "友谊的治愈力！", "与美西螈并肩作战并赢得胜利");
        add("minecraft:husbandry/leash_all_frog_variants", "蛙型三重组", "用拴绳牵着三种不同种类的青蛙");
        add("minecraft:husbandry/froglights", "相映生辉！", "获得所有种类的蛙明灯");
        add("minecraft:husbandry/tadpole_in_a_bucket", "桶装蝌蚪", "用铁桶捕获一只蝌蚪");
        add("minecraft:husbandry/feed_snifflet", "小小嗅探兽", "喂食一只嗅探兽幼崽");
        add("minecraft:husbandry/plant_any_sniffer_seed", "播种往事", "种植任意嗅探兽种子");
        add("minecraft:husbandry/make_a_sign_glow", "眼前一亮！", "让告示牌的文字发光");
        add("minecraft:husbandry/ride_a_boat_with_a_goat", "飘浮的羊！", "与山羊一起乘船");
        add("minecraft:husbandry/silk_touch_nest", "精心修复", "用精准采集移动一个里面有 3 只蜜蜂的蜂巢");
        add("minecraft:husbandry/bred_all_animals", "成双成对", "繁殖所有种类的动物各一对");
        add("minecraft:husbandry/obtain_sniffer_egg", "闻起来有趣", "获得一枚嗅探兽蛋");
        add("minecraft:husbandry/place_dried_ghast_in_water", "恶魂归来", "将一个干燥恶魂放入水中使其复活");
        add("minecraft:husbandry/remove_wolf_armor", "卸下狼铠", "用剪刀给狼卸下狼铠");
        add("minecraft:husbandry/repair_wolf_armor", "修复狼铠", "用犰狳鳞甲修复受损的狼铠");
        add("minecraft:husbandry/whole_pack", "整个狼群", "驯服所有变种的狼");

        // ===== Nether (remaining) =====
        add("minecraft:nether/ride_strider_in_overworld_lava", "炎夏旅程", "在主世界的熔岩湖上骑乘炽足兽");
        add("minecraft:nether/summon_wither", "凋灵山庄", "召唤凋灵");
    }

    /** Convenience method to add both name and description */
    private static void add(String key, String name, String desc) {
        CHINESE_NAMES.put(key, name);
        CHINESE_DESCRIPTIONS.put(key, desc);
    }

    /**
     * Extract the 秋币 amount from the matched reward commands.
     * Parses the first matching command that contains a number.
     */
    private String getRewardAmount(String fullKey) {
        List<String> commands = configManager.matchCommands(fullKey);
        if (commands == null || commands.isEmpty()) {
            return "";
        }
        // Find the reward command and extract the amount
        for (String cmd : commands) {
            // Expected format: "ply give %player% eternal <amount> <reason>"
            if (cmd.contains("ply give") && cmd.contains("eternal")) {
                String[] parts = cmd.split("\\s+");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].equals("eternal") && i + 1 < parts.length) {
                        try {
                            int amount = Integer.parseInt(parts[i + 1]);
                            return String.format("%,d", amount);
                        } catch (NumberFormatException e) {
                            return parts[i + 1];
                        }
                    }
                }
            } else if (cmd.contains("give ") || cmd.contains("money ") || cmd.contains("eco ")) {
                // Try to find any number in the command after give/eco
                String[] parts = cmd.split("\\s+");
                for (int i = 1; i < parts.length; i++) {
                    try {
                        int amount = Integer.parseInt(parts[i]);
                        return String.format("%,d", amount);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return commands.get(0); // fallback: show first command
    }
}
