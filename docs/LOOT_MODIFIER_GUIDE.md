# 通用宝箱战利品修改系统文档

## 📋 概述

本系统允许通过**数据包（JSON 配置）**动态修改原版宝箱的战利品，无需修改 Java 代码即可添加：
- 📖 附魔书（随机等级）
- 💎 普通物品（随机数量）
- ⚔️ 附魔装备（自定义附魔）

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      Java 层（一次编写）                       │
├─────────────────────────────────────────────────────────────┤
│  TreasureLootModifier.java  │  核心逻辑：解析配置、生成物品      │
│  ModLootModifiers.java      │  注册器：向 Forge 注册修改器       │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    数据包层（灵活配置）                        │
├─────────────────────────────────────────────────────────────┤
│  end_city_treasure.json     │  末地城宝箱配置                 │
│  nether_fortress.json       │  下界要塞宝箱配置               │
│  desert_pyramid.json        │  沙漠神殿宝箱配置               │
│  [更多...]                  │  添加新宝箱只需复制 JSON        │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔧 Java 核心代码

### 1. TreasureLootModifier.java

```java
package com.enchantment.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;

/**
 * 通用宝藏战利品修改器
 * 
 * 【功能】
 * 支持三种类型的战利品添加：
 * 1. ENCHANTED_BOOK - 随机附魔书
 * 2. ITEM - 普通物品（带数量范围）
 * 3. ENCHANTED_ITEM - 附魔装备
 */
public class TreasureLootModifier extends LootModifier {
    
    // ==================== 条目类型枚举 ====================
    public enum EntryType {
        ENCHANTED_BOOK,  // 附魔书
        ITEM,            // 普通物品
        ENCHANTED_ITEM   // 附魔物品
    }
    
    // ==================== 配置记录类 ====================
    /**
     * 单个战利品条目配置
     * 
     * @param type              条目类型（ENCHANTED_BOOK/ITEM/ENCHANTED_ITEM）
     * @param enchantments      附魔列表（仅 ENCHANTED_BOOK 使用）
     * @param item              物品ID（仅 ITEM/ENCHANTED_ITEM 使用）
     * @param countMin          最小数量（仅 ITEM 使用）
     * @param countMax          最大数量（仅 ITEM 使用）
     * @param levelMin          最小附魔等级（仅 ENCHANTED_BOOK 使用）
     * @param levelMax          最大附魔等级（仅 ENCHANTED_BOOK 使用）
     * @param itemEnchantments  物品附魔映射（仅 ENCHANTED_ITEM 使用）
     * @param weight            权重，用于多个条目时随机选择
     */
    public record LootEntry(
        EntryType type,
        Optional<List<ResourceLocation>> enchantments,
        Optional<ResourceLocation> item,
        Optional<Integer> countMin,
        Optional<Integer> countMax,
        Optional<Integer> levelMin,
        Optional<Integer> levelMax,
        Optional<Map<ResourceLocation, Integer>> itemEnchantments,
        float weight
    ) {
        // Codec：Forge 用于序列化/反序列化 JSON 配置
        public static final Codec<LootEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                Codec.STRING.xmap(EntryType::valueOf, EntryType::name)
                    .fieldOf("type").forGetter(LootEntry::type),
                Codec.list(ResourceLocation.CODEC).optionalFieldOf("enchantments")
                    .forGetter(LootEntry::enchantments),
                ResourceLocation.CODEC.optionalFieldOf("item")
                    .forGetter(LootEntry::item),
                Codec.INT.optionalFieldOf("count_min").forGetter(LootEntry::countMin),
                Codec.INT.optionalFieldOf("count_max").forGetter(LootEntry::countMax),
                Codec.INT.optionalFieldOf("level_min").forGetter(LootEntry::levelMin),
                Codec.INT.optionalFieldOf("level_max").forGetter(LootEntry::levelMax),
                Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("item_enchantments")
                    .forGetter(LootEntry::itemEnchantments),
                Codec.FLOAT.fieldOf("weight").orElse(1.0f).forGetter(LootEntry::weight)
            ).apply(instance, LootEntry::new)
        );
    }
    
    // ==================== Codec 注册 ====================
    public static final Supplier<Codec<TreasureLootModifier>> CODEC = Suppliers.memoize(() ->
        RecordCodecBuilder.create(inst -> codecStart(inst)
            .and(Codec.list(LootEntry.CODEC).fieldOf("entries").forGetter(m -> m.entries))
            .and(Codec.FLOAT.fieldOf("chance").forGetter(m -> m.chance))
            .apply(inst, TreasureLootModifier::new)
        )
    );
    
    private final List<LootEntry> entries;
    private final float chance;

    public TreasureLootModifier(LootItemCondition[] conditions, List<LootEntry> entries, float chance) {
        super(conditions);
        this.entries = entries;
        this.chance = chance;
    }

    // ==================== 核心方法 ====================
    @Override
    @NotNull
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();
        
        // 根据概率决定是否添加
        if (random.nextFloat() >= chance) {
            return generatedLoot;
        }
        
        // 根据权重选择条目
        LootEntry entry = selectByWeight(entries, random);
        if (entry == null) return generatedLoot;
        
        // 生成物品
        ItemStack loot = generateLoot(entry, random);
        if (!loot.isEmpty()) {
            generatedLoot.add(loot);
        }
        
        return generatedLoot;
    }
    
    /**
     * 根据权重随机选择条目
     * 
     * 算法：加权随机选择
     * 1. 计算所有条目权重之和
     * 2. 生成 0 到总权重的随机数
     * 3. 遍历累加权重，超过随机数时选中
     */
    private LootEntry selectByWeight(List<LootEntry> entries, RandomSource random) {
        float totalWeight = entries.stream().map(LootEntry::weight).reduce(0f, Float::sum);
        float randomValue = random.nextFloat() * totalWeight;
        
        float currentWeight = 0;
        for (LootEntry entry : entries) {
            currentWeight += entry.weight();
            if (randomValue <= currentWeight) {
                return entry;
            }
        }
        return entries.isEmpty() ? null : entries.get(random.nextInt(entries.size()));
    }
    
    /**
     * 根据条目类型生成对应物品
     */
    private ItemStack generateLoot(LootEntry entry, RandomSource random) {
        return switch (entry.type()) {
            case ENCHANTED_BOOK -> generateEnchantedBook(entry, random);
            case ITEM -> generateItem(entry, random);
            case ENCHANTED_ITEM -> generateEnchantedItem(entry, random);
        };
    }
    
    // ==================== 生成方法 ====================
    
    /**
     * 生成附魔书
     * 
     * 流程：
     * 1. 从 enchantments 列表随机选择一种附魔
     * 2. 在 [level_min, level_max] 范围内随机等级
     * 3. 创建附魔书物品
     */
    private ItemStack generateEnchantedBook(LootEntry entry, RandomSource random) {
        List<ResourceLocation> enchantments = entry.enchantments().orElse(Collections.emptyList());
        if (enchantments.isEmpty()) return ItemStack.EMPTY;
        
        ResourceLocation enchantId = enchantments.get(random.nextInt(enchantments.size()));
        Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(enchantId);
        
        if (enchantment == null) return ItemStack.EMPTY;
        
        int minLevel = entry.levelMin().orElse(1);
        int maxLevel = entry.levelMax().orElse(enchantment.getMaxLevel());
        int level = minLevel + random.nextInt(maxLevel - minLevel + 1);
        level = Math.min(level, enchantment.getMaxLevel());
        
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantedBookItem.addEnchantment(book, new EnchantmentInstance(enchantment, level));
        return book;
    }
    
    /**
     * 生成普通物品
     */
    private ItemStack generateItem(LootEntry entry, RandomSource random) {
        ResourceLocation itemId = entry.item().orElse(null);
        if (itemId == null) return ItemStack.EMPTY;
        
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) return ItemStack.EMPTY;
        
        int minCount = entry.countMin().orElse(1);
        int maxCount = entry.countMax().orElse(1);
        int count = minCount + random.nextInt(maxCount - minCount + 1);
        
        return new ItemStack(item, count);
    }
    
    /**
     * 生成附魔物品
     */
    private ItemStack generateEnchantedItem(LootEntry entry, RandomSource random) {
        ResourceLocation itemId = entry.item().orElse(null);
        if (itemId == null) return ItemStack.EMPTY;
        
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) return ItemStack.EMPTY;
        
        ItemStack stack = new ItemStack(item);
        
        Map<ResourceLocation, Integer> enchantments = entry.itemEnchantments().orElse(Collections.emptyMap());
        Map<Enchantment, Integer> enchantMap = new HashMap<>();
        
        for (Map.Entry<ResourceLocation, Integer> ench : enchantments.entrySet()) {
            Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(ench.getKey());
            if (enchantment != null) {
                enchantMap.put(enchantment, ench.getValue());
            }
        }
        
        if (!enchantMap.isEmpty()) {
            EnchantmentHelper.setEnchantments(enchantMap, stack);
        }
        
        return stack;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
```

---

### 2. ModLootModifiers.java

```java
package com.enchantment.loot;

import com.enchantment.common.EnchantedMod;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 战利品修改器注册类
 * 
 * 【作用】将 TreasureLootModifier 注册到 Forge 的 GlobalLootModifier 系统
 */
public class ModLootModifiers {
    
    // 创建延迟注册器
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = 
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EnchantedMod.MODID);
    
    // 注册修改器类型
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> TREASURE_LOOT =
            LOOT_MODIFIER_SERIALIZERS.register("treasure_loot", 
                    TreasureLootModifier.CODEC);
    
    // 在模组主类中调用此方法完成注册
    public static void register(IEventBus eventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
```

---

### 3. EnchantedMod.java 中注册

```java
public class EnchantedMod {
    public EnchantedMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        
        // ... 其他注册 ...
        
        // 注册战利品修改器
        ModLootModifiers.register(modEventBus);
    }
}
```

---

## 📦 数据包配置

### 目录结构

```
src/main/resources/
├── data/
│   ├── enchantedmod/
│   │   └── loot_modifiers/
│   │       ├── end_city_treasure.json      # 末地城配置
│   │       ├── nether_fortress.json        # 下界要塞配置
│   │       └── [你的新配置].json
│   └── forge/
│       └── loot_modifiers/
│           └── global_loot_modifiers.json  # 启用列表
```

