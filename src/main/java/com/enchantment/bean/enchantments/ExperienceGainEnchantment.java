// src/main/java/com/enchantment/bean/enchantments/ExperienceGainEnchantment.java
package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 经验获取附魔 - 攻击生物时给予额外经验值
 * 
 * ========================================
 * 【Enchantment 基类 - 核心概念】
 * ----------------------------------------
 * Enchantment 是 Minecraft 中所有附魔的基类。
 * 要创建自定义附魔，需要继承此类并重写相关方法。
 * 
 * ========================================
 * 【构造函数参数详解】
 * ----------------------------------------
 * super(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots)
 * 
 * 1. Rarity（稀有度）- 影响获得难度和附魔颜色
 *    - COMMON:   常见（白色）
 *    - UNCOMMON: 罕见（黄色）
 *    - RARE:     稀有（青色）
 *    - VERY_RARE: 非常稀有（紫色）
 * 
 * 2. EnchantmentCategory（附魔类别）- 决定可附魔的物品类型
 *    - ARMOR:        护甲（头盔、胸甲、护腿、靴子）
 *    - WEAPON:       武器（剑、斧）
 *    - DIGGER:       挖掘工具（镐、铲、锄）
 *    - BOW:          弓
 *    - FISHING_ROD:  钓鱼竿
 *    - BREAKABLE:    可损坏物品（所有有耐久度的物品）
 *    - VANISHABLE:   可消失物品（死亡时消失）
 *    - 也可自定义类别
 * 
 * 3. EquipmentSlot[]（装备槽位数组）- 附魔生效的槽位
 *    - MAINHAND:  主手
 *    - OFFHAND:   副手
 *    - HEAD:      头部
 *    - CHEST:     胸部
 *    - LEGS:      腿部
 *    - FEET:      脚部
 * 
 * ========================================
 * 【核心方法说明】
 * ----------------------------------------
 * - getMaxLevel():       附魔最高等级（如 5 级）
 * - getMinCost(level):   附魔所需最低经验等级（附魔台）
 * - getMaxCost(level):   附魔所需最高经验等级
 * - isTreasureOnly():    是否只能通过宝箱/交易获得（true=附魔台无法获得）
 * - isTradeable():       是否与村民交易获得
 * - isDiscoverable():    是否在附魔台中随机出现
 * - checkCompatibility():与其他附魔的兼容性检查
 * - getFullname():       附魔名称显示（可自定义颜色和格式）
 * 
 * 【钩子方法 - 触发时机】
 * ----------------------------------------
 * - doPostAttack():  攻击生物后触发（本类使用此方法）
 * - doPostHurt():    受到伤害后触发
 * 
 * ========================================
 * 【本类特有逻辑】
 * ----------------------------------------
 * 通过 doPostAttack() 钩子，在玩家攻击生物时给予额外经验值。
 * 经验值 = 基础值 + (等级 - 1) * 每级增加值
 */
public class ExperienceGainEnchantment extends Enchantment {
    
    public ExperienceGainEnchantment() {
        // 非常稀有、武器类别、主副手生效
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMaxLevel() {
        // 从配置读取最大等级
        return EnchantmentConfig.specialEnchantmentMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        // 等级越高，所需经验越多（线性增长）
        return 15 + (level - 1) * 9;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 50;
    }

    @Override
    public boolean isTreasureOnly() {
        return true; // 宝藏附魔（只能通过宝箱/交易获得）
    }

    @Override
    public boolean isTradeable() {
        return false; // 不可与村民交易获得
    }

    @Override
    public boolean isDiscoverable() {
        return false; // 不在附魔台中随机出现
    }

    @Override
    public Component getFullname(int level) {
        // 自定义金色显示
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".experience_gain");
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        return component.withStyle(ChatFormatting.GOLD);
    }

    /**
     * 攻击后触发 - 本附魔的核心逻辑
     * 
     * 触发时机：玩家使用带有此附魔的武器攻击生物后
     * 执行逻辑：给予玩家额外经验值
     * 
     * @param user  使用附魔武器的攻击者（玩家）
     * @param target 被攻击的目标实体
     * @param level  附魔等级
     */
    @Override
    public void doPostAttack(LivingEntity user, Entity target, int level) {
        // 只在服务端执行（经验值修改是数据操作）
        // user instanceof Player: 确保攻击者是玩家
        // target instanceof LivingEntity: 确保目标是生物（经验值只给击杀生物）
        if (user instanceof Player player && target instanceof LivingEntity && !user.level().isClientSide) {
            if (EnchantmentConfig.experienceGainEnabled) {
                // 计算公式：基础值 + (等级 - 1) * 每级增加值
                int experience = EnchantmentConfig.experienceBaseAmount 
                               + (level - 1) * EnchantmentConfig.experiencePerLevel;
                player.giveExperiencePoints(experience);
            }
        }
        super.doPostAttack(user, target, level);
    }
}
