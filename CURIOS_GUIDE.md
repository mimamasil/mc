# Curios API 集成指南

## 目录
- [简介](#简介)
- [依赖配置](#依赖配置)
- [项目结构](#项目结构)
- [必需的包导入](#必需的包导入)
- [实现饰品物品](#实现饰品物品)
- [配置文件](#配置文件)
- [常见问题与解决方案](#常见问题与解决方案)
- [最佳实践](#最佳实践)

---

## 简介

Curios API 是一个 Minecraft Forge 模组，提供了一套饰品槽位系统，允许玩家装备额外的物品（如项链、戒指、腰带等），而不占用盔甲槽位。

**当前版本：** 5.2.0-beta.3+1.20.1  
**Minecraft 版本：** 1.20.1  
**Forge 版本：** 47.1.43+

---

## 依赖配置

### 1. build.gradle

在 `build.gradle` 文件中添加 Curios 依赖：

```gradle
repositories {
    maven {
        name = "Curios"
        url = "https://maven.theillusivec4.top/"
    }
}

dependencies {
    implementation fg.deobf("top.theillusivec4.curios:curios-forge:5.2.0-beta.3+1.20.1")
}
```

### 2. mods.toml

在 `src/main/resources/META-INF/mods.toml` 中声明依赖：

```toml
[[dependencies.enchantedmod]]
modId="curios"
mandatory=true
versionRange="[5.0.0,)"
ordering="AFTER"
side="BOTH"
```

**重要说明：**
- `mandatory=true`：Curios 是必需依赖，没有它 Mod 无法运行
- `versionRange="[5.0.0,)"`：支持 5.0.0 及以上版本（包括 beta 版本）
- `ordering="AFTER"`：确保 Curios 在你的 Mod 之前加载

---

## 项目结构

推荐的项目目录结构：

```
src/main/
├── java/com/enchantment/
│   ├── bean/
│   │   └── curios/                          # 饰品物品类
│   │       ├── BloodSuppressionNecklace.java
│   │       └── HealthLockNecklace.java
│   ├── common/
│   │   ├── EnchantedMod.java                # Mod 主类
│   │   └── ModItems.java                    # 物品注册
│   ├── handler/
│   │   ├── EquipmentHandler.java            # 饰品事件处理
│   │   └── TooltipHandler.java              # 提示文本处理
│   └── utils/
│       └── utils.java                       # 工具类
└── resources/
    ├── META-INF/
    │   └── mods.toml                        # Mod 配置
    ├── assets/enchantedmod/
    │   ├── lang/
    │   │   ├── en_us.json                   # 英文翻译
    │   │   └── zh_cn.json                   # 中文翻译
    │   └── models/item/
    │       ├── blood_suppression_necklace.json
    │       └── health_lock_necklace.json
    └── data/curios/tags/items/
        └── necklace.json                    # 项链槽位标签
```

---

## 必需的包导入

### 饰品物品类

```java
// Curios API 核心接口
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

// Minecraft 基础类
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

// 网络组件（用于提示文本）
import net.minecraft.network.chat.Component;
```

### 事件处理器

```java
// Forge 事件系统
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// Curios API
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
```

---

## 实现饰品物品

### 1. 创建饰品物品类

饰品物品需要实现 `ICurioItem` 接口：

```java
package com.enchantment.bean.curios;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class BloodSuppressionNecklace extends Item implements ICurioItem {
    
    public BloodSuppressionNecklace(Properties properties) {
        super(properties);
    }
    
    // 饰品装备时触发
    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        ICurioItem.super.onEquip(slotContext, prevStack, stack);
        // 装备逻辑
    }
    
    // 饰品卸下时触发
    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        // 卸下逻辑
    }
    
    // 每 tick 执行（饰品已装备时）
    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        ICurioItem.super.curioTick(slotContext, stack);
        // 持续效果逻辑
    }
    
    // 是否可以装备到指定槽位
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
```

### 2. 注册物品

在 `ModItems.java` 中注册饰品：

```java
package com.enchantment.common;

import com.enchantment.bean.curios.BloodSuppressionNecklace;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = 
        DeferredRegister.create(ForgeRegistries.ITEMS, EnchantedMod.MODID);
    
    public static final RegistryObject<Item> BLOOD_SUPPRESSION_NECKLACE = 
        ITEMS.register("blood_suppression_necklace", 
            () -> new BloodSuppressionNecklace(new Item.Properties()));
}
```

### 3. 在主类中注册

```java
package com.enchantment.common;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;

@Mod(EnchantedMod.MODID)
public class EnchantedMod {
    public static final String MODID = "enchantedmod";
    
    // Forge 要求 Mod 主类必须有一个公共的无参构造函数
    public EnchantedMod() {
        IEventBus modEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        
        // 注册物品
        ModItems.ITEMS.register(modEventBus);
    }
}
```

---

## 配置文件

### 1. Curios 槽位标签

在 `src/main/resources/data/curios/tags/items/` 目录下创建槽位标签文件。

**示例：necklace.json**

```json
{
  "replace": false,
  "values": [
    "enchantedmod:blood_suppression_necklace",
    "enchantedmod:health_lock_necklace"
  ]
}
```

**说明：**
- `replace: false`：不替换原有标签，追加到现有列表
- `values`：包含在该槽位的物品列表

**常见槽位类型：**
- `necklace` - 项链
- `ring` - 戒指
- `belt` - 腰带
- `bracelet` - 手镯
- `charm` - 挂饰
- `back` - 背部
- `head` - 头部（非盔甲）

### 2. 物品模型

在 `src/main/resources/assets/enchantedmod/models/item/` 下创建物品模型：

**blood_suppression_necklace.json**

```json
{
  "parent": "item/generated",
  "textures": {
    "layer0": "enchantedmod:item/blood_suppression_necklace"
  }
}
```

### 3. 语言文件

**zh_cn.json**

```json
{
  "item.enchantedmod.blood_suppression_necklace": "血液抑制项链",
  "item.enchantedmod.blood_suppression_necklace.tooltip": "佩戴后锁定生命值上限"
}
```

**en_us.json**

```json
{
  "item.enchantedmod.blood_suppression_necklace": "Blood Suppression Necklace",
  "item.enchantedmod.blood_suppression_necklace.tooltip": "Locks maximum health when worn"
}
```

---

## 常见问题与解决方案

### 问题 1：NoSuchMethodException - Mod 主类无法实例化

**错误信息：**
```
java.lang.NoSuchMethodException: com.enchantment.common.EnchantedMod.<init>()
```

**原因：** Forge 通过反射创建 Mod 实例时，找不到无参构造函数。

**解决方案：**

```java
@Mod(EnchantedMod.MODID)
public class EnchantedMod {
    // ✅ 正确：提供公共无参构造函数
    public EnchantedMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // 初始化代码
    }
    
    // ❌ 错误：仅提供带参构造函数
    // public EnchantedMod(IEventBus modEventBus) { ... }
}
```

---

### 问题 2：依赖版本不匹配

**错误信息：**
```
Mod 'enchantedmod' requires curios version [5.2.0,) but found 5.2.0-beta.3+1.20.1
```

**原因：** `mods.toml` 中的版本范围不包含 beta 版本。

**解决方案：**

```toml
# ✅ 正确：使用较宽松的版本范围
[[dependencies.enchantedmod]]
modId="curios"
versionRange="[5.0.0,)"

# ❌ 错误：版本范围过于严格
# versionRange="[5.2.0,)"
```

---

### 问题 3：饰品无法装备

**症状：** 物品无法放入 Curios 槽位。

**可能原因：**

1. **未创建槽位标签文件**
   - 检查 `data/curios/tags/items/` 目录是否存在对应的 JSON 文件
   - 确保文件名与槽位类型匹配（如 `necklace.json`）

2. **物品 ID 错误**
   - 检查 JSON 中的物品 ID 格式：`modid:item_name`
   - 确保与注册时的 ID 一致

3. **未实现 ICurioItem 接口**
   - 确保物品类实现了 `ICurioItem` 接口

**解决方案：**

```json
// data/curios/tags/items/necklace.json
{
  "replace": false,
  "values": [
    "enchantedmod:blood_suppression_necklace"  // 确保 ID 正确
  ]
}
```

---

### 问题 4：Curios API 符号无法解析

**错误信息：**
```
Cannot resolve symbol 'CuriosApi'
```

**原因：** Curios 依赖未正确加载。

**解决方案：**

1. **刷新 Gradle 依赖：**
   ```powershell
   .\gradlew --refresh-dependencies
   ```

2. **检查 `build.gradle` 配置：**
   ```gradle
   repositories {
       maven {
           name = "Curios"
           url = "https://maven.theillusivec4.top/"
       }
   }
   
   dependencies {
       implementation fg.deobf("top.theillusivec4.curios:curios-forge:5.2.0-beta.3+1.20.1")
   }
   ```

3. **重新构建项目：**
   ```powershell
   .\gradlew clean build
   ```

---

### 问题 5：Mixin 配置错误

**错误信息：**
```
Mixin configuration error
```

**原因：** Mixin 配置文件不完整。

**解决方案：**

确保 `src/main/resources/enchantedmod.mixins.json` 配置正确：

```json
{
  "required": true,
  "minVersion": "0.8",
  "package": "com.enchantment.mixin",
  "compatibilityLevel": "JAVA_17",
  "refmap": "enchantedmod.refmap.json",
  "mixins": [],
  "client": [],
  "injectors": {
    "defaultRequire": 1
  }
}
```

---

### 问题 6：饰品效果不生效

**症状：** 饰品装备后，预期效果没有触发。

**检查清单：**

1. **事件注册**
   ```java
   // 在主类中注册事件总线
   MinecraftForge.EVENT_BUS.register(new EquipmentHandler());
   ```

2. **使用正确的检测方法**
   ```java
   @SubscribeEvent
   public void onLivingUpdate(LivingEvent.LivingTickEvent event) {
       if (event.getEntity() instanceof Player player) {
           // 检查玩家是否装备了指定饰品
           CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
               Optional<SlotResult> result = handler.findFirstCurio(ModItems.BLOOD_SUPPRESSION_NECKLACE.get());
               if (result.isPresent()) {
                   // 饰品已装备，执行效果
               }
           });
       }
   }
   ```

3. **检查副作用（Side）**
   - 确保逻辑在正确的一侧执行（客户端或服务器）
   - 游戏逻辑通常在服务器端执行

---

## 最佳实践

### 1. 饰品命名规范

- **Java 类名**：使用 PascalCase，如 `BloodSuppressionNecklace`
- **注册 ID**：使用 snake_case，如 `blood_suppression_necklace`
- **文件名**：与注册 ID 一致

### 2. 代码组织

- **分离关注点**：饰品类只负责物品定义，效果逻辑放在事件处理器中
- **使用独立包**：将饰品相关代码放在 `bean/curios/` 包下
- **统一注册**：所有物品在 `ModItems` 类中统一注册

### 3. 性能优化

```java
// ❌ 避免：每 tick 都创建新对象
@Override
public void curioTick(SlotContext slotContext, ItemStack stack) {
    LivingEntity entity = slotContext.entity();
    if (entity.level().isClientSide) return;  // 客户端不执行
    
    // 频繁操作
}

// ✅ 推荐：减少不必要的计算
private int tickCounter = 0;

@Override
public void curioTick(SlotContext slotContext, ItemStack stack) {
    if (++tickCounter % 20 != 0) return;  // 每秒执行一次
    
    LivingEntity entity = slotContext.entity();
    if (entity.level().isClientSide) return;
    
    // 执行逻辑
}
```

### 4. 资源文件管理

- **纹理尺寸**：饰品图标推荐 16x16 像素
- **文件格式**：使用 PNG 格式，支持透明通道
- **路径规范**：纹理文件放在 `assets/modid/textures/item/` 下

### 5. 测试建议

1. **功能测试**
   - 测试饰品是否能正确装备和卸下
   - 验证效果是否按预期工作
   - 检查多个饰品同时装备时的行为

2. **兼容性测试**
   - 与其他 Curios 饰品的兼容性
   - 在多人游戏中的表现
   - 死亡/重生后的状态保持

3. **性能测试**
   - 使用 `/debug start` 和 `/debug stop` 检查性能影响
   - 监控 tick 时间，确保不超过 50ms

---

## 调试技巧

### 1. 查看已装备的饰品

```java
CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
    handler.getCurios().forEach((identifier, stacksHandler) -> {
        System.out.println("Slot: " + identifier);
        for (int i = 0; i < stacksHandler.getSlots(); i++) {
            ItemStack stack = stacksHandler.getStacks().getStackInSlot(i);
            if (!stack.isEmpty()) {
                System.out.println("  - " + stack.getItem().toString());
            }
        }
    });
});
```

### 2. 日志记录

```java
private static final Logger LOGGER = LogUtils.getLogger();

@Override
public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
    LOGGER.info("Equipped: {} by {}", stack.getItem(), slotContext.entity().getName().getString());
}
```

### 3. 使用 IDE 调试器

- 在关键方法（如 `curioTick`、`onEquip`）设置断点
- 检查变量状态和执行流程
- 确认事件是否被正确触发

---

## 参考资源

- **Curios API 官方文档**：https://github.com/TheIllusiveC4/Curios/wiki
- **Forge 文档**：https://docs.minecraftforge.net/
- **示例项目**：Enigmatic Legacy（参考 `cs/Enigmatic-Legacy-1.20.X/` 目录）

---

## 版本兼容性

| Minecraft | Forge       | Curios                       | 状态 |
|-----------|-------------|------------------------------|------|
| 1.20.1    | 47.1.43+    | 5.2.0-beta.3+1.20.1          | ✅ 当前 |
| 1.20.1    | 47.0.0+     | 5.1.0+1.20.1                 | ⚠️ 部分兼容 |
| 1.19.4    | 45.0.0+     | 5.0.0+1.19.4                 | ❌ 不兼容 |

---

## 更新日志

### 2025-12-26
- 初始版本
- 基于 Curios 5.2.0-beta.3+1.20.1
- 支持 Minecraft 1.20.1 / Forge 47.1.43+
- 解决了 NoSuchMethodException 问题
- 完善了项目结构和配置说明

---

**最后更新：** 2025-12-26  
**适用版本：** Minecraft 1.20.1, Forge 47.1.43+, Curios 5.2.0-beta.3+1.20.1
