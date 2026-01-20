package com.enchantment.crafting;

import com.enchantment.common.EnchantedMod;
import com.enchantment.common.ModItems;
import com.enchantment.utils.CursedEquipmentManager;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/**
 * 命定锻造配方 - 将装备转化为命定装备
 * 基底: 任何可附魔装备
 * 模板: 命定模板
 * 添加物: 经验之种
 * 输出: 带诅咒NBT的同一件装备
 */
public class CursedSmithingRecipe implements SmithingRecipe {
    
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = 
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, EnchantedMod.MODID);
    
    public static final RegistryObject<RecipeSerializer<CursedSmithingRecipe>> CURSED_SMITHING_SERIALIZER = 
            RECIPE_SERIALIZERS.register("cursed_smithing", Serializer::new);
    
    private final ResourceLocation id;
    
    public CursedSmithingRecipe(ResourceLocation id) {
        this.id = id;
    }
    
    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        // 模板槽位: 命定模板
        return stack.is(ModItems.CURSED_TEMPLATE.get());
    }
    
    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        // 基底槽位: 任何可附魔的装备，且不是已经是命定装备
        return CursedEquipmentManager.canBeCursed(stack) && !CursedEquipmentManager.isCursedEquipment(stack);
    }
    
    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        // 添加物槽位: 经验之种
        return stack.is(ModItems.EXP_SEED.get());
    }
    
    @Override
    public boolean matches(Container container, Level level) {
        ItemStack template = container.getItem(0);
        ItemStack base = container.getItem(1);
        ItemStack addition = container.getItem(2);
        
        return isTemplateIngredient(template) && isBaseIngredient(base) && isAdditionIngredient(addition);
    }
    
    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack base = container.getItem(1);
        ItemStack result = base.copy();
        
        // 应用命定诅咒
        CursedEquipmentManager.applyCurse(result);
        
        return result;
    }
    
    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }
    
    @Override
    public ResourceLocation getId() {
        return id;
    }
    
    @Override
    public RecipeSerializer<?> getSerializer() {
        return CURSED_SMITHING_SERIALIZER.get();
    }
    
    @Override
    public boolean isSpecial() {
        return true; // 动态配方，不显示在配方书中
    }
    
    /**
     * 配方序列化器
     */
    public static class Serializer implements RecipeSerializer<CursedSmithingRecipe> {
        
        @Override
        public CursedSmithingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new CursedSmithingRecipe(id);
        }
        
        @Override
        public @Nullable CursedSmithingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new CursedSmithingRecipe(id);
        }
        
        @Override
        public void toNetwork(FriendlyByteBuf buffer, CursedSmithingRecipe recipe) {
            // 不需要额外数据
        }
    }
}
