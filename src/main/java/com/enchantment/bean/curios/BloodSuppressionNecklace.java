package com.enchantment.bean.curios;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 血压项链 - 将佩戴者的生命值锁定在1点，无法回血
 * 
 * ========================================
 * 【核心概念 - Curios API】
 * ----------------------------------------
 * Curios 是一个流行的 Minecraft 模组，它为游戏添加了额外的饰品装备槽位
 * （如项链、戒指、护身符等），类似于泰拉瑞亚的饰品系统。
 * 
 * 要创建一个 Curios 饰品，需要：
 * 1. 继承 Item 类（所有物品的基础类）
 * 2. 实现 ICurioItem 接口（Curios 提供的饰品能力接口）
 * 
 * ========================================
 * 【继承分析】
 * ----------------------------------------
 * 1. extends Item
 *    - Item 是 Minecraft 中所有物品的基础类
 *    - 提供了物品的基本功能：耐久度、最大堆叠数、物品属性等
 *    - Properties 参数用于配置物品的基础属性（如耐久、创造模式标签页等）
 * 
 * 2. implements ICurioItem
 *    - ICurioItem 是 Curios API 定义的核心接口
 *    - 实现此接口表示该物品可以被装备到 Curios 的饰品槽位中
 *    - 提供了饰品生命周期钩子：onEquip（装备时）、onUnequip（卸下时）、curioTick（每刻 tick）等
 *    - 默认方法已在接口中实现，只需要重写需要自定义的方法
 * 
 * ========================================
 * 【发现问题】
 * ----------------------------------------
 * 当前代码只在 onEquip() 中将血量设为1，但：
 * - 玩家之后仍然可以通过食物、药水等方式回血
 * - 没有实现真正的"锁定在1点"效果
 * 
 * 要实现完整功能，需要在 BloodSuppressionHandler 中添加事件监听：
 * - LivingHealEvent：阻止生命值恢复
 * - LivingDamageEvent 或 PlayerTickEvent：如果血量>1则强制设为1
 */
public class BloodSuppressionNecklace extends Item implements ICurioItem {
    
    /**
     * 构造函数 - 创建项链实例时调用
     * 
     * @param properties 物品属性对象，包含：
     *                   - durability(耐久值)：设置物品耐久
     *                   - tab(创造模式标签页)：物品在创造模式中的分类
     *                   - stacksTo(最大堆叠数)：默认64
     *                   - rarity(稀有度)：物品显示颜色
     *                   
     * super(properties) 调用父类 Item 的构造函数，将属性传递给底层
     */
    public BloodSuppressionNecklace(Properties properties) {
        super(properties);
    }

    /**
     * 添加物品提示文本（鼠标悬停时显示的说明）
     * 
     * 【方法来源】：重写 Item 类的方法
     * 【触发时机】：客户端渲染物品tooltip时自动调用
     * 
     * @param stack   当前物品堆栈（包含物品类型和NBT数据）
     * @param level   当前游戏世界
     * @param tooltip 提示文本列表，可以添加多行
     * @param flag    提示标志（如是否是高级模式F3+H）
     */
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        // Component.literal 创建纯文本组件
        // withStyle 添加样式：RED(红色)、BOLD(粗体)、AQUA(青色)等
        tooltip.add(Component.literal("将生命值锁定在1点").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        tooltip.add(Component.literal("无法通过任何方式恢复生命值").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.literal("佩戴位置: 项链").withStyle(ChatFormatting.AQUA));
        
        // 调用父类方法，保留原版物品的默认提示（如附魔信息）
        super.appendHoverText(stack, level, tooltip, flag);
    }

    /**
     * 是否可以通过右键直接装备
     * 
     * 【方法来源】：重写 ICurioItem 接口的方法
     * 【作用】：允许玩家手持物品时右键点击直接装备到对应的 Curios 槽位
     *          而不需要打开装备界面手动放置
     * 
     * @param slotContext 槽位上下文，包含装备槽信息、实体等
     * @param stack       要装备的物品
     * @return true 表示允许右键装备，false 表示不允许
     */
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true; // 允许右键直接装备，提升用户体验
    }

    /**
     * 装备时触发的方法
     * 
     * 【方法来源】：重写 ICurioItem 接口的方法
     * 【触发时机】：当玩家将此物品装备到 Curios 槽位时立即调用
     * 【重要】：此方法在服务端和客户端都会执行，需要判断 side
     * 
     * @param slotContext 槽位上下文，包含：
     *                    - entity()：佩戴此饰品的实体（玩家或生物）
     *                    - slot()：槽位标识符
     *                    - index()：槽位索引
     * @param prevStack   该槽位之前装备的物品（如果是空槽则为EMPTY）
     * @param stack       新装备的物品（即当前项链）
     */
    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        // 获取佩戴此饰品的实体
        LivingEntity entity = slotContext.entity();
        
        // isClientSide 判断是否在客户端（逻辑端判断）
        // 注意：Minecraft 是客户端-服务端分离架构，很多操作只需要在服务端执行一次
        // 在客户端执行可能导致视觉不同步或重复计算
        if (!entity.level().isClientSide && entity.getHealth() > 1.0F) {
            // setHealth 设置实体生命值，1.0F = 半颗心（Minecraft中1点血量=半颗心）
            entity.setHealth(1.0F);
        }
        
        // 调用父接口的默认实现，确保其他饰品逻辑正常执行
        // 这是实现接口时的标准做法，保留默认行为
        ICurioItem.super.onEquip(slotContext, prevStack, stack);
    }
}
