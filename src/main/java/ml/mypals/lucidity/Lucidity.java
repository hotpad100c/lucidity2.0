package ml.mypals.lucidity;

import fi.dy.masa.malilib.event.InitializationHandler;
import ml.mypals.lucidity.features.advancedAdvancedTooltip.AdvancedAdvancedTooltip;
import ml.mypals.lucidity.features.arrowCamera.ArrowCameraManager;
import ml.mypals.lucidity.features.blockGlow.BlockGlow;
import ml.mypals.lucidity.features.blockGlow.GlowColorOverrides;
import ml.mypals.lucidity.features.blockGlow.GlowMeshes;
import ml.mypals.lucidity.features.imageRender.ImageRenderManager;
import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.features.multiServerChat.SideViewBridge;
import ml.mypals.lucidity.features.tisMicroTiminghighlight.MicrotimingKeyWorldTracker;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.visualizers.VisualizerManager;
import ml.mypals.lucidity.features.visualizers.explosion.ExplosionSimulatorManager;
import ml.mypals.lucidity.features.visualizers.fluidSource.FluidSourceResourceLoader;
import ml.mypals.lucidity.features.visualizers.soundVisualize.SoundListener;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.init.LucidityInit;
import ml.mypals.lucidity.features.netherPosCaculator.NetherPosCaculatorManager;
import ml.mypals.lucidity.features.portalPreview.PortalPreviewManager;
import ml.mypals.lucidity.features.blockPreview.BlockPreviewManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS;

public class Lucidity implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("lucidity");
    private static boolean hasWorldLoaded = false;
    @Override
    public void onInitialize()
    {
        InitializationHandler.getInstance().registerInitializationHandler(new LucidityInit());
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> {
            ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.fromNamespaceAndPath(MOD_ID, "lavahighlight"),
                    container,
                    ResourcePackActivationType.NORMAL
            );
        });
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            VisualizerManager.tick();
            ExplosionSimulatorManager.tick();
            ImageRenderManager.onClientTick();
            ArrowCameraManager.onClientTick();
            if(!hasWorldLoaded && client.level != null){
                onEnterLevel(client);
                hasWorldLoaded = true;
            }
            if(hasWorldLoaded && client.level == null){
                onLeaveLevel(client);
                hasWorldLoaded = false;
            }
            UndoRedoManager.tick(client);
            GlowMeshes.tick(client);
            MultiServerChat.tick();
            if(!SoundListener.registered){
                Minecraft.getInstance().getSoundManager().addListener(SoundListener.INSTANCE);
                SoundListener.registered = true;
            }
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(ImageRenderManager::submit);
        UseBlockCallback.EVENT.register((player, world, hand, pos) -> {
            NetherPosCaculatorManager.onPlayerUse(player, world, hand, pos);
            return InteractionResult.PASS;

        });

        FluidSourceResourceLoader.init();
        PortalPreviewManager.init();
        BlockPreviewManager.init();
        AdvancedAdvancedTooltip.register();
        ArrowCameraManager.init();
        BlockGlow.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> MultiServerChat.disconnectAll());
        SideViewBridge.init();

        if (Boolean.getBoolean("lucidity.mixinAudit")) {
            net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                LOGGER.info("Lucidity mixin audit finished");
                client.stop();
            });
        }
    }
    public static void onConfigLoaded(){
        WorldEaterHelperManager.resolveTargetBlocksFromString(WORLD_EATER_MINE_HELPER_TARGETS.getStrings());
        MultiServerChat.onConfigLoaded();
    }
    public static void lateInit() {
        onConfigLoaded();
    }
    public static void onEnterLevel(Minecraft minecraft){
        ImageRenderManager.prepareImages();
        MicrotimingKeyWorldTracker.start();
        UndoRedoManager.onEnterWorld(minecraft);
        GlowMeshes.requestFullRebuild();
    }
    public static void onLeaveLevel(Minecraft minecraft){
        MicrotimingKeyWorldTracker.stop();
        UndoRedoManager.onLeaveWorld();
        GlowColorOverrides.clearAll();
    }
}