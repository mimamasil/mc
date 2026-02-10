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
 * 自动释放附魔 - 弓类专属
 * 
 * 【特有机制】
 * 当拉弓时间达到满蓄力时自动释放箭矢。
 * 与快速拉弓附魔配合效果更佳。
 * 
 * 【兼容性处理】
 * 除了标准的 BowItem，还支持配置列表中的自定义弓类物品。
 * 通过配置可以添加其他模组的弓（如 twilightforest:ender_bow）。
 * 
 * 【核心逻辑位置】
 * 实际自动释放逻辑在 AutoReleaseHandler 类中处理。
 * 本类只定义附魔属性和兼容性检查。
 */
public class AutoReleaseEnchantment extends Enchantment {

    public AutoReleaseEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.BOW, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public int getMinCost(int level) {
        return 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 50;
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

    /**
     * 检查物品是否可以被附魔（铁砧/命令使用）
     * 优先检查 BowItem，其次检查配置列表
     */
    @Override
    public boolean canEnchant(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack) || super.canEnchant(stack);
    }

    /**
     * 检查物品是否可以在附魔台中获得此附魔
     */
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack);
    }

    /**
     * 检查物品是否在配置的兼容列表中
     * 用于支持其他模组的自定义弓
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
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".auto_release");
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        return component.withStyle(ChatFormatting.AQUA);
    }
}
