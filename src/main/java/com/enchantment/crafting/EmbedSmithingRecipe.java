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
 * 镶嵌锻造配方 - 将经验收集器镶嵌到命定装备
 * 模板: 空（或可选经验之种作为催化剂）
 * 基底: 已是命定装备但未镶嵌
 * 添加物: 经验收集器
 * 输出: 已镶嵌的命定装备（首次使用时绑定玩家）
 */
public class EmbedSmithingRecipe implements SmithingRecipe {
    
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = 
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, EnchantedMod.MODID);
    
    public static final RegistryObject<RecipeSerializer<EmbedSmithingRecipe>> EMBED_SMITHING_SERIALIZER = 
            RECIPE_SERIALIZERS.register("embed_smithing", Serializer::new);
    
    private final ResourceLocation id;
    
    public EmbedSmithingRecipe(ResourceLocation id) {
        this.id = id;
    }
    
    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        // 模板槽位: 经验之种作为催化剂
        return stack.is(ModItems.EXP_SEED.get());
    }
    
    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        // 基底槽位: 已是命定装备但未镶嵌的装备
        return CursedEquipmentManager.isCursedEquipment(stack) && 
               !CursedEquipmentManager.isEmbedded(stack);
    }
    
    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        // 添加物槽位: 经验收集器
        return stack.is(ModItems.EXP_MAGNET.get());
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
        
        // 标记为已镶嵌状态，但暂不绑定玩家（首次使用时绑定）
        CursedEquipmentManager.markEmbedded(result);
        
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
        return EMBED_SMITHING_SERIALIZER.get();
    }
    
    @Override
    public boolean isSpecial() {
        return true; // 动态配方，不显示在配方书中
    }
    
    /**
     * 配方序列化器
     */
    public static class Serializer implements RecipeSerializer<EmbedSmithingRecipe> {
        
        @Override
        public EmbedSmithingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new EmbedSmithingRecipe(id);
        }
        
        @Override
        public @Nullable EmbedSmithingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new EmbedSmithingRecipe(id);
        }
        
        @Override
        public void toNetwork(FriendlyByteBuf buffer, EmbedSmithingRecipe recipe) {
            // 不需要额外数据
        }
    }
}
