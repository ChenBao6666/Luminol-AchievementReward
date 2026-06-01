# AchievementReward

玩家完成 Minecraft 原版成就时自动执行自定义指令，实现对玩家的奖励发放。

**支持平台**: Paper / Pufferfish / Luminol (Folia 兼容)

## 功能

- 监听**全部**原版成就（5 个标签页：Story、Nether、End、Adventure、Husbandry）
- 支持**通配符匹配**（`minecraft:story/*`），一条规则覆盖整类成就
- 支持**精确匹配**覆盖通配符（针对单个成就单独配置奖励）
- 提供 **config.yml 配置文件**和 **游戏内指令**两种管理方式
- `/achreward reload` 热重载，无需重启服务端
- 触发时向玩家发送**私密消息提示**

## 占位符

在指令中可使用以下占位符，执行时自动替换：

| 占位符 | 说明 | 示例 |
|--------|------|------|
| `%player%` | 获得成就的玩家名 | `Double_Waters` |
| `%advancement%` | 成就完整 Key | `minecraft:story/mine_stone` |
| `%advancement_name%` | 成就显示名称 | `Stone Age` |

## 配置文件

`plugins/AchievementReward/config.yml`

```yaml
rewards:
  # 通配符规则 - 匹配该类别下所有成就
  "minecraft:story/*":
    commands:
      - "give %player% diamond 1"
      - "say %player% 完成了 %advancement_name%"

  # 精确匹配 - 优先级高于通配符
  "minecraft:nether/create_beacon":
    commands:
      - "give %player% netherite_ingot 1"
```

**匹配优先级**: 精确匹配 > 通配符（按配置文件中的顺序）

## 指令

| 指令 | 说明 |
|------|------|
| `/achreward add <成就Key> <指令>` | 添加一条奖励指令 |
| `/achreward remove <成就Key> [序号]` | 删除奖励（不写序号则全删） |
| `/achreward list [页码]` | 列出所有已配置奖励 |
| `/achreward reload` | 从配置文件重新载入 |
| `/achreward test <玩家> <成就Key>` | 模拟触发，测试奖励是否正常 |

别名：`/areward`、`/achievementreward`

## 权限

| 权限节点 | 说明 | 默认 |
|----------|------|------|
| `achievementreward.admin` | 管理奖励配置 | OP |
| `achievementreward.reload` | 重载配置文件 | OP |

## 原版成就分类

| 标签页 | 通配符 | 数量 |
|--------|--------|------|
| 故事 Story | `minecraft:story/*` | ~14 |
| 下界 Nether | `minecraft:nether/*` | ~17 |
| 终末 The End | `minecraft:end/*` | ~9 |
| 冒险 Adventure | `minecraft:adventure/*` | ~24 |
| 农牧 Husbandry | `minecraft:husbandry/*` | ~12 |

`minecraft:recipes/*`（合成配方解锁）默认不纳入，如有需要可手动添加。

## 依赖

- Minecraft 1.21.x
- Luminol / Paper / Pufferfish 服务端
- Java 21+

## 许可证

基于 [WTFPL](https://en.wikipedia.org/wiki/WTFPL) 协议开源。