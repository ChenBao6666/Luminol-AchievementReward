# AchievementReward

玩家完成 Minecraft 原版成就时自动执行自定义指令，实现对玩家的奖励发放。附带 **GUI 成就进度面板**，全部原版成就名和描述均已汉化。

**支持平台**: Luminol / Paper / Pufferfish (Folia 兼容)  
**Minecraft 版本**: 1.21.x  
**Java 版本**: 21+

---

## 功能

- 监听 **全部** 原版成就（5 个标签页：Story / Nether / End / Adventure / Husbandry），**完整汉化**
- **通配符匹配** — 一条规则覆盖整类成就，精确匹配可覆写通配符
- **GUI 成就面板** — `/achreward gui` 查看所有成就、完成状态、秋币奖励
- **GUI 分页浏览** — 54 格物品栏，按标签页分类，左右翻页
- **私密消息** — 触发成就时仅玩家本人可见奖励提示
- **config.yml + 游戏内指令** 两种管理方式，`/achreward reload` 热重载

## 占位符

| 占位符 | 说明 | 示例 |
|--------|------|------|
| `%player%` | 获得成就的玩家名 | `Double_Waters` |
| `%advancement%` | 成就完整 Key | `minecraft:story/mine_stone` |
| `%advancement_name%` | 成就中文显示名称 | `石器时代` |

## 指令

| 指令 | 权限 | 说明 |
|------|------|------|
| `/achreward gui` | 所有人 | 打开成就进度 GUI |
| `/achreward add <Key> <指令>` | admin | 添加奖励指令 |
| `/achreward remove <Key> [序号]` | admin | 删除奖励 |
| `/achreward list [页]` | admin | 列出已配置奖励 |
| `/achreward reload` | reload | 热重载配置文件 |
| `/achreward test <玩家> <Key>` | admin | 模拟触发测试 |

别名：`/areward`、`/achievementreward`

## 权限

| 权限节点 | 说明 | 默认 |
|----------|------|------|
| `achievementreward.admin` | 管理奖励配置 | OP |
| `achievementreward.reload` | 重载配置文件 | OP |

## 配置文件

`plugins/AchievementReward/config.yml`

**每个原版成就按难度单独分配秋币数额**，总计约 **800,000 秋币**。精确匹配优先于通配符兜底。

```yaml
# 难度分级:
#   入门 (Trivial)  :    500 ~ 1,000   — 初期必经之路
#   简单 (Easy)     :  2,000 ~ 3,000   — 简单操作
#   普通 (Medium)   :  4,000 ~ 6,000   — 一定挑战
#   困难 (Hard)     :  8,000 ~ 15,000  — 较高难度
#   极难 (Very Hard): 16,000 ~ 28,000  — 终局/全收集

rewards:
  # Story / 故事 (15 个) — ~67,000 秋币
  "minecraft:story/mine_stone":           # 石器时代 — 入门 500
  "minecraft:story/upgrade_tools":       # 获得升级 — 入门 500
  "minecraft:story/smelt_iron":           # 来硬的 — 简单 2,000
  "minecraft:story/mine_diamond":         # 钻石！ — 普通 6,000
  "minecraft:story/enter_the_nether":     # 我们需要再深入些 — 普通 6,000
  "minecraft:story/cure_zombie_villager": # 僵尸医生 — 困难 12,000
  "minecraft:story/enter_the_end":        # 结束了？ — 困难 12,000
  # ... 全部 15 个 Story 成就独立配置

  # Nether / 下界 (23 个) — ~224,000 秋币
  "minecraft:nether/uneasy_alliance":     # 脆弱的同盟 — 极难 18,000
  "minecraft:nether/create_full_beacon":  # 信标工程师 — 极难 24,000
  "minecraft:nether/all_effects":         # 为什么会变成这样呢 — 极难 28,000
  # ... 全部 23 个 Nether 成就独立配置

  # The End / 终末 (8 个) — ~82,500 秋币
  "minecraft:end/kill_dragon":            # 解放末地 — 极难 26,000
  "minecraft:end/elytra":                 # 天空即为极限 — 困难 15,000
  # ... 全部 8 个 End 成就独立配置

  # Adventure / 冒险 (43 个) — ~252,000 秋币
  "minecraft:adventure/adventuring_time":      # 探索的时光 — 极难 24,000
  "minecraft:adventure/kill_all_mobs":          # 资深怪物猎人 — 极难 20,000
  "minecraft:adventure/trim_with_all_exclusive_armor_patterns": # 匠心独具 — 极难 20,000
  # ... 全部 43 个 Adventure 成就独立配置

  # Husbandry / 农牧 (29 个) — ~169,000 秋币
  "minecraft:husbandry/breed_all_animals":     # 成双成对 — 极难 20,000
  "minecraft:husbandry/balanced_diet":         # 均衡饮食 — 极难 16,000
  # ... 全部 29 个 Husbandry 成就独立配置

  # 通配符兜底 (未单独列出的成就统一匹配)
  "minecraft:adventure/*": ...
```

