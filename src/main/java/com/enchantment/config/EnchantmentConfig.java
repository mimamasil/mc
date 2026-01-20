// EnchantmentConfig.java
package com.enchantment.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.Arrays;
import java.util.List;

@Mod.EventBusSubscriber(modid = "enchantedmod", bus = Mod.EventBusSubscriber.Bus.MOD)
public class EnchantmentConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // 你的自定义附魔配置项
    public static final ForgeConfigSpec.BooleanValue SPECIAL_ENCHANTMENT_ENABLED = BUILDER
            .comment("启用特殊附魔")
            .define("specialEnchantmentEnabled", true);

    public static final ForgeConfigSpec.IntValue SPECIAL_ENCHANTMENT_MAX_LEVEL = BUILDER
            .comment("特殊附魔最高等级")
            .defineInRange("specialEnchantmentMaxLevel", 10, 1, 20);
            
    // Experience Gain Enchantment 配置
    public static final ForgeConfigSpec.BooleanValue EXPERIENCE_GAIN_ENABLED = BUILDER
            .comment("启用经验获取附魔")
            .define("experienceGainEnabled", true);

    public static final ForgeConfigSpec.IntValue EXPERIENCE_BASE_AMOUNT = BUILDER
            .comment("基础经验值奖励 基础 + (等级 - 1) * 系数")
            .defineInRange("experienceBaseAmount", 10, 1, 100);

    public static final ForgeConfigSpec.IntValue EXPERIENCE_PER_LEVEL = BUILDER
            .comment("每级增加的经验值 基础 + (等级 - 1) * 系数")
            .defineInRange("experiencePerLevel", 5, 1, 50);

    // Power Boost Enchantment 配置
    public static final ForgeConfigSpec.DoubleValue POWER_BOOST_MULTIPLIER = BUILDER
            .comment("力量增强附魔倍数系数 （基数+等级*系数）*附魔总数")
            .defineInRange("powerBoostMultiplier", 0.2, 0.01, 1.0);

    public static final ForgeConfigSpec.DoubleValue POWER_BOOST_BASE = BUILDER
            .comment("力量增强附魔基础值 （基数+等级*系数）*附魔总数")
            .defineInRange("powerBoostBase", 1.0, 0.1, 5.0);

    // Armor Reinforcement Enchantment 配置
    public static final ForgeConfigSpec.DoubleValue ARMOR_REINFORCEMENT_ARMOR_FACTOR = BUILDER
            .comment("护甲强化附魔护甲系数 附魔总数*附魔系数*等级")
            .defineInRange("armorReinforcementArmorFactor", 0.02, 0.001, 0.1);

    public static final ForgeConfigSpec.DoubleValue ARMOR_REINFORCEMENT_TOUGHNESS_FACTOR = BUILDER
            .comment("护甲强化附魔韧性系数 附魔总数*附魔系数*等级")
            .defineInRange("armorReinforcementToughnessFactor", 1.0, 0.1, 5.0);

    // 弓类附魔通用配置
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BOW_ENCHANTMENT_COMPATIBLE_ITEMS = BUILDER
            .comment("可以附加弓类附魔的物品ID列表（格式: modid:item_name）",
                     "影响所有弓类附魔（自动射击、快速拉弓等）",
                     "默认所有继承BowItem的物品都可以使用，此列表用于额外添加其他模组的弓",
                     "示例: [\"minecraft:bow\", \"twilightforest:ender_bow\", \"iceandfire:dragon_bow\"]")
            .defineList("bowEnchantmentCompatibleItems", 
                Arrays.asList("minecraft:bow"), 
                obj -> obj instanceof String);

    // Quick Draw Enchantment 配置
    public static final ForgeConfigSpec.IntValue QUICK_DRAW_MAX_LEVEL = BUILDER
            .comment("快速拉弓附魔最高等级")
            .defineInRange("quickDrawMaxLevel", 5, 1, 20);

    public static final ForgeConfigSpec.DoubleValue QUICK_DRAW_SPEED_PER_LEVEL = BUILDER
            .comment("快速拉弓每级增加的速度百分比（0.1 = 10%）")
            .defineInRange("quickDrawSpeedPerLevel", 0.1, 0.01, 1.0);

    // ==================== 命定装备系统配置 ====================
    
    public static final ForgeConfigSpec.BooleanValue CURSED_SYSTEM_ENABLED = BUILDER
            .comment("启用命定装备系统")
            .define("cursedSystem.enabled", true);

    public static final ForgeConfigSpec.IntValue CURSED_MAX_TIER = BUILDER
            .comment("命定装备最高Tier等级")
            .defineInRange("cursedSystem.maxTier", 10, 1, 100);

    public static final ForgeConfigSpec.IntValue CURSED_XP_PER_TIER = BUILDER
            .comment("每升一级Tier所需经验值")
            .defineInRange("cursedSystem.xpPerTier", 200, 50, 10000);

    public static final ForgeConfigSpec.DoubleValue CURSED_XP_ABSORB_RATE = BUILDER
            .comment("命定装备吸收经验比例（击杀经验的百分比）")
            .defineInRange("cursedSystem.xpAbsorbRate", 0.25, 0.01, 1.0);

    // 属性加成配置
    public static final ForgeConfigSpec.DoubleValue CURSED_ATTACK_DAMAGE_PER_TIER = BUILDER
            .comment("每级Tier增加的攻击伤害")
            .defineInRange("cursedSystem.attackDamagePerTier", 0.5, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue CURSED_ATTACK_SPEED_PER_TIER = BUILDER
            .comment("每级Tier增加的攻击速度百分比")
            .defineInRange("cursedSystem.attackSpeedPerTier", 0.02, 0.01, 0.5);

    public static final ForgeConfigSpec.DoubleValue CURSED_ARMOR_PER_TIER = BUILDER
            .comment("每级Tier增加的护甲值")
            .defineInRange("cursedSystem.armorPerTier", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue CURSED_MOVE_SPEED_PER_TIER = BUILDER
            .comment("每级Tier增加的移动速度百分比")
            .defineInRange("cursedSystem.moveSpeedPerTier", 0.01, 0.005, 0.1);

    public static final ForgeConfigSpec.IntValue CURSED_MAX_MOVE_SPEED_STACKS = BUILDER
            .comment("移动速度加成最大叠加次数（靴子专属）")
            .defineInRange("cursedSystem.maxMoveSpeedStacks", 5, 1, 20);

    // 属性分配权重
    public static final ForgeConfigSpec.IntValue CURSED_WEIGHT_ATTACK_DAMAGE = BUILDER
            .comment("升级时获得攻击伤害的权重")
            .defineInRange("cursedSystem.weightAttackDamage", 40, 0, 100);

    public static final ForgeConfigSpec.IntValue CURSED_WEIGHT_ATTACK_SPEED = BUILDER
            .comment("升级时获得攻击速度的权重")
            .defineInRange("cursedSystem.weightAttackSpeed", 30, 0, 100);

    public static final ForgeConfigSpec.IntValue CURSED_WEIGHT_ARMOR = BUILDER
            .comment("升级时获得护甲值的权重")
            .defineInRange("cursedSystem.weightArmor", 20, 0, 100);

    public static final ForgeConfigSpec.IntValue CURSED_WEIGHT_MOVE_SPEED = BUILDER
            .comment("升级时获得移动速度的权重（靴子专属）")
            .defineInRange("cursedSystem.weightMoveSpeed", 10, 0, 100);

    // 弹射物和拉弓速度配置
    public static final ForgeConfigSpec.DoubleValue CURSED_PROJECTILE_SPEED_PER_TIER = BUILDER
            .comment("每级Tier增加的弹射物速度百分比（弓、弩、三叉戟等）")
            .defineInRange("cursedSystem.projectileSpeedPerTier", 0.05, 0.01, 0.5);

    public static final ForgeConfigSpec.DoubleValue CURSED_DRAW_SPEED_PER_TIER = BUILDER
            .comment("每级Tier增加的拉弓速度百分比（减少蓄力时间）")
            .defineInRange("cursedSystem.drawSpeedPerTier", 0.06, 0.01, 0.5);

    public static final ForgeConfigSpec.DoubleValue CURSED_TRIDENT_CHARGE_PER_TIER = BUILDER
            .comment("每级Tier减少的三叉戟蓄力时间百分比")
            .defineInRange("cursedSystem.tridentChargePerTier", 0.08, 0.01, 0.5);

    // 快速拉弓附魔弹射物速度加成
    public static final ForgeConfigSpec.DoubleValue QUICK_DRAW_PROJECTILE_SPEED_PER_LEVEL = BUILDER
            .comment("快速拉弓附魔每级增加的弹射物速度百分比")
            .defineInRange("quickDrawProjectileSpeedPerLevel", 0.05, 0.01, 0.5);

    // 惩罚配置
    public static final ForgeConfigSpec.DoubleValue CURSED_LOOT_REDUCTION_BASE = BUILDER
            .comment("命定装备基础掉落物减少比例")
            .defineInRange("cursedSystem.lootReductionBase", 0.5, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue CURSED_LOOT_REDUCTION_PER_PIECE = BUILDER
            .comment("每件额外命定装备增加的掉落物减少比例（公式: base + base * perPiece * n）")
            .defineInRange("cursedSystem.lootReductionPerPiece", 0.1, 0.0, 0.5);

    // 经验消耗配置
    public static final ForgeConfigSpec.IntValue CURSED_EMBED_COST_LEVELS = BUILDER
            .comment("镶嵌经验之种消耗的经验等级")
            .defineInRange("cursedSystem.embedCostLevels", 15, 1, 100);

    public static final ForgeConfigSpec.IntValue CURSED_PURIFY_COST_LEVELS = BUILDER
            .comment("净化之布解除绑定消耗的经验等级")
            .defineInRange("cursedSystem.purifyCostLevels", 30, 1, 100);


    public static final ForgeConfigSpec SPEC = BUILDER.build();

    // 公共访问变量
    public static boolean experienceGainEnabled;
    public static int experienceBaseAmount;
    public static int experiencePerLevel;
    // Power Boost 配置变量
    public static double powerBoostMultiplier;
    public static double powerBoostBase;

    // Armor Reinforcement 配置变量
    public static double armorReinforcementArmorFactor;
    public static double armorReinforcementToughnessFactor;

    public static boolean specialEnchantmentEnabled;
    public static int specialEnchantmentMaxLevel;

    // 弓类附魔通用配置变量
    public static List<? extends String> bowEnchantmentCompatibleItems;

    // Quick Draw 配置变量
    public static int quickDrawMaxLevel;
    public static double quickDrawSpeedPerLevel;

    // 命定系统配置变量
    public static boolean cursedSystemEnabled;
    public static int cursedMaxTier;
    public static int cursedXpPerTier;
    public static double cursedXpAbsorbRate;
    public static double cursedAttackDamagePerTier;
    public static double cursedAttackSpeedPerTier;
    public static double cursedArmorPerTier;
    public static double cursedMoveSpeedPerTier;
    public static int cursedMaxMoveSpeedStacks;
    public static int cursedWeightAttackDamage;
    public static int cursedWeightAttackSpeed;
    public static int cursedWeightArmor;
    public static int cursedWeightMoveSpeed;
    public static double cursedLootReductionBase;
    public static double cursedLootReductionPerPiece;
    public static int cursedEmbedCostLevels;
    public static int cursedPurifyCostLevels;
    public static double cursedProjectileSpeedPerTier;
    public static double cursedDrawSpeedPerTier;
    public static double cursedTridentChargePerTier;
    public static double quickDrawProjectileSpeedPerLevel;

    @net.minecraftforge.eventbus.api.SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        // 加载配置值
        experienceGainEnabled = EXPERIENCE_GAIN_ENABLED.get();
        experienceBaseAmount = EXPERIENCE_BASE_AMOUNT.get();
        experiencePerLevel = EXPERIENCE_PER_LEVEL.get();
        specialEnchantmentEnabled = SPECIAL_ENCHANTMENT_ENABLED.get();
        specialEnchantmentMaxLevel = SPECIAL_ENCHANTMENT_MAX_LEVEL.get();
        // 加载 Power Boost 配置
        powerBoostMultiplier = POWER_BOOST_MULTIPLIER.get();
        powerBoostBase = POWER_BOOST_BASE.get();

        // 加载 Armor Reinforcement 配置
        armorReinforcementArmorFactor = ARMOR_REINFORCEMENT_ARMOR_FACTOR.get();
        armorReinforcementToughnessFactor = ARMOR_REINFORCEMENT_TOUGHNESS_FACTOR.get();

        // 加载弓类附魔通用配置
        bowEnchantmentCompatibleItems = BOW_ENCHANTMENT_COMPATIBLE_ITEMS.get();

        // 加载 Quick Draw 配置
        quickDrawMaxLevel = QUICK_DRAW_MAX_LEVEL.get();
        quickDrawSpeedPerLevel = QUICK_DRAW_SPEED_PER_LEVEL.get();

        // 加载命定系统配置
        cursedSystemEnabled = CURSED_SYSTEM_ENABLED.get();
        cursedMaxTier = CURSED_MAX_TIER.get();
        cursedXpPerTier = CURSED_XP_PER_TIER.get();
        cursedXpAbsorbRate = CURSED_XP_ABSORB_RATE.get();
        cursedAttackDamagePerTier = CURSED_ATTACK_DAMAGE_PER_TIER.get();
        cursedAttackSpeedPerTier = CURSED_ATTACK_SPEED_PER_TIER.get();
        cursedArmorPerTier = CURSED_ARMOR_PER_TIER.get();
        cursedMoveSpeedPerTier = CURSED_MOVE_SPEED_PER_TIER.get();
        cursedMaxMoveSpeedStacks = CURSED_MAX_MOVE_SPEED_STACKS.get();
        cursedWeightAttackDamage = CURSED_WEIGHT_ATTACK_DAMAGE.get();
        cursedWeightAttackSpeed = CURSED_WEIGHT_ATTACK_SPEED.get();
        cursedWeightArmor = CURSED_WEIGHT_ARMOR.get();
        cursedWeightMoveSpeed = CURSED_WEIGHT_MOVE_SPEED.get();
        cursedLootReductionBase = CURSED_LOOT_REDUCTION_BASE.get();
        cursedLootReductionPerPiece = CURSED_LOOT_REDUCTION_PER_PIECE.get();
        cursedEmbedCostLevels = CURSED_EMBED_COST_LEVELS.get();
        cursedPurifyCostLevels = CURSED_PURIFY_COST_LEVELS.get();
        cursedProjectileSpeedPerTier = CURSED_PROJECTILE_SPEED_PER_TIER.get();
        cursedDrawSpeedPerTier = CURSED_DRAW_SPEED_PER_TIER.get();
        cursedTridentChargePerTier = CURSED_TRIDENT_CHARGE_PER_TIER.get();
        quickDrawProjectileSpeedPerLevel = QUICK_DRAW_PROJECTILE_SPEED_PER_LEVEL.get();
    }
}
