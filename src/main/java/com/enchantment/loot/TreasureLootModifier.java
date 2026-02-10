package com.enchantment.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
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

import net.minecraft.util.RandomSource;

import java.util.*;
import java.util.function.Supplier;

/**
 * 通用宝藏战利品修改器
 * 
 * 【功能扩展】
 * 不仅支持附魔书，还支持：
 * 1. 普通物品（钻石、金苹果等）
 * 2. 附魔物品（自带特定附魔的装备）
 * 3. 随机从列表中选择
 * 4. 可配置数量和NBT
 * 
 * 【配置示例】
 * 1. 添加附魔书（原功能）：
 *    "entries": [{"type": "enchanted_book", "enchantments": [...], "level_min": 1, "level_max": 5}]
 * 
 * 2. 添加普通物品：
 *    "entries": [{"type": "item", "item": "minecraft:diamond", "count_min": 2, "count_max": 5}]
 * 
 * 3. 添加附魔装备：
 *    "entries": [{"type": "enchanted_item", "item": "minecraft:diamond_sword", 
 *                 "enchantments": [{"id": "minecraft:sharpness", "level": 5}]}]
 */
public class TreasureLootModifier extends LootModifier {
    
    // 条目类型的枚举
    public enum EntryType {
        ENCHANTED_BOOK,  // 附魔书
        ITEM,            // 普通物品
        ENCHANTED_ITEM   // 附魔物品
    }
    
    /**
     * 单个战利品条目配置
     */
    public record LootEntry(
        EntryType type,                    // 条目类型
        Optional<List<ResourceLocation>> enchantments,  // 附魔列表（ENCHANTED_BOOK用）
        Optional<ResourceLocation> item,   // 物品ID（ITEM/ENCHANTED_ITEM用）
        Optional<Integer> countMin,        // 最小数量
        Optional<Integer> countMax,        // 最大数量
        Optional<Integer> levelMin,        // 最小附魔等级
        Optional<Integer> levelMax,        // 最大附魔等级
        Optional<Map<ResourceLocation, Integer>> itemEnchantments,  // 物品附魔（ENCHANTED_ITEM用）
        float weight                       // 权重（多个条目时随机选择）
    ) {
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

    @Override
    @NotNull
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        var random = context.getRandom();
        
        if (random.nextFloat() >= chance) {
            return generatedLoot;
        }
        
        // 根据权重随机选择一个条目
        LootEntry entry = selectByWeight(entries, random);
        if (entry == null) return generatedLoot;
        
        ItemStack loot = generateLoot(entry, random);
        if (!loot.isEmpty()) {
            generatedLoot.add(loot);
        }
        
        return generatedLoot;
    }
    
    /**
     * 根据权重选择条目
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
     * 根据条目配置生成物品
     */
    private ItemStack generateLoot(LootEntry entry, RandomSource random) {
        return switch (entry.type()) {
            case ENCHANTED_BOOK -> generateEnchantedBook(entry, random);
            case ITEM -> generateItem(entry, random);
            case ENCHANTED_ITEM -> generateEnchantedItem(entry, random);
        };
    }
    
    /**
     * 生成附魔书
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
        
        // 添加附魔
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
