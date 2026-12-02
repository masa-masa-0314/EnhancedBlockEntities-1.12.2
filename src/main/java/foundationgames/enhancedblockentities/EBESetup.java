package foundationgames.enhancedblockentities;

import foundationgames.enhancedblockentities.client.render.BlockEntityRenderCondition;
import foundationgames.enhancedblockentities.client.render.entity.BedBlockEntityRendererOverride;
import foundationgames.enhancedblockentities.client.render.entity.ChestBlockEntityRendererOverride;
import foundationgames.enhancedblockentities.client.render.entity.ShulkerBoxBlockEntityRendererOverride;
import foundationgames.enhancedblockentities.client.render.entity.SignBlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntityBed;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.tileentity.TileEntitySign;

public enum EBESetup {;
    private static final BlockEntityRenderCondition STATE_HOLDER_OPEN = te ->
            te instanceof AppearanceStateHolder && ((AppearanceStateHolder) te).getRenderState() == 1;

    public static void setupChests() {
        ChestBlockEntityRendererOverride override = new ChestBlockEntityRendererOverride();
        EnhancedBlockEntityRegistry.register(Blocks.CHEST, TileEntityChest.class, STATE_HOLDER_OPEN, override);
        EnhancedBlockEntityRegistry.register(Blocks.TRAPPED_CHEST, TileEntityChest.class, STATE_HOLDER_OPEN, override);
        EnhancedBlockEntityRegistry.register(Blocks.ENDER_CHEST, TileEntityEnderChest.class, STATE_HOLDER_OPEN, override);
    }

    public static void setupSigns() {
        SignBlockEntityRendererOverride override = new SignBlockEntityRendererOverride();
        BlockEntityRenderCondition signCond = SignBlockEntityRendererOverride::shouldRenderSignText;
        EnhancedBlockEntityRegistry.register(Blocks.STANDING_SIGN, TileEntitySign.class, signCond, override);
        EnhancedBlockEntityRegistry.register(Blocks.WALL_SIGN, TileEntitySign.class, signCond, override);
    }

    public static void setupShulkerBoxes() {
        ShulkerBoxBlockEntityRendererOverride override = new ShulkerBoxBlockEntityRendererOverride();
        for (EnumDyeColor color : EnumDyeColor.values()) {
            EnhancedBlockEntityRegistry.register(BlockShulkerBox.getBlockByColor(color), TileEntityShulkerBox.class, STATE_HOLDER_OPEN, override);
        }
    }

    public static void setupBeds() {
        EnhancedBlockEntityRegistry.register(Blocks.BED, TileEntityBed.class, BlockEntityRenderCondition.NEVER, new BedBlockEntityRendererOverride());
    }
}
