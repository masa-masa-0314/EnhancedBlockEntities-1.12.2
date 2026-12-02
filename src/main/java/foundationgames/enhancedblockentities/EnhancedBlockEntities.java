package foundationgames.enhancedblockentities;

import foundationgames.enhancedblockentities.client.model.EBEModelBakery;
import foundationgames.enhancedblockentities.config.EBEConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = EnhancedBlockEntities.ID,
        name = "Enhanced Block Entities",
        version = "0.1.0",
        clientSideOnly = true,
        guiFactory = "foundationgames.enhancedblockentities.config.EBEModGuiFactory"
)
public final class EnhancedBlockEntities {
    public static final String ID = "enhancedblockentities";
    public static final String NAMESPACE = "ebe";
    public static final Logger LOG = LogManager.getLogger("Enhanced Block Entities");
    public static final EBEConfig CONFIG = new EBEConfig();

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void onPreInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        load();
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        EBEModelBakery.onTextureStitch(event);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onModelBake(ModelBakeEvent event) {
        EBEModelBakery.onModelBake(event);
    }

    public static void reload(ReloadType type) {
        load();
        if (type == ReloadType.WORLD) {
            Minecraft.getMinecraft().renderGlobal.loadRenderers();
        } else if (type == ReloadType.RESOURCES) {
            Minecraft.getMinecraft().refreshResources();
        }
    }

    public static void load() {
        CONFIG.load();
        EnhancedBlockEntityRegistry.clear();

        if (CONFIG.renderEnhancedChests) {
            EBESetup.setupChests();
        }
        if (CONFIG.renderEnhancedSigns) {
            EBESetup.setupSigns();
        }
        if (CONFIG.renderEnhancedShulkerBoxes) {
            EBESetup.setupShulkerBoxes();
        }
        if (CONFIG.renderEnhancedBeds) {
            EBESetup.setupBeds();
        }
    }
}
