package foundationgames.enhancedblockentities.config;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.ReloadType;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.io.IOException;

public class EBEGuiConfig extends GuiScreen {
    private final GuiScreen parent;
    private boolean dirtyResources = false;
    private boolean dirtyWorld = false;

    public EBEGuiConfig(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        EBEConfig cfg = EnhancedBlockEntities.CONFIG;
        int cx = this.width / 2;
        int y = 40;
        int w = 220;
        int h = 20;

        this.buttonList.add(new GuiButton(1, cx - w / 2, y, w, h, "Enhanced Chests: " + cfg.renderEnhancedChests));
        y += 24;
        this.buttonList.add(new GuiButton(2, cx - w / 2, y, w, h, "Enhanced Signs: " + cfg.renderEnhancedSigns));
        y += 24;
        this.buttonList.add(new GuiButton(3, cx - w / 2, y, w, h, "Enhanced Shulker Boxes: " + cfg.renderEnhancedShulkerBoxes));
        y += 24;
        this.buttonList.add(new GuiButton(4, cx - w / 2, y, w, h, "Enhanced Beds: " + cfg.renderEnhancedBeds));
        y += 24;
        this.buttonList.add(new GuiButton(5, cx - w / 2, y, w, h, "Christmas Chests: " + cfg.christmasChests));
        y += 24;
        this.buttonList.add(new GuiButton(6, cx - w / 2, y, w, h, "Sign Text Rendering: " + cfg.signTextRendering));
        y += 24;
        this.buttonList.add(new GuiButton(7, cx - w / 2, y, w, h, "Chest AO: " + cfg.chestAO + " | Sign AO: " + cfg.signAO));
        y += 30;
        this.buttonList.add(new GuiButton(0, cx - 100, this.height - 32, 200, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        EBEConfig cfg = EnhancedBlockEntities.CONFIG;
        switch (button.id) {
            case 0:
                cfg.save();
                if (dirtyResources) {
                    EnhancedBlockEntities.reload(ReloadType.RESOURCES);
                } else if (dirtyWorld) {
                    EnhancedBlockEntities.reload(ReloadType.WORLD);
                }
                this.mc.displayGuiScreen(this.parent);
                return;
            case 1:
                cfg.renderEnhancedChests = !cfg.renderEnhancedChests;
                dirtyResources = true;
                break;
            case 2:
                cfg.renderEnhancedSigns = !cfg.renderEnhancedSigns;
                dirtyResources = true;
                break;
            case 3:
                cfg.renderEnhancedShulkerBoxes = !cfg.renderEnhancedShulkerBoxes;
                dirtyResources = true;
                break;
            case 4:
                cfg.renderEnhancedBeds = !cfg.renderEnhancedBeds;
                dirtyResources = true;
                break;
            case 5:
                if ("allowed".equals(cfg.christmasChests)) cfg.christmasChests = "forced";
                else if ("forced".equals(cfg.christmasChests)) cfg.christmasChests = "disabled";
                else cfg.christmasChests = "allowed";
                dirtyWorld = true;
                break;
            case 6:
                if ("smart".equals(cfg.signTextRendering)) cfg.signTextRendering = "all";
                else if ("all".equals(cfg.signTextRendering)) cfg.signTextRendering = "most";
                else if ("most".equals(cfg.signTextRendering)) cfg.signTextRendering = "some";
                else if ("some".equals(cfg.signTextRendering)) cfg.signTextRendering = "few";
                else cfg.signTextRendering = "smart";
                break;
            case 7:
                cfg.chestAO = !cfg.chestAO;
                cfg.signAO = cfg.chestAO;
                cfg.bedAO = cfg.chestAO;
                cfg.shulkerBoxAO = cfg.chestAO;
                dirtyWorld = true;
                break;
        }
        this.initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Enhanced Block Entities Config", this.width / 2, 16, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
