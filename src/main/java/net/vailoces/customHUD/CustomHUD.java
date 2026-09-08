package net.vailoces.customHUD;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import java.util.*;
import java.util.function.IntPredicate;


@Mod(CustomHUD.MODID)
public class CustomHUD   {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "customhud";

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    @EventBusSubscriber(modid = "customhud", value = Dist.CLIENT)
    public class GUIDisableEvent {
        public static int getScoreInt(String objName, ScoreHolder holder, int fallback) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || holder == null) return fallback;

        Scoreboard scoreboard = mc.level.getScoreboard();
        Objective obj = scoreboard.getObjective(objName);
        if (obj == null) return fallback;

        ReadOnlyScoreInfo info = scoreboard.getPlayerScoreInfo(holder, obj);
        if (info == null) return fallback;
        return info.value();
    }

        public static final List<String> SCOREBOARD_OBJECTIVES = List.of(
                "sanity", "mang", "shin", "ahn", "panic",
                // Status effects
                "burn", "bleed", "sinking", "rupture", "tremor", "poise", "w_corp_charge", "dice_up", "dice_down"
        );

        private static final int BAR_WIDTH_HP = 228;
        private static final int BAR_HEIGHT_HP = 20;
        private static final Identifier frame = Identifier.fromNamespaceAndPath("customhud", "textures/gui/full_hp_bar.png");
        private static final Identifier absorptionFrame = Identifier.fromNamespaceAndPath("customhud", "textures/gui/absorption.png");

        private static final int BAR_WIDTH_FL = 214;
        private static final int BAR_HEIGHT_FL = 6;

        private static final int BAR_WIDTH_XP = 182;
        private static final int BAR_HEIGHT_XP = 5;

        private static final Identifier sanityFrame = Identifier.fromNamespaceAndPath("customhud", "textures/gui/sanity_frame.png");
        private static final Identifier sanityFrameBg = Identifier.fromNamespaceAndPath("customhud", "textures/gui/sanity_frame_bg.png");
        private static final Identifier sanityOrb = Identifier.fromNamespaceAndPath("customhud", "textures/gui/sanity_orb.png");

        private static final Identifier ahnIcon = Identifier.fromNamespaceAndPath("customhud","textures/gui/ahn.png");
        private static final Identifier mangIcon = Identifier.fromNamespaceAndPath("customhud","textures/gui/icons/mang.png");
        private static final Identifier shinIcon = Identifier.fromNamespaceAndPath("customhud","textures/gui/icons/shin.png");
        private static final Identifier middleAugmentActive = Identifier.fromNamespaceAndPath("customhud","textures/gui/icons/augmentation/skin/middle_augmentation_active.png");
        private static final Identifier middleAugmentCoolDown = Identifier.fromNamespaceAndPath("customhud","textures/gui/icons/augmentation/skin/middle_augmentation_cooldown.png");

        // Status Icons
        private static final Identifier bleedIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/bleed.png");
        private static final Identifier ruptureIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/rupture.png");
        private static final Identifier burnIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/burn.png");
        private static final Identifier tremorIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/tremor.png");
        private static final Identifier poiseIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/poise.png");
        private static final Identifier chargeIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/charge.png");
        private static final Identifier sinkingIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/sinking.png");
        private static final Identifier diceUpIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/dice_up.png");
        private static final Identifier diceDownIcon = Identifier.fromNamespaceAndPath("customhud", "textures/gui/icons/status/dice_down.png");

        private static final int BAR_WIDTH_ARMOR = 12;
        private static final int BAR_HEIGHT_ARMOR = 110;
        private static final Identifier armorFrame = Identifier.fromNamespaceAndPath("customhud", "textures/gui/armor_bar.png");

        private static final int COL_BG     = 0xFF70583C;
        private static final int COL_TEXT   = 0xFFFFFFFF;

        private static final int healthColor = 0xFFC41700;
        private static int trail_hp_Color = 0xFFC44800;
        private static int hungerColor = 0xFFFF7900;
        private static final int armorColor = 0xFFA8A8A8;
        private static final int armorToughnessColor = 0xFFA5C2C3;
        private static final int xpColor = 0xFF49e372;
        private static final int sanityHighColor = 0xFF1073DB;
        private static final int sanityNeutralColor = 0xFF7A7A78;
        private static final int sanityLowColor  = 0xFFD43922;

        private record StatusEntry(Identifier icon, String obj, IntPredicate visibleWhen, boolean priority) {
            private StatusEntry (Identifier icon, String obj) {
                this(icon, obj, count -> count !=0 && count != Integer.MAX_VALUE, false);
            }

            private StatusEntry(Identifier icon, String objective, boolean priority) {
                this(icon, objective, count -> count != 0 && count != Integer.MAX_VALUE, priority);
            }
        }

        private static final List<StatusEntry> STATUS_ROW = List.of(
                new StatusEntry(shinIcon, "shin", count -> count > 0, true),
                new StatusEntry(mangIcon, "mang", count -> count > 0, true),

                new StatusEntry(bleedIcon,"bleed", count -> count > 0, false),
                new StatusEntry(burnIcon,"burn", count -> count > 0, false),
                new StatusEntry(ruptureIcon,"rupture", count -> count > 0, false),
                new StatusEntry(sinkingIcon,"sinking", count -> count > 0, false),
                new StatusEntry(poiseIcon,"poise", count -> count > 0, false),
                new StatusEntry(tremorIcon,"tremor",count -> count > 0, false),
                new StatusEntry(chargeIcon,"w_corp_charge", count -> count > 0, false),

                // Buffs / Debuffs
                new StatusEntry(diceUpIcon,"dice_up", count -> count > 0, false),
                new StatusEntry(diceDownIcon,"dice_down", count -> count > 0, false)
        );

        private static final LinkedHashSet<StatusEntry> renderOrder = new LinkedHashSet<>();
        private static final LinkedHashSet<StatusEntry> priorityOrder = new LinkedHashSet<>();


        private static void drawStatusIcon(
                GuiGraphicsExtractor g, Minecraft mc, Identifier icon,
                int x, int y, int size, int count) {
            g.blit(RenderPipelines.GUI_TEXTURED, icon, x, y,
                    0f, 0f, size, size, size, size);

            String label = String.valueOf(count);
            int textW = mc.font.width(label);
            int textX = x + (size - textW) / 2;
            int textY = y + size + 1;
            g.text(mc.font, label, textX, textY, COL_TEXT, true);
        }

        @SubscribeEvent
        public static void registerLayers(RegisterGuiLayersEvent e) {

            // Sanity GUI
            e.registerAboveAll(
                    Identifier.fromNamespaceAndPath("customhud", "sanity_layer"), (
                            (guiGraphics, deltaTracker) -> {
                                Minecraft mc = Minecraft.getInstance();
                                if (!mc.gameMode.canHurtPlayer()) return;

                                int sanity = ClientDataStore.get("sanity");
                                int sanityOrbColor;
                                if (sanity <= 0) {
                                    float t = Mth.clamp((sanity + 45f) / 45f, 0f, 1f);   // -45 -> 0, 0 -> 1
                                    sanityOrbColor = ARGB.srgbLerp(t, sanityLowColor, sanityNeutralColor);
                                } else {
                                    float t = Mth.clamp(sanity / 45f, 0f, 1f);           // 0 -> 0, 45 -> 1
                                    sanityOrbColor = ARGB.srgbLerp(t, sanityNeutralColor, sanityHighColor);
                                }

                                int frame_x = 3, frame_y = 8;
                                int frame_x_orb = 8, frame_y_orb = 12;
                                float scale = 1.6f;

                                // Frame Background
                                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sanityFrameBg, frame_x, frame_y,
                                        0f, 0f, 48, 48, 48, 48);

                                // Frame
                                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sanityFrame, frame_x, frame_y,
                                        0f, 0f, 48, 48, 48, 48);

                                // Sanity Orb
                                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sanityOrb, frame_x_orb, frame_y_orb,
                                        0f, 0f, 38, 38, 38, 38, sanityOrbColor);

                                String sanityLabel = String.valueOf(sanity);
                                float textW = mc.font.width(sanityLabel) * scale;
                                float textH = 7f * scale;
                                float textX = frame_x_orb + (39 - textW) / 2f;
                                float textY = frame_y_orb + (39 - textH) / 2f;

                                Matrix3x2fStack pose = guiGraphics.pose();
                                pose.pushMatrix();
                                pose.translate(textX, textY);
                                pose.scale(scale, scale);
                                guiGraphics.text(mc.font, sanityLabel, 0, 0, COL_TEXT, false); // draw at the translated origin
                                pose.popMatrix();

                            })
                    );


            // Player Hp and FoodBar GUI
            e.replaceLayer(VanillaGuiLayers.PLAYER_HEALTH, (guiGraphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                Player player = mc.player;
                if (!mc.gameMode.canHurtPlayer()) return;

                float health    = player.getHealth();
                float absorption = player.getAbsorptionAmount();
                float trailHP  = HpTrail.update(health, deltaTracker);
                float maxHealth = Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH), health);

                float ratio = maxHealth <= 0 ? 0f : Mth.clamp(health / maxHealth, 0f, 1f);FoodData food = player.getFoodData();
                float foodRatio = Mth.clamp(food.getFoodLevel() / 20f, 0f, 1f);
                float satRatio  = Mth.clamp(food.getSaturationLevel() / 20f, 0f, 1f);
                boolean hasHunger = mc.player.hasEffect(MobEffects.HUNGER);
                int fillW = Math.round(BAR_WIDTH_HP * ratio);

                // Position: where the vanilla hearts used to sit (left of center, above hotbar)
                int x = 54;
                int y = 20;
                int hx = 61;
                int hy = 44;
                int frame_x = 52;
                int frame_y = 10;

                int textColor = hasHunger ? 0xFF5E8C31 : hungerColor;

                // Track (empty background)
                int trail_width = Math.round(BAR_WIDTH_HP * (trailHP / maxHealth));
                int current_hp_width = Math.round(BAR_WIDTH_HP * (health / maxHealth));

                guiGraphics.fill(x, y, x + BAR_WIDTH_HP, y + BAR_HEIGHT_HP, COL_BG);
                guiGraphics.fill(x, y, x + trail_width,y + BAR_HEIGHT_HP, trail_hp_Color);
                guiGraphics.fill(x, y, x + current_hp_width,y + BAR_HEIGHT_HP, trail_hp_Color);
                guiGraphics.fill(x, y, x + fillW, y + BAR_HEIGHT_HP, healthColor);

                guiGraphics.fill(hx, hy, hx + BAR_WIDTH_FL, hy + BAR_HEIGHT_FL, COL_BG);
                guiGraphics.fill(hx, hy, hx + Math.round(BAR_WIDTH_FL * foodRatio), hy + BAR_HEIGHT_FL, textColor);
                guiGraphics.fill(hx, hy, hx + Math.round(BAR_WIDTH_FL * satRatio),  hy + BAR_HEIGHT_FL, 0xFFFFD700);

                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, frame, frame_x, frame_y,
                        0f, 0f, 232, 43, 232, 43);

                if (absorption > 0) {
                    int frame_absorption_x = 286;
                    int frame_absorption_y = 6;
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, absorptionFrame, frame_absorption_x, frame_absorption_y,
                            0f, 0f, 48, 48, 48, 48);

                    float scale = 1f;
                    String label = String.valueOf(absorption);
                    float textW = mc.font.width(label) * scale;
                    float textH = 7f * scale;
                    float textX = frame_absorption_x + (48 - textW) / 2f;
                    float textY = frame_absorption_y + (48 - textH) / 2f;

                    Matrix3x2fStack pose = guiGraphics.pose();
                    pose.pushMatrix();
                    pose.translate(textX, textY);
                    pose.scale(scale, scale);
                    guiGraphics.text(mc.font, label, 0, 0, COL_TEXT, true); // draw at the translated origin
                    pose.popMatrix();
                }

                float scale = 1f;
                String label = (int) Math.ceil(health) + " / " + (int) maxHealth;
                float textW = mc.font.width(label) * scale;
                float textH = 8f * scale;
                float textX = x + (BAR_WIDTH_HP - textW) / 2f;
                float textY = y + (BAR_HEIGHT_HP - textH) / 2f;

                Matrix3x2fStack pose = guiGraphics.pose();
                pose.pushMatrix();
                pose.translate(textX, textY); // move origin to where text should start
                pose.scale(scale, scale);     // shrink everything drawn after this
                guiGraphics.text(mc.font, label, 0, 0, COL_TEXT, true); // draw at the translated origin
                pose.popMatrix();             // undo, so nothing else is affected
            });

            e.replaceLayer(VanillaGuiLayers.FOOD_LEVEL, ((guiGraphics, deltaTracker) -> {}));

            e.registerAboveAll(
                    Identifier.fromNamespaceAndPath("customhud", "status_gui"), (
                            ((guiGraphics, deltaTracker) -> {
                                Minecraft mc = Minecraft.getInstance();
                                if (!mc.gameMode.canHurtPlayer()) return;

                                for (StatusEntry entry : STATUS_ROW) {
                                    int count = ClientDataStore.get(entry.obj());
                                    boolean active = entry.visibleWhen().test(count);
                                    LinkedHashSet<StatusEntry> bucket = entry.priority() ? priorityOrder : renderOrder;
                                    if (active) bucket.add(entry);
                                    else bucket.remove(entry);
                                }

                                int rowX = 54, rowY = 54, iconSize = 28;
                                int stride = iconSize + 6;

                                for (StatusEntry entry : priorityOrder) {
                                    int count = ClientDataStore.get(entry.obj());
                                    drawStatusIcon(guiGraphics, mc, entry.icon(), rowX, rowY, iconSize, count);
                                    rowX += stride;
                                }

                                for (StatusEntry entry : renderOrder) {
                                    int count = ClientDataStore.get(entry.obj());
                                    drawStatusIcon(guiGraphics, mc, entry.icon(), rowX, rowY, iconSize, count);
                                    rowX += stride;
                                }
                            })
                    )
            );
            // Ahn GUI
            e.registerAboveAll(
                    Identifier.fromNamespaceAndPath("customhud", "ahn_amount"), (
                            ((guiGraphics, deltaTracker) -> {
                                Minecraft mc = Minecraft.getInstance();
                                if (!mc.gameMode.canHurtPlayer()) return;

                                int imgScale = 20;
                                int PADDING = 2;
                                int ahn_posX = guiGraphics.guiWidth() - 22;
                                int ahn_posY = guiGraphics.guiHeight() - 24;

                                String label = String.valueOf(ClientDataStore.get("ahn"));
                                int textW = mc.font.width(label);
                                int textH = mc.font.lineHeight; // 9 in vanilla, use this instead of hard-coded 8

                                // Text sits to the LEFT of the icon, vertically centered against it.
                                int textX = ahn_posX - PADDING - textW;
                                int textY = ahn_posY + (imgScale - textH) / 2;
                                guiGraphics.text(mc.font, label, textX, textY, COL_TEXT, true);

                                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ahnIcon, ahn_posX, ahn_posY,
                                        0f, 0f, imgScale, imgScale, imgScale, imgScale);
                            })
                    )
            );
            e.replaceLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR, ((guiGraphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                Player player = mc.player;
                if (!mc.gameMode.canHurtPlayer()) return;

                float xpProgress = Mth.clamp(player.experienceProgress, 0f, 1f);

                int x = (guiGraphics.guiWidth() - BAR_WIDTH_XP) / 2;
                int y = guiGraphics.guiHeight() - 32;

                float trail = XpTrail.update(
                        player.experienceLevel,
                        player.experienceProgress,
                        deltaTracker
                );

                int fillW = Math.round(BAR_WIDTH_XP * trail);

                guiGraphics.fill(x - 1, y, x, y + BAR_HEIGHT_XP + 1, xpColor);                                    // left
                guiGraphics.fill(x + BAR_WIDTH_XP, y, x + BAR_WIDTH_XP + 1, y + BAR_HEIGHT_XP + 1, xpColor);      // right
                guiGraphics.fill(x - 1, y + BAR_HEIGHT_XP, x + BAR_WIDTH_XP + 1, y + BAR_HEIGHT_XP + 2, xpColor); // bottom

                guiGraphics.fill(x, y, x + fillW, y + BAR_HEIGHT_XP, xpColor);
            }));

            e.replaceLayer(VanillaGuiLayers.EXPERIENCE_LEVEL, ((guiGraphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                Player player = mc.player;
                if (!mc.gameMode.canHurtPlayer()) return;

                int xp = player.experienceLevel;

                String label = String.valueOf(xp);

                int textW = mc.font.width(label);
                int textH = mc.font.lineHeight;
                int x = (guiGraphics.guiWidth() - BAR_WIDTH_XP) / 2;
                int y = guiGraphics.guiHeight() - 29;

                int textX = x - 3 - textW;
                int textY = y + (BAR_HEIGHT_XP - textH) / 2;
                guiGraphics.text(mc.font, label, textX, textY, COL_TEXT, false);
            }));

            e.replaceLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, (((guiGraphics, deltaTracker) -> {})));

            e.replaceLayer(VanillaGuiLayers.ARMOR_LEVEL, ((guiGraphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                Player player = mc.player;
                if (!mc.gameMode.canHurtPlayer()) return;

                int armor = player.getArmorValue();
                double armorToughness = player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
                float armorRatio = Mth.clamp(armor / 30f, 0f, 1f);
                float armorToughnessRatio = Mth.clamp((int)armorToughness / 20f, 0f, 1f);

                int armor_positionX = guiGraphics.guiWidth() - 16;
                int armor_positionY = guiGraphics.guiHeight() - 36;
                int armorToughness_positionX = guiGraphics.guiWidth() - 40;
                int armorToughness_positionY = guiGraphics.guiHeight() - 36;

                int armorY = Math.round(BAR_HEIGHT_ARMOR * armorRatio);
                int armorToughnessY = Math.round(BAR_HEIGHT_ARMOR * armorToughnessRatio);

                guiGraphics.fill(armor_positionX, armor_positionY, armor_positionX - BAR_WIDTH_ARMOR, armor_positionY - BAR_HEIGHT_ARMOR, COL_BG);
                guiGraphics.fill(armor_positionX, armor_positionY, armor_positionX - BAR_WIDTH_ARMOR, armor_positionY - armorY, armorColor);
                guiGraphics.fill(armorToughness_positionX, armorToughness_positionY, armorToughness_positionX - BAR_WIDTH_ARMOR, armorToughness_positionY - BAR_HEIGHT_ARMOR, COL_BG);
                guiGraphics.fill(armorToughness_positionX, armorToughness_positionY, armorToughness_positionX - BAR_WIDTH_ARMOR, armorToughness_positionY - armorToughnessY, armorToughnessColor);

                int frame_x = guiGraphics.guiWidth() - 54;
                int frame_y = guiGraphics.guiHeight() - 150;

                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, armorFrame, frame_x, frame_y,
                        0f, 0f, 42, 118, 42, 118);
                }));


            }
    }

    // This is what makes the value reach the client without depending on display-slot sync.
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 2 != 0) return; // for every 2 ticks it reads whatever data score from the server-side scoreboard and pushes it on the client.
        Scoreboard sb = sp.level().getScoreboard();
        Map<String, Integer> values = new HashMap<>(GUIDisableEvent.SCOREBOARD_OBJECTIVES.size());
        for (String name : GUIDisableEvent.SCOREBOARD_OBJECTIVES) {
            Objective obj = sb.getObjective(name);
            if (obj == null) {
                values.put(name, Integer.MAX_VALUE);
                continue;
            }
            ReadOnlyScoreInfo info = sb.getPlayerScoreInfo(sp, obj);
            values.put(name, info == null ? Integer.MAX_VALUE : info.value());
        }
        PacketDistributor.sendToPlayer(sp, new DataPayload(values));
    }

    // Runs on the MOD event bus during setup. Registers the payload for S->C traffic.
    // The client handler pushes the received value into ClientSanityStore, which the HUD reads.
    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID).versioned("1.0");
        registrar.playToClient(
                DataPayload.TYPE,
                DataPayload.STREAM_CODEC,
                (payload, context) -> ClientDataStore.set(payload.values())
        );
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
        modEventBus.addListener(this::onRegisterPayloads);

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
