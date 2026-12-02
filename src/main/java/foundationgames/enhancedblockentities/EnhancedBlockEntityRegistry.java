package foundationgames.enhancedblockentities;

import foundationgames.enhancedblockentities.client.render.BlockEntityRenderCondition;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class EnhancedBlockEntityRegistry {
    public static final class Entry {
        public final BlockEntityRenderCondition condition;
        public final BlockEntityRendererOverride renderer;

        public Entry(BlockEntityRenderCondition condition, BlockEntityRendererOverride renderer) {
            this.condition = condition;
            this.renderer = renderer;
        }
    }

    public static final Map<Class<? extends TileEntity>, Entry> ENTITIES = new HashMap<>();
    public static final Set<Block> BLOCKS = new HashSet<>();

    private EnhancedBlockEntityRegistry() {}

    public static void register(Block block, Class<? extends TileEntity> teClass, BlockEntityRenderCondition condition, BlockEntityRendererOverride renderer) {
        ENTITIES.put(teClass, new Entry(condition, renderer));
        BLOCKS.add(block);
    }

    public static void clear() {
        ENTITIES.clear();
        BLOCKS.clear();
    }

    public static void onModelsReload() {
        for (Entry entry : ENTITIES.values()) {
            entry.renderer.onModelsReload();
        }
    }
}
