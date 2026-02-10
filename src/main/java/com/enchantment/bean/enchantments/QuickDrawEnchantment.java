package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 快速拉弓附魔 - 弓类专属
 * 
 * 【特有机制】
 * 加快拉弓蓄力速度，让箭矢更快达到满蓄力状态。
 * 每级提供固定百分比的拉弓速度加成。
 * 
 * 【与自动释放的配合】
 * 快速拉弓减少蓄力时间 → 自动释放更快触发
 * 两者配合可实现"速射"效果。
 * 
 * 【核心逻辑位置】
 * 实际拉弓速度修改逻辑在 QuickDrawHandler 类中处理。
 * 本类只定义附魔属性和兼容性检查。
 */
public class QuickDrawEnchantment extends Enchantment {

    public QuickDrawEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.BOW, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.quickDrawMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return 12 + (level - 1) * 8;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public boolean isTreasureOnly() {
        return false;
    }

    @Override
    public boolean isTradeable() {
        return true;
    }

    @Override
    public boolean isDiscoverable() {
        return true;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack) || super.canEnchant(stack);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack);
    }

    /**
     * 检查物品是否在配置的兼容列表中
     */
    private boolean isItemInCompatibleList(ItemStack stack) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) {
            return false;
        }
        String itemIdString = itemId.toString();
        return EnchantmentConfig.bowEnchantmentCompatibleItems.stream()
                .anyMatch(id -> id.equals(itemIdString));
    }

    @Override
    public Component getFullname(int level) {
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".quick_draw");
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        return component.withStyle(ChatFormatting.AQUA);
    }
}
