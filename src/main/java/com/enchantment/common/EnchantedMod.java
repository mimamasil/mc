// src/main/java/com/enchantment/EnchantedMod.java
package com.enchantment.common;

import com.enchantment.command.CursedEquipmentCommand;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.crafting.CursedSmithingRecipe;
import com.enchantment.crafting.EmbedSmithingRecipe;
import com.enchantment.handler.AutoReleaseHandler;
import com.enchantment.handler.CursedEquipmentHandler;
import com.enchantment.loot.ModLootModifiers;
import com.enchantment.network.ModNetworking;
import net.minecraftforge.fml.ModLoadingContext;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;

// Mod的主类，MODID应与mods.toml中一致
@Mod(EnchantedMod.MODID)
public class EnchantedMod {
    // 定义mod id，方便整个mod引用
    public static final String MODID = "enchantedmod";
    // 日志记录器
    private static final Logger LOGGER = LogUtils.getLogger();

    // Forge要求Mod主类必须有一个公共的无参构造函数
    public EnchantedMod() {
        IEventBus modEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        
        // 注册通用设置方法
        modEventBus.addListener(this::commonSetup);
        
        // 注册IMC事件（用于Curios槽位注册）
        modEventBus.addListener(this::enqueueIMC);
        
        // 注册附魔
        ModEnchantments.ENCHANTMENTS.register(modEventBus);
        
        // 注册物品
        ModItems.ITEMS.register(modEventBus);
        
        // 注册配方序列化器
        CursedSmithingRecipe.RECIPE_SERIALIZERS.register(modEventBus);
        EmbedSmithingRecipe.RECIPE_SERIALIZERS.register(modEventBus);
        
        // 注册战利品修改器
        ModLootModifiers.register(modEventBus);

        // 注册服务器和游戏事件
        MinecraftForge.EVENT_BUS.register(this);

        // 注册自动释放事件处理器
        MinecraftForge.EVENT_BUS.register(AutoReleaseHandler.class);
        
        // 注册命定装备事件处理器
        MinecraftForge.EVENT_BUS.register(CursedEquipmentHandler.class);

        // 注册配置文件
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EnchantmentConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // 通用设置代码
        LOGGER.info("EnchantedMod正在初始化...");
        
        // 注册网络包
        event.enqueueWork(ModNetworking::register);
        LOGGER.info("网络包注册完成");
    }

    /**
     * 注册Curios饰品槽位
     */
    private void enqueueIMC(final InterModEnqueueEvent event) {
        LOGGER.info("正在注册Curios饰品槽位...");
        
        // 注册项链槽位 - 1个
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.NECKLACE.getMessageBuilder().size(1).build());
        
        // 注册戒指槽位 - 2个
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.RING.getMessageBuilder().size(2).build());
        
        // 注册腰带槽位 - 1个
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.BELT.getMessageBuilder().size(1).build());
        
        // 注册魅力物品槽位 - 1个
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE,
                () -> SlotTypePreset.CHARM.getMessageBuilder().size(1).build());
        
        LOGGER.info("Curios饰品槽位注册完成！");
    }

    // 服务器启动事件
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("EnchantedMod服务器已启动");
    }
    
    // 注册命令
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CursedEquipmentCommand.register(event.getDispatcher());
        LOGGER.info("命定装备命令已注册");
    }

    // 客户端设置
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("EnchantedMod客户端设置完成");
            LOGGER.info("玩家名称: {}", Minecraft.getInstance().getUser().getName());
        }
    }
}