---

### 1. global_loot_modifiers.json（启用列表）

```json
{
  "entries": [
    "enchantedmod:end_city_treasure",
    "enchantedmod:nether_fortress",
    "enchantedmod:desert_pyramid"
  ],
  "replace": false
}
```

| 字段 | 说明 |
|------|------|
| `entries` | 启用的修改器 ID 列表，对应 `loot_modifiers` 目录下的文件名 |
| `replace` | `false` 表示追加到列表，`true` 表示替换所有 |

---

### 2. 单个宝箱配置详解

#### 基础结构

```json
{
  "type": "enchantedmod:treasure_loot",
  "conditions": [
    {
      "condition": "forge:loot_table_id",
      "loot_table_id": "minecraft:chests/end_city_treasure"
    }
  ],
  "entries": [...],
  "chance": 0.5
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `type` | String | 必须匹配注册名 `enchantedmod:treasure_loot` |
| `conditions` | Array | 触发条件，`forge:loot_table_id` 指定目标宝箱 |
| `entries` | Array | 战利品条目列表（见下方） |
| `chance` | Float | 0.0-1.0，触发概率 |

---

#### 条目类型详解

##### 类型 1：附魔书（ENCHANTED_BOOK）

```json
{
  "type": "ENCHANTED_BOOK",
  "enchantments": [
    "enchantedmod:experience_gain",
    "enchantedmod:armor_reinforcement",
    "enchantedmod:power_boost"
  ],
  "level_min": 1,
  "level_max": 5,
  "weight": 3.0
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `type` | String | ✅ | 固定值 `ENCHANTED_BOOK` |
| `enchantments` | Array | ✅ | 附魔 ID 列表，随机选择其一 |
| `level_min` | Int | ❌ | 最小等级，默认 1 |
| `level_max` | Int | ❌ | 最大等级，默认附魔最大值 |
| `weight` | Float | ❌ | 权重，默认 1.0 |

---

##### 类型 2：普通物品（ITEM）

```json
{
  "type": "ITEM",
  "item": "minecraft:diamond",
  "count_min": 3,
  "count_max": 8,
  "weight": 1.0
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `type` | String | ✅ | 固定值 `ITEM` |
| `item` | String | ✅ | 物品 ID，如 `minecraft:diamond` |
| `count_min` | Int | ❌ | 最小数量，默认 1 |
| `count_max` | Int | ❌ | 最大数量，默认 1 |
| `weight` | Float | ❌ | 权重 |

---

##### 类型 3：附魔物品（ENCHANTED_ITEM）

```json
{
  "type": "ENCHANTED_ITEM",
  "item": "minecraft:diamond_sword",
  "item_enchantments": {
    "minecraft:sharpness": 5,
    "minecraft:unbreaking": 3,
    "minecraft:mending": 1
  },
  "weight": 0.5
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `type` | String | ✅ | 固定值 `ENCHANTED_ITEM` |
| `item` | String | ✅ | 物品 ID |
| `item_enchantments` | Object | ✅ | 附魔映射，`{附魔ID: 等级}` |
| `weight` | Float | ❌ | 权重 |

---

## 📝 完整配置示例

### 示例 1：末地城（高价值）

```json
{
  "type": "enchantedmod:treasure_loot",
  "conditions": [
    {
      "condition": "forge:loot_table_id",
      "loot_table_id": "minecraft:chests/end_city_treasure"
    }
  ],
  "entries": [
    {
      "type": "ENCHANTED_BOOK",
      "enchantments": ["enchantedmod:experience_gain", "enchantedmod:power_boost"],
      "level_min": 3,
      "level_max": 5,
      "weight": 3
    },
    {
      "type": "ITEM",
      "item": "minecraft:diamond",
      "count_min": 4,
      "count_max": 8,
      "weight": 2
    },
    {
      "type": "ENCHANTED_ITEM",
      "item": "minecraft:diamond_sword",
      "item_enchantments": {
        "minecraft:sharpness": 5,
        "minecraft:looting": 3
      },
      "weight": 1
    }
  ],
  "chance": 0.6
}
```

**效果：**
- 60% 概率触发
- 触发时：75% 概率附魔书，25% 概率钻石，12.5% 概率神剑

---

### 示例 2：下界要塞（中等价值）

```json
{
  "type": "enchantedmod:treasure_loot",
  "conditions": [
    {
      "condition": "forge:loot_table_id",
      "loot_table_id": "minecraft:chests/nether_bridge"
    }
  ],
  "entries": [
    {
      "type": "ENCHANTED_BOOK",
      "enchantments": ["enchantedmod:armor_reinforcement"],
      "level_min": 1,
      "level_max": 3,
      "weight": 1
    }
  ],
  "chance": 0.35
}
```

---

## 🎯 常用战利品表 ID

| 结构 | 战利品表 ID |
|------|------------|
| 末地城 | `minecraft:chests/end_city_treasure` |
| 下界要塞 | `minecraft:chests/nether_bridge` |
| 沙漠神殿 | `minecraft:chests/desert_pyramid` |
| 丛林神庙 | `minecraft:chests/jungle_temple` |
| 要塞图书馆 | `minecraft:chests/stronghold_library` |
| 远古城市 | `minecraft:chests/ancient_city` |
| 堡垒遗迹 | `minecraft:chests/bastion_treasure` |
| 沉船宝藏 | `minecraft:chests/shipwreck_treasure` |
| 埋藏的宝藏 | `minecraft:chests/buried_treasure` |
| 地牢 | `minecraft:chests/simple_dungeon` |
| 废弃矿井 | `minecraft:chests/abandoned_mineshaft` |
| 掠夺者前哨站 | `minecraft:chests/pillager_outpost` |
| 林地府邸 | `minecraft:chests/woodland_mansion` |

---

## 🔨 添加新宝箱的步骤

### 步骤 1：创建 JSON 文件

在 `src/main/resources/data/enchantedmod/loot_modifiers/` 下创建新文件，如 `ancient_city.json`

### 步骤 2：编写配置

```json
{
  "type": "enchantedmod:treasure_loot",
  "conditions": [
    {
      "condition": "forge:loot_table_id",
      "loot_table_id": "minecraft:chests/ancient_city"
    }
  ],
  "entries": [...],
  "chance": 0.4
}
```

### 步骤 3：添加到启用列表

编辑 `global_loot_modifiers.json`：

```json
{
  "entries": [
    "enchantedmod:end_city_treasure",
    "enchantedmod:ancient_city"
  ],
  "replace": false
}
```

### 步骤 4：测试

运行游戏，使用 `/locate structure minecraft:ancient_city` 找到结构，检查宝箱内容。

---

## ⚠️ 注意事项

### 1. 权重计算

```json
"entries": [
  { "weight": 3 },  // 概率 = 3/4 = 75%
  { "weight": 1 }   // 概率 = 1/4 = 25%
]
```

### 2. 概率叠加

- `chance` 是触发修改器的概率
- `weight` 是触发后选择条目的概率
- 最终概率 = `chance` × (`weight` / `总权重`)

### 3. 与其他模组的兼容性

- 使用 `replace: false` 避免覆盖其他模组的修改
- 本系统**追加**战利品，不替换原战利品

### 4. 性能考虑

- 每个宝箱开启时执行，影响极小
- 避免在单个宝箱配置过多条目（建议 < 10 个）

---

## 📚 扩展阅读

- [Forge GlobalLootModifier 官方文档](https://docs.minecraftforge.net/en/latest/resources/server/glm/)
- [Minecraft Wiki - 战利品表](https://minecraft.fandom.com/wiki/Loot_table)
- [CurseForge - LootBeams（可视化战利品）](https://www.curseforge.com/minecraft/mc-mods/lootbeams)

---

## 🐛 常见问题

**Q: 修改后没有生效？**
- 检查 `global_loot_modifiers.json` 是否包含你的配置
- 确认 `type` 字段值为 `enchantedmod:treasure_loot`
- 检查游戏日志是否有 JSON 解析错误

**Q: 如何只添加特定等级的附魔书？**
- 设置 `level_min` 和 `level_max` 为相同值，如 `"level_min": 3, "level_max": 3`

**Q: 支持 NBT 标签吗？**
- 当前版本不支持复杂 NBT，如需自定义 NBT 需要修改 Java 代码
