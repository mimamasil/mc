package com.enchantment.network;

import com.enchantment.common.EnchantedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 网络管理器 - 处理客户端/服务端通信
 */
public class ModNetworking {
    
    private static final String PROTOCOL_VERSION = "1";
    
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(EnchantedMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    
    private static int packetId = 0;
    
    private static int nextId() {
        return packetId++;
    }
    
    public static void register() {
        // 注册乘区同步包
        CHANNEL.messageBuilder(SyncMultiplierPacket.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncMultiplierPacket::encode)
                .decoder(SyncMultiplierPacket::decode)
                .consumerMainThread(SyncMultiplierPacket::handle)
                .add();
    }
    
    /**
     * 发送乘区数据到客户端
     */
    public static void sendMultiplierToClient(ServerPlayer player, 
                                               float attackSpeedMul, 
                                               float attackDamageMul, 
                                               float armorMul, 
                                               float moveSpeedMul,
                                               float projectileSpeedMul,
                                               float drawSpeedMul,
                                               float tridentChargeMul) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), 
                new SyncMultiplierPacket(attackSpeedMul, attackDamageMul, armorMul, moveSpeedMul,
                                          projectileSpeedMul, drawSpeedMul, tridentChargeMul));
    }
}
