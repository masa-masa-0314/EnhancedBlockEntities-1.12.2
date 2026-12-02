package foundationgames.enhancedblockentities.config;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.util.ConvUtil;
import net.minecraftforge.fml.common.Loader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class EBEConfig {
    public static final String RENDER_ENHANCED_CHESTS_KEY = "render_enhanced_chests";
    public static final String RENDER_ENHANCED_SIGNS_KEY = "render_enhanced_signs";
    public static final String RENDER_ENHANCED_BEDS_KEY = "render_enhanced_beds";
    public static final String RENDER_ENHANCED_SHULKER_BOXES_KEY = "render_enhanced_shulker_boxes";
    public static final String CHEST_AO_KEY = "chest_ao";
    public static final String SIGN_AO_KEY = "sign_ao";
    public static final String BED_AO_KEY = "bed_ao";
    public static final String SHULKER_BOX_AO_KEY = "shulker_box_ao";
    public static final String CHRISTMAS_CHESTS_KEY = "christmas_chests";
    public static final String SIGN_TEXT_RENDERING_KEY = "sign_text_rendering";
    public static final String EXPERIMENTAL_CHESTS_KEY = "experimental_chests";

    public boolean renderEnhancedChests = true;
    public boolean renderEnhancedSigns = true;
    public boolean renderEnhancedBeds = true;
    public boolean renderEnhancedShulkerBoxes = true;
    public boolean chestAO = false;
    public boolean signAO = false;
    public boolean bedAO = false;
    public boolean shulkerBoxAO = false;
    public String christmasChests = "allowed";
    public String signTextRendering = "smart";
    public boolean experimentalChests = true;

    public void writeTo(Properties properties) {
        properties.setProperty(RENDER_ENHANCED_CHESTS_KEY, Boolean.toString(renderEnhancedChests));
        properties.setProperty(RENDER_ENHANCED_SIGNS_KEY, Boolean.toString(renderEnhancedSigns));
        properties.setProperty(RENDER_ENHANCED_BEDS_KEY, Boolean.toString(renderEnhancedBeds));
        properties.setProperty(RENDER_ENHANCED_SHULKER_BOXES_KEY, Boolean.toString(renderEnhancedShulkerBoxes));
        properties.setProperty(CHEST_AO_KEY, Boolean.toString(chestAO));
        properties.setProperty(SIGN_AO_KEY, Boolean.toString(signAO));
        properties.setProperty(BED_AO_KEY, Boolean.toString(bedAO));
        properties.setProperty(SHULKER_BOX_AO_KEY, Boolean.toString(shulkerBoxAO));
        properties.setProperty(CHRISTMAS_CHESTS_KEY, christmasChests);
        properties.setProperty(SIGN_TEXT_RENDERING_KEY, signTextRendering);
        properties.setProperty(EXPERIMENTAL_CHESTS_KEY, Boolean.toString(experimentalChests));
    }

    public void readFrom(Properties properties) {
        this.renderEnhancedChests = ConvUtil.defaultedBool(properties.getProperty(RENDER_ENHANCED_CHESTS_KEY), true);
        this.renderEnhancedSigns = ConvUtil.defaultedBool(properties.getProperty(RENDER_ENHANCED_SIGNS_KEY), true);
        this.renderEnhancedBeds = ConvUtil.defaultedBool(properties.getProperty(RENDER_ENHANCED_BEDS_KEY), true);
        this.renderEnhancedShulkerBoxes = ConvUtil.defaultedBool(properties.getProperty(RENDER_ENHANCED_SHULKER_BOXES_KEY), true);

        String pCC = properties.getProperty(CHRISTMAS_CHESTS_KEY);
        if ("allowed".equals(pCC) || "forced".equals(pCC) || "disabled".equals(pCC)) {
            this.christmasChests = pCC;
        } else {
            this.christmasChests = "allowed";
        }

        String sST = properties.getProperty(SIGN_TEXT_RENDERING_KEY);
        if ("smart".equals(sST) || "all".equals(sST) || "most".equals(sST) || "some".equals(sST) || "few".equals(sST)) {
            this.signTextRendering = sST;
        } else {
            this.signTextRendering = "smart";
        }

        this.chestAO = ConvUtil.defaultedBool(properties.getProperty(CHEST_AO_KEY), false);
        this.signAO = ConvUtil.defaultedBool(properties.getProperty(SIGN_AO_KEY), false);
        this.bedAO = ConvUtil.defaultedBool(properties.getProperty(BED_AO_KEY), false);
        this.shulkerBoxAO = ConvUtil.defaultedBool(properties.getProperty(SHULKER_BOX_AO_KEY), false);
        this.experimentalChests = ConvUtil.defaultedBool(properties.getProperty(EXPERIMENTAL_CHESTS_KEY), true);
    }

    private Path getConfigPath() {
        return Loader.instance().getConfigDir().toPath().resolve("enhanced_bes.properties");
    }

    public void save() {
        Properties properties = new Properties();
        writeTo(properties);
        Path configPath = getConfigPath();
        try {
            Files.createDirectories(configPath.getParent());
            try (OutputStream out = Files.newOutputStream(configPath)) {
                properties.store(out, "Configuration file for Enhanced Block Entities");
            }
        } catch (IOException e) {
            EnhancedBlockEntities.LOG.error("Failed to write to configuration file!", e);
        }
    }

    public void load() {
        Properties properties = new Properties();
        Path configPath = getConfigPath();
        if (!Files.exists(configPath)) {
            save();
            return;
        }
        try (InputStream in = Files.newInputStream(configPath)) {
            properties.load(in);
        } catch (IOException e) {
            EnhancedBlockEntities.LOG.error("Failed to read configuration file!", e);
            return;
        }
        readFrom(properties);
    }
}
