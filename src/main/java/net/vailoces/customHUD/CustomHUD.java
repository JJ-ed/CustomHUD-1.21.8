package net.vailoces.customHUD;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CustomHUD.MODID)
public class CustomHUD   {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "customhud";

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    @EventBusSubscriber(modid = "customhud", value = Dist.CLIENT)
    public class HpDisableEvent {
        private static final int BAR_WIDTH  = 120;
        private static final int BAR_HEIGHT = 8;
        private static final ResourceLocation frame = ResourceLocation.fromNamespaceAndPath("customhud", "gui/container/full_hp_bar.png");

        private static final int COL_BG     = 0xFF3B3B3B;
        private static final int COL_TEXT   = 0xFFFFFFFF;

        private static final int healthColor = 0xFFF44336;

        @SubscribeEvent
        public static void registerLayers(RegisterGuiLayersEvent e) {
            e.replaceLayer(VanillaGuiLayers.PLAYER_HEALTH, (guiGraphics, deltaTracker) -> {

                Minecraft mc = Minecraft.getInstance();
                Player player = mc.player;
                if (player == null || mc.options.hideGui) return;
                if (!mc.gameMode.canHurtPlayer()) return;

                float health    = player.getHealth();
                float maxHealth = Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH), health);
                float ratio = maxHealth <= 0 ? 0f : Mth.clamp(health / maxHealth, 0f, 1f);

                // Position: where the vanilla hearts used to sit (left of center, above hotbar)
                int x = 10;
                int y = 10;

                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, frame, x, y, 0f, 0f, 128, 16, 128, 16);

                // Track (empty background)
                guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COL_BG);
                // Filled portion, colored by how much health remains
                int fillW = Math.round(BAR_WIDTH * ratio);
                guiGraphics.fill(x, y, x + fillW, y + BAR_HEIGHT, healthColor);

                float scale = 0.6f;
                String label = (int) Math.ceil(health) + " / " + (int) maxHealth;
                float textW = mc.font.width(label) * scale;
                float textH = 7f * scale;
                float textX = x + (BAR_WIDTH - textW) / 2f;
                float textY = y + (BAR_HEIGHT - textH) / 2f;

                Matrix3x2fStack pose = guiGraphics.pose();
                pose.pushMatrix();
                pose.translate(textX, textY); // move origin to where text should start
                pose.scale(scale, scale);     // shrink everything drawn after this
                guiGraphics.drawString(mc.font, label, 0, 0, COL_TEXT, true); // draw at the translated origin
                pose.popMatrix();             // undo, so nothing else is affected
            });
        }
    }

    public CustomHUD(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
}
