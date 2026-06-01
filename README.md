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

```yaml
# 通配符匹配 (* 匹配任意字符序列)
# 精确匹配优先于通配符，通配符按顺序首命中即止
rewards:
  "minecraft:story/*":
    commands:
      - "ply give %player% eternal 2000 完成成就: %advancement_name%"

  "minecraft:nether/*":
    commands:
      - "ply give %player% eternal 8000 完成成就: %advancement_name%"

  "minecraft:end/*":
    commands:
      - "ply give %player% eternal 28000 完成成就: %advancement_name%"

  "minecraft:adventure/*":
    commands:
      - "ply give %player% eternal 14000 完成成就: %advancement_name%"

  "minecraft:husbandry/*":
    commands:
      - "ply give %player% eternal 4000 完成成就: %advancement_name%"
```

**匹配优先级**: 精确匹配 > 通配符匹配（按配置文件顺序）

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

## 原版成就覆盖

| 标签页 | 通配符 | 成就数 | 难度 |
|--------|--------|--------|------|
| 故事 Story | `minecraft:story/*` | ~15 | 简单 |
| 下界 Nether | `minecraft:nether/*` | ~21 | 中等 |
| 终末 The End | `minecraft:end/*` | ~8 | 困难 |
| 冒险 Adventure | `minecraft:adventure/*` | ~38 | 中高 |
| 农牧 Husbandry | `minecraft:husbandry/*` | ~24 | 简单 |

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
