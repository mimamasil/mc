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
 * 【GlobalLootModifier 系统】
 * Forge 提供的战利品表修改系统，允许模组在不覆盖原版战利品表的情况下，
 * 向特定宝箱、生物掉落、方块挖掘等场景添加或修改战利品。
 * 
 * 【注册流程】
 * 1. 创建 DeferredRegister 注册器
 * 2. 注册各个 LootModifier 的 Codec
 * 3. 在模组主类中调用 register 方法
 * 4. 通过数据包 JSON 配置具体参数
 */
public class ModLootModifiers {
    
    /**
     * DeferredRegister - 延迟注册器
     * 
     * 用于向 Forge 的 GLOBAL_LOOT_MODIFIER_SERIALIZERS 注册表中注册 Codec。
     * 每个 LootModifier 类型需要一个唯一的 Codec 来处理配置序列化。
     */
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = 
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EnchantedMod.MODID);
    
    /**
     * 注册末地城附魔书修改器
     * 
     * 注册名：treasure_loot
     * 对应数据包路径：data/enchantedmod/loot_modifiers/end_city_treasure_loots.json
     */
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> TREASURE_LOOT =
            LOOT_MODIFIER_SERIALIZERS.register("treasure_loot", 
                    TreasureLootModifier.CODEC);
    
    /**
     * 将注册器绑定到事件总线
     * 
     * 必须在模组主类的构造函数中调用，确保注册器在正确的时间点注册。
     * 
     * @param eventBus Forge 事件总线
     */
    public static void register(IEventBus eventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