**匹配优先级**: 精确匹配 > 通配符匹配（按配置文件顺序）。完整配置见仓库内 `src/config.yml`。

## GUI 成就面板

输入 `/achreward gui` 打开：

| 界面 | 内容 |
|------|------|
| 主菜单 | 5 个分类卡片，显示各自完成进度 |
| 分类详情 | 该分类下全部成就列表（分页，每页 28 个） |

每个成就图标显示：
- ✔ / ✗ 完成状态（已完成的带附魔光效）
- 成就**中文名称** + **中文描述**
- 完整成就 Key
- 秋币奖励数额（自动解析配置中的金额）
- 底部翻页箭头 + 返回按钮

## 原版成就覆盖与秋币分配

| 标签页 | 成就数 | 秋币总额 | 难度范围 |
|--------|--------|----------|----------|
| 故事 Story | 15 | ~67,000 | 500 ~ 12,000 |
| 下界 Nether | 23 | ~224,000 | 2,000 ~ 28,000 |
| 终末 The End | 8 | ~82,500 | 2,500 ~ 26,000 |
| 冒险 Adventure | 43 | ~252,000 | 500 ~ 24,000 |
| 农牧 Husbandry | 29 | ~169,000 | 500 ~ 20,000 |
| **总计** | **118** | **~800,000** | — |

每个成就按其实质难度单独定价，例如：
- 入门级「石器时代」「怪物猎人」→ 500 秋币
- 简单级「来硬的」「整装上阵」→ 2,000 秋币
- 困难级「僵尸医生」「带信标回家」→ 12,000~15,000 秋币
- 极难级「为什么会变成这样呢」→ 28,000 秋币

> `minecraft:recipes/*`（合成配方解锁，数百条）默认不纳入，可手动添加。

**全部成就名称和描述已完整汉化**（覆盖 1.21.x 所有原版成就）。

## 项目结构

```
AchievementReward/
├── README.md
├── src/
│   ├── plugin.yml                          # 插件描述 + Folia 支持
│   ├── config.yml                          # 默认配置（5 条通配符规则）
│   └── com/example/achievementreward/
│       ├── AchievementReward.java          # 主类，生命周期 / 事件注册
│       ├── ConfigManager.java              # 配置读写 + 通配符匹配
│       ├── AdvancementListener.java        # 成就事件监听 + 命令调度
│       ├── RewardCommand.java              # /achreward 指令处理
│       └── AdvancementGUI.java             # GUI 面板 + 中文翻译
└── .gitignore
```

## 编译

需要 Luminol / Paper API（1.21.x），直接用 javac + 依赖 jar 即可编译，无需 Maven/Gradle：

```bash
javac -encoding UTF-8 -cp "luminol-api.jar;adventure-api.jar;..." \
  -d out -sourcepath src src/com/example/achievementreward/*.java

cp src/plugin.yml out/ && cp src/config.yml out/
cd out && jar cf AchievementReward.jar com plugin.yml config.yml
```

---

## 更新日志

### v1.1.0 (2026-06-01)

- **全部 118 个成就按难度单独定价**，不再使用大类通配符
- 秋币数额五级细分：入门(500~1,000) / 简单(2,000~3,000) / 普通(4,000~6,000) / 困难(8,000~15,000) / 极难(16,000~28,000)
- 总计精确分配约 800,000 秋币
- 通配符兜底规则保留，未单独列出的成就仍可匹配

### v1.0.0 (2026-05-26)

- 监听全部原版成就，通配符匹配 `minecraft:story/*` 等
- GUI 成就进度面板，分页浏览，按标签页分类
- 全部原版成就名 + 描述完整汉化（覆盖 1.21.x 共 ~106 条）
- 通配符 + 精确匹配两级优先级
- 配置文件 + `/achreward` 指令双管理
- Folia/GlobalRegionScheduler 线程安全
- 触发奖励时仅玩家可见私密消息
- 热重载 `/achreward reload`
- 缺失翻译自动扫描告警
- 支持 Luminol / Paper / Pufferfish

---

## 许可证

基于 [WTFPL](https://en.wikipedia.org/wiki/WTFPL) 协议开源。
