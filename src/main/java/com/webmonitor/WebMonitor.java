package com.webmonitor;

import com.webmonitor.block.MonitorBlock;
import com.webmonitor.block.MonitorEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class WebMonitor implements ModInitializer {
    public static final Block MONITOR = registerBlock("monitor");
    public static final BlockEntityType<MonitorEntity> MONITOR_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE, id("monitor"),
        FabricBlockEntityTypeBuilder.create(MonitorEntity::new, MONITOR).build());

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("webmonitor", path);
    }

    private static Block registerBlock(String name) {
        var key = ResourceKey.create(Registries.BLOCK, id(name));
        var properties = BlockBehaviour.Properties.of().setId(key).strength(1.5f).noOcclusion();
        Block block = new MonitorBlock(properties);
        Registry.register(BuiltInRegistries.BLOCK, key, block);
        var itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
            new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        return block;
    }

    @Override public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(MonitorSizePayload.TYPE, MonitorSizePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MonitorSizePayload.TYPE, (payload, context) -> {
            var player = context.player();
            if (player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(payload.pos())) > 64) return;
            if (!MonitorBlock.resize(player.level(), payload.pos(), payload.width(), payload.height())) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "Could not fit that size here. Clear the space and place a new monitor."));
            }
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.accept(MONITOR);
        });
    }
}
