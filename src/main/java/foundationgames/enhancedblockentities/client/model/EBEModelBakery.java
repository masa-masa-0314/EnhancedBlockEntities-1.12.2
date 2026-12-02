package foundationgames.enhancedblockentities.client.model;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import foundationgames.enhancedblockentities.util.DateUtil;
import foundationgames.enhancedblockentities.util.RenderContext;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.BlockPartRotation;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.block.model.SimpleBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBed;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import org.lwjgl.util.vector.Vector3f;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public final class EBEModelBakery {
    private static final FaceBakery FACE_BAKERY = new FaceBakery();

    // Sprites
    private static TextureAtlasSprite SPRITE_CHEST_NORMAL;
    private static TextureAtlasSprite SPRITE_CHEST_NORMAL_DOUBLE;
    private static TextureAtlasSprite SPRITE_CHEST_TRAPPED;
    private static TextureAtlasSprite SPRITE_CHEST_TRAPPED_DOUBLE;
    private static TextureAtlasSprite SPRITE_CHEST_CHRISTMAS;
    private static TextureAtlasSprite SPRITE_CHEST_CHRISTMAS_DOUBLE;
    private static TextureAtlasSprite SPRITE_CHEST_ENDER;
    private static TextureAtlasSprite SPRITE_SIGN;
    private static final TextureAtlasSprite[] SPRITES_SHULKER = new TextureAtlasSprite[16];
    private static final TextureAtlasSprite[] SPRITES_BED = new TextureAtlasSprite[16];

    // Chest models: [variant][facingIndex]
    // variant: 0=normal, 1=trapped, 2=christmas, 3=ender
    // part: 0=center, 1=center_trunk, 2=center_lid, 3=left, 4=left_trunk, 5=left_lid, 6=right, 7=right_trunk, 8=right_lid
    private static final IBakedModel[][][] CHEST_MODELS = new IBakedModel[4][9][4];

    // Sign models
    private static final IBakedModel[] STANDING_SIGN_MODELS = new IBakedModel[16];
    private static final IBakedModel[] WALL_SIGN_MODELS = new IBakedModel[4];

    // Shulker models: [colorMeta][facingIndex] (full, bottom, lid)
    private static final IBakedModel[][] SHULKER_FULL_MODELS = new IBakedModel[16][6];
    private static final IBakedModel[][] SHULKER_BOTTOM_MODELS = new IBakedModel[16][6];
    private static final IBakedModel[][] SHULKER_LID_MODELS = new IBakedModel[16][6];

    // Bed models: [colorMeta][isHead ? 1 : 0][facingIndex]
    private static final IBakedModel[][][] BED_MODELS = new IBakedModel[16][2][4];

    private static IBakedModel EMPTY_MODEL;

    private EBEModelBakery() {}

    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        TextureMap map = event.getMap();
        SPRITE_CHEST_NORMAL = map.registerSprite(new ResourceLocation("minecraft", "entity/chest/normal"));
        SPRITE_CHEST_NORMAL_DOUBLE = registerNonSquareSprite(map, "entity/chest/normal_double");
        SPRITE_CHEST_TRAPPED = map.registerSprite(new ResourceLocation("minecraft", "entity/chest/trapped"));
        SPRITE_CHEST_TRAPPED_DOUBLE = registerNonSquareSprite(map, "entity/chest/trapped_double");
        SPRITE_CHEST_CHRISTMAS = map.registerSprite(new ResourceLocation("minecraft", "entity/chest/christmas"));
        SPRITE_CHEST_CHRISTMAS_DOUBLE = registerNonSquareSprite(map, "entity/chest/christmas_double");
        SPRITE_CHEST_ENDER = map.registerSprite(new ResourceLocation("minecraft", "entity/chest/ender"));
        SPRITE_SIGN = registerNonSquareSprite(map, "entity/sign");

        for (EnumDyeColor color : EnumDyeColor.values()) {
            String shulkerName = "entity/shulker/shulker_" + color.getDyeColorName();
            if (color == EnumDyeColor.SILVER) {
                shulkerName = "entity/shulker/shulker_silver";
            }
            SPRITES_SHULKER[color.getMetadata()] = map.registerSprite(new ResourceLocation("minecraft", shulkerName));

            String bedName = "entity/bed/" + color.getDyeColorName();
            if (color == EnumDyeColor.SILVER) {
                bedName = "entity/bed/silver";
            }
            SPRITES_BED[color.getMetadata()] = map.registerSprite(new ResourceLocation("minecraft", bedName));
        }
    }

    public static void onModelBake(ModelBakeEvent event) {
        bakeAll();
        EnhancedBlockEntityRegistry.onModelsReload();

        // Replace item models for chests and shulker boxes
        final int northIdx = EnumFacing.NORTH.getHorizontalIndex();
        replaceItemModel(event, Blocks.CHEST, () -> {
            int variant = DateUtil.isChristmas() ? 2 : 0;
            return CHEST_MODELS[variant][0][northIdx];
        }, () -> EnhancedBlockEntities.CONFIG.renderEnhancedChests);

        replaceItemModel(event, Blocks.TRAPPED_CHEST, () -> {
            int variant = DateUtil.isChristmas() ? 2 : 1;
            return CHEST_MODELS[variant][0][northIdx];
        }, () -> EnhancedBlockEntities.CONFIG.renderEnhancedChests);

        replaceItemModel(event, Blocks.ENDER_CHEST, () -> CHEST_MODELS[3][0][northIdx],
                () -> EnhancedBlockEntities.CONFIG.renderEnhancedChests);

        for (EnumDyeColor color : EnumDyeColor.values()) {
            Block shulkerBlock = BlockShulkerBox.getBlockByColor(color);
            final int meta = color.getMetadata();
            replaceItemModel(event, shulkerBlock, () -> SHULKER_FULL_MODELS[meta][EnumFacing.UP.getIndex()],
                    () -> EnhancedBlockEntities.CONFIG.renderEnhancedShulkerBoxes);
        }
    }

    private static void replaceItemModel(ModelBakeEvent event, Block block, java.util.function.Supplier<IBakedModel> modelSupplier, java.util.function.BooleanSupplier enabledSupplier) {
        Item item = Item.getItemFromBlock(block);
        ResourceLocation regName = item.getRegistryName();
        if (regName == null) return;
        ModelResourceLocation loc = new ModelResourceLocation(regName, "inventory");
        IBakedModel existing = event.getModelRegistry().getObject(loc);
        if (existing != null) {
            event.getModelRegistry().putObject(loc, new DynamicItemBakedModel(modelSupplier, existing, enabledSupplier));
        }
    }

    public static void onReloadModels(Map<IBlockState, IBakedModel> store) {
        if (EMPTY_MODEL == null) {
            bakeAll();
        }

        // Chests
        if (EnhancedBlockEntities.CONFIG.renderEnhancedChests) {
            registerChestStates(store, Blocks.CHEST, false);
            registerChestStates(store, Blocks.TRAPPED_CHEST, true);
            registerEnderChestStates(store);
        }

        // Signs
        if (EnhancedBlockEntities.CONFIG.renderEnhancedSigns) {
            for (int rot = 0; rot < 16; rot++) {
                IBlockState state = Blocks.STANDING_SIGN.getDefaultState().withProperty(BlockStandingSign.ROTATION, rot);
                final int r = rot;
                store.put(state, new DynamicBakedModel(s -> STANDING_SIGN_MODELS[r], () -> EnhancedBlockEntities.CONFIG.signAO, SPRITE_SIGN));
            }
            for (EnumFacing facing : EnumFacing.HORIZONTALS) {
                IBlockState state = Blocks.WALL_SIGN.getDefaultState().withProperty(BlockWallSign.FACING, facing);
                final int fIdx = facing.getHorizontalIndex();
                store.put(state, new DynamicBakedModel(s -> WALL_SIGN_MODELS[fIdx], () -> EnhancedBlockEntities.CONFIG.signAO, SPRITE_SIGN));
            }
        }

        // Shulker boxes
        if (EnhancedBlockEntities.CONFIG.renderEnhancedShulkerBoxes) {
            for (EnumDyeColor color : EnumDyeColor.values()) {
                Block block = BlockShulkerBox.getBlockByColor(color);
                final int meta = color.getMetadata();
                for (EnumFacing facing : EnumFacing.VALUES) {
                    IBlockState state = block.getDefaultState().withProperty(BlockShulkerBox.FACING, facing);
                    final int fIdx = facing.getIndex();
                    store.put(state, new DynamicBakedModel(s -> selectShulkerModel(meta, fIdx), () -> EnhancedBlockEntities.CONFIG.shulkerBoxAO, SPRITES_SHULKER[meta]));
                }
            }
        }

        // Beds
        if (EnhancedBlockEntities.CONFIG.renderEnhancedBeds) {
            for (IBlockState state : Blocks.BED.getBlockState().getValidStates()) {
                EnumFacing facing = state.getValue(BlockBed.FACING);
                boolean isHead = state.getValue(BlockBed.PART) == BlockBed.EnumPartType.HEAD;
                final int fIdx = facing.getHorizontalIndex();
                final int partIdx = isHead ? 1 : 0;
                store.put(state, new DynamicBakedModel(s -> selectBedModel(partIdx, fIdx), () -> EnhancedBlockEntities.CONFIG.bedAO, SPRITES_BED[EnumDyeColor.RED.getMetadata()]));
            }
        }
    }

    private static void registerChestStates(Map<IBlockState, IBakedModel> store, Block block, boolean trapped) {
        TextureAtlasSprite particle = trapped ? SPRITE_CHEST_TRAPPED : SPRITE_CHEST_NORMAL;
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            IBlockState state = block.getDefaultState().withProperty(BlockChest.FACING, facing);
            final int fIdx = facing.getHorizontalIndex();
            store.put(state, new DynamicBakedModel(s -> selectChestModel(facing, fIdx, trapped), () -> EnhancedBlockEntities.CONFIG.chestAO, particle));
        }
    }

    private static void registerEnderChestStates(Map<IBlockState, IBakedModel> store) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            IBlockState state = Blocks.ENDER_CHEST.getDefaultState().withProperty(net.minecraft.block.BlockEnderChest.FACING, facing);
            final int fIdx = facing.getHorizontalIndex();
            store.put(state, new DynamicBakedModel(s -> selectEnderChestModel(fIdx), () -> EnhancedBlockEntities.CONFIG.chestAO, SPRITE_CHEST_ENDER));
        }
    }

    private static IBakedModel selectChestModel(EnumFacing facing, int fIdx, boolean trapped) {
        int variant = DateUtil.isChristmas() ? 2 : (trapped ? 1 : 0);
        int partBase = 0; // 0=center, 3=left, 6=right
        boolean open = false;

        RenderContext ctx = RenderContext.get();
        if (ctx.world != null && ctx.pos != null) {
            TileEntity te = ctx.world.getTileEntity(ctx.pos);
            if (te instanceof TileEntityChest) {
                TileEntityChest chest = (TileEntityChest) te;
                if (te instanceof AppearanceStateHolder && ((AppearanceStateHolder) te).getModelState() == 1) {
                    open = true;
                }
                // Determine double chest side using facing
                // Left neighbor in world when looking at front: facing.rotateY()
                // Right neighbor in world when looking at front: facing.rotateYCCW()
                Block selfBlock = chest.getBlockType();
                if (ctx.world.getBlockState(ctx.pos.offset(facing.rotateYCCW())).getBlock() == selfBlock) {
                    partBase = 3; // this block is LEFT half (neighbor is to our right)
                } else if (ctx.world.getBlockState(ctx.pos.offset(facing.rotateY())).getBlock() == selfBlock) {
                    partBase = 6; // this block is RIGHT half (neighbor is to our left)
                }
            }
        }

        if (open) {
            return EnhancedBlockEntities.CONFIG.experimentalChests ? CHEST_MODELS[variant][partBase + 1][fIdx] : EMPTY_MODEL;
        }
        return CHEST_MODELS[variant][partBase][fIdx];
    }

    private static IBakedModel selectEnderChestModel(int fIdx) {
        RenderContext ctx = RenderContext.get();
        if (ctx.world != null && ctx.pos != null) {
            TileEntity te = ctx.world.getTileEntity(ctx.pos);
            if (te instanceof AppearanceStateHolder && ((AppearanceStateHolder) te).getModelState() == 1) {
                return EnhancedBlockEntities.CONFIG.experimentalChests ? CHEST_MODELS[3][1][fIdx] : EMPTY_MODEL;
            }
        }
        return CHEST_MODELS[3][0][fIdx];
    }

    private static IBakedModel selectShulkerModel(int colorMeta, int fIdx) {
        RenderContext ctx = RenderContext.get();
        if (ctx.world != null && ctx.pos != null) {
            TileEntity te = ctx.world.getTileEntity(ctx.pos);
            if (te instanceof AppearanceStateHolder && ((AppearanceStateHolder) te).getModelState() == 1) {
                return SHULKER_BOTTOM_MODELS[colorMeta][fIdx];
            }
        }
        return SHULKER_FULL_MODELS[colorMeta][fIdx];
    }

    private static IBakedModel selectBedModel(int partIdx, int fIdx) {
        int colorMeta = EnumDyeColor.RED.getMetadata();
        RenderContext ctx = RenderContext.get();
        if (ctx.world != null && ctx.pos != null) {
            TileEntity te = ctx.world.getTileEntity(ctx.pos);
            if (te instanceof TileEntityBed) {
                colorMeta = ((TileEntityBed) te).getColor().getMetadata();
            }
        }
        return BED_MODELS[colorMeta][partIdx][fIdx];
    }

    public static IBakedModel getChestLidModel(int variant, int partBase, int fIdx) {
        return CHEST_MODELS[variant][partBase + 2][fIdx];
    }

    public static IBakedModel getChestTrunkModel(int variant, int partBase, int fIdx) {
        return CHEST_MODELS[variant][partBase + 1][fIdx];
    }

    public static IBakedModel getShulkerLidModel(int colorMeta, int fIdx) {
        return SHULKER_LID_MODELS[colorMeta][fIdx];
    }

    private static void bakeAll() {
        EMPTY_MODEL = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(SPRITE_CHEST_NORMAL).makeBakedModel();

        // Bake Chests
        TextureAtlasSprite[] singleSprites = {SPRITE_CHEST_NORMAL, SPRITE_CHEST_TRAPPED, SPRITE_CHEST_CHRISTMAS, SPRITE_CHEST_ENDER};
        TextureAtlasSprite[] doubleSprites = {SPRITE_CHEST_NORMAL_DOUBLE, SPRITE_CHEST_TRAPPED_DOUBLE, SPRITE_CHEST_CHRISTMAS_DOUBLE, null};

        for (int v = 0; v < 4; v++) {
            for (EnumFacing facing : EnumFacing.HORIZONTALS) {
                int fIdx = facing.getHorizontalIndex();
                ModelRotation rot = horizontalRot(facing);
                CHEST_MODELS[v][0][fIdx] = bakeSingleChest(singleSprites[v], rot, true, true);
                CHEST_MODELS[v][1][fIdx] = bakeSingleChest(singleSprites[v], rot, true, false);
                CHEST_MODELS[v][2][fIdx] = bakeSingleChest(singleSprites[v], rot, false, true);

                if (doubleSprites[v] != null) {
                    CHEST_MODELS[v][3][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, true, true, true);
                    CHEST_MODELS[v][4][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, true, false, true);
                    CHEST_MODELS[v][5][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, false, true, true);

                    CHEST_MODELS[v][6][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, true, true, false);
                    CHEST_MODELS[v][7][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, true, false, false);
                    CHEST_MODELS[v][8][fIdx] = bakeDoubleChestHalf(doubleSprites[v], rot, false, true, false);
                }
            }
        }

        // Bake Signs
        for (int r = 0; r < 16; r++) {
            STANDING_SIGN_MODELS[r] = bakeStandingSign(SPRITE_SIGN, r);
        }
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            WALL_SIGN_MODELS[facing.getHorizontalIndex()] = bakeWallSign(SPRITE_SIGN, horizontalRot(facing));
        }

        // Bake Shulkers
        for (int c = 0; c < 16; c++) {
            for (EnumFacing facing : EnumFacing.VALUES) {
                int fIdx = facing.getIndex();
                ModelRotation rot = shulkerRot(facing);
                SHULKER_FULL_MODELS[c][fIdx] = bakeShulker(SPRITES_SHULKER[c], rot, true, true);
                SHULKER_BOTTOM_MODELS[c][fIdx] = bakeShulker(SPRITES_SHULKER[c], rot, true, false);
                SHULKER_LID_MODELS[c][fIdx] = bakeShulker(SPRITES_SHULKER[c], rot, false, true);
            }
        }

        // Bake Beds
        for (int c = 0; c < 16; c++) {
            for (EnumFacing facing : EnumFacing.HORIZONTALS) {
                int fIdx = facing.getHorizontalIndex();
                ModelRotation rot = horizontalRot(facing);
                BED_MODELS[c][0][fIdx] = bakeBedPiece(SPRITES_BED[c], rot, false);
                BED_MODELS[c][1][fIdx] = bakeBedPiece(SPRITES_BED[c], rot, true);
            }
        }
    }

    private static ModelRotation horizontalRot(EnumFacing facing) {
        switch (facing) {
            case NORTH: return ModelRotation.X0_Y0;
            case EAST: return ModelRotation.X0_Y90;
            case SOUTH: return ModelRotation.X0_Y180;
            case WEST: return ModelRotation.X0_Y270;
            default: return ModelRotation.X0_Y0;
        }
    }

    private static ModelRotation shulkerRot(EnumFacing facing) {
        switch (facing) {
            case UP: return ModelRotation.X0_Y0;
            case DOWN: return ModelRotation.X180_Y0;
            case NORTH: return ModelRotation.X90_Y0;
            case SOUTH: return ModelRotation.X90_Y180;
            case WEST: return ModelRotation.X90_Y270;
            case EAST: return ModelRotation.X90_Y90;
            default: return ModelRotation.X0_Y0;
        }
    }

    // --- Single Chest (64x64) ---
    private static IBakedModel bakeSingleChest(TextureAtlasSprite sprite, ModelRotation rot, boolean trunk, boolean lid) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        if (trunk) {
            // When closed (trunk && lid), stop trunk at y=9 to prevent 1px z-fighting with lid [9..14]
            float topY = lid ? 9 : 10;
            float vTop = lid ? 34 : 33;
            addQuad(b, sprite, 64, 64, 1, 0, 1, 15, topY, 15, EnumFacing.NORTH, 14, vTop, 28, 43, rot, null);
            addQuad(b, sprite, 64, 64, 1, 0, 1, 15, topY, 15, EnumFacing.SOUTH, 42, vTop, 56, 43, rot, null);
            addQuad(b, sprite, 64, 64, 1, 0, 1, 15, topY, 15, EnumFacing.WEST, 28, vTop, 42, 43, rot, null);
            addQuad(b, sprite, 64, 64, 1, 0, 1, 15, topY, 15, EnumFacing.EAST, 0, vTop, 14, 43, rot, null);
            addQuad(b, sprite, 64, 64, 1, 0, 1, 15, topY, 15, EnumFacing.DOWN, 28, 19, 42, 33, rot, null);
            if (!lid) {
                addQuad(b, sprite, 64, 64, 1, 0, 1, 15, 10, 15, EnumFacing.UP, 14, 19, 28, 33, rot, null);
            }
        }
        if (lid) {
            // Lid 14x5x14 at (1,9,1)-(15,14,15), texOffset (0, 0)
            addModelBox(b, sprite, 64, 64, 1, 9, 1, 15, 14, 15, 0, 0, 14, 5, 14, rot, null);
            // Knob 2x4x1 at (7,7,0)-(9,11,1), texOffset (0, 0)
            addModelBox(b, sprite, 64, 64, 7, 7, 0, 9, 11, 1, 0, 0, 2, 4, 1, rot, null);
        }
        return b.makeBakedModel();
    }

    // --- Double Chest Half (128x64) ---
    private static IBakedModel bakeDoubleChestHalf(TextureAtlasSprite sprite, ModelRotation rot, boolean trunk, boolean lid, boolean isLeft) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        // isLeft = EAST block in NORTH orientation: [0..15] in X, uses first 15px of 30px box
        // !isLeft (right) = WEST block in NORTH orientation: [1..16] in X, uses second 15px of 30px box
        float x1 = isLeft ? 0 : 1;
        float x2 = isLeft ? 15 : 16;
        if (trunk) {
            float topY = lid ? 9 : 10;
            addDoubleChestHalfBox(b, sprite, x1, 0, 1, x2, topY, 15, 0, 19, 30, 10, 14, isLeft, rot, lid);
        }
        if (lid) {
            addDoubleChestHalfBox(b, sprite, x1, 9, 1, x2, 14, 15, 0, 0, 30, 5, 14, isLeft, rot, false);
            // Knob 1px half at seam
            float kx1 = isLeft ? 0 : 15;
            float kx2 = isLeft ? 1 : 16;
            float kuOffset = isLeft ? 1 : 0;
            float knOffset = isLeft ? 0 : 1;
            addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.NORTH, 1 + knOffset, 1, 2 + knOffset, 5, rot, null);
            addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.SOUTH, 3 + kuOffset, 1, 4 + kuOffset, 5, rot, null);
            addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.UP, 1 + kuOffset, 0, 2 + kuOffset, 1, rot, null);
            addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.DOWN, 3 + kuOffset, 0, 4 + kuOffset, 1, rot, null);
            if (isLeft) {
                addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.EAST, 2, 1, 3, 5, rot, null);
            } else {
                addQuad(b, sprite, 128, 128, kx1, 7, 0, kx2, 11, 1, EnumFacing.WEST, 0, 1, 1, 5, rot, null);
            }
        }
        return b.makeBakedModel();
    }

    private static void addDoubleChestHalfBox(SimpleBakedModel.Builder b, TextureAtlasSprite sprite,
                                              float x1, float y1, float z1, float x2, float y2, float z2,
                                              float u, float v, float dx, float dy, float dz, boolean isLeft, ModelRotation rot, boolean omitTopAndTrim1Px) {
        float vTop = omitTopAndTrim1Px ? v + dz + 1 : v + dz;
        // In 128x64 ModelLargeChest:
        // Front (-Z): u+dz .. u+dz+dx (30px). Left half is [u+dz .. u+dz+15], Right half is [u+dz+15 .. u+dz+30]
        float frontU1 = isLeft ? u + dz : u + dz + 15;
        float frontU2 = isLeft ? u + dz + 15 : u + dz + 30;
        addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.NORTH, frontU1, vTop, frontU2, v + dz + dy, rot, null);

        // Back (+Z): u+dz+dx+dz .. u+dz+dx+dz+dx (30px), reversed X
        float backU1 = isLeft ? u + dz + dx + dz + 15 : u + dz + dx + dz;
        float backU2 = isLeft ? u + dz + dx + dz + 30 : u + dz + dx + dz + 15;
        addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.SOUTH, backU1, vTop, backU2, v + dz + dy, rot, null);

        // Top (+Y): u+dz .. u+dz+dx (30px). In FaceBakery UP: u1=minX (WEST), u2=maxX (EAST)
        // isLeft (EAST block): minX is seam (u+dz+15), maxX is outer EAST (u+dz+30)
        // !isLeft (WEST block): minX is outer WEST (u+dz), maxX is seam (u+dz+15)
        if (!omitTopAndTrim1Px) {
            float topU1 = isLeft ? u + dz + 15 : u + dz;
            float topU2 = isLeft ? u + dz + 30 : u + dz + 15;
            addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.UP, topU1, v, topU2, v + dz, rot, null);
        }

        // Bottom (-Y): u+dz+dx .. u+dz+dx+dx (30px)
        float botU1 = isLeft ? u + dz + dx + 15 : u + dz + dx;
        float botU2 = isLeft ? u + dz + dx + 30 : u + dz + dx + 15;
        addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.DOWN, botU1, v, botU2, v + dz, rot, null);

        if (isLeft) {
            // Outer EAST side (+X)
            addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.EAST, u, vTop, u + dz, v + dz + dy, rot, null);
        } else {
            // Outer WEST side (-X)
            addQuad(b, sprite, 128, 128, x1, y1, z1, x2, y2, z2, EnumFacing.WEST, u + dz + dx, vTop, u + dz + dx + dz, v + dz + dy, rot, null);
        }
    }

    // --- Signs (64x32) ---
    private static IBakedModel bakeStandingSign(TextureAtlasSprite sprite, int rotation) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        // 16 rotations -> 4 base quadrants * 4 sub-angles (0, -22.5, -45, 22.5)
        // rotation 0 = facing SOUTH (ModelRotation.X0_Y180), rotation 8 = facing NORTH (ModelRotation.X0_Y0)
        int quad = ((rotation + 1) / 4) % 4;
        int rem = rotation - quad * 4;
        if (rem < -1) rem += 16;
        float angle = -rem * 22.5F;
        if (angle > 45.0F) angle -= 360.0F;
        if (angle < -45.0F) angle += 360.0F;

        ModelRotation[] rots = {ModelRotation.X0_Y180, ModelRotation.X0_Y270, ModelRotation.X0_Y0, ModelRotation.X0_Y90};
        ModelRotation mr = rots[quad];
        BlockPartRotation bpr = Math.abs(angle) > 0.01F ? new BlockPartRotation(new Vector3f(0.5F, 0.5F, 0.5F), EnumFacing.Axis.Y, angle, false) : null;

        // Stick: 2x14x2 scaled by 2/3 -> 1.3333 x 9.3333 x 1.3333 at x=[7.3333..8.6667], y=[0..9.3333], z=[7.3333..8.6667]
        // sign.png (64x32) is square-padded to 64x64 in NonSquareSprite
        addModelBox(b, sprite, 64, 64, 7.3333F, 0.0F, 7.3333F, 8.6667F, 9.3333F, 8.6667F, 0, 14, 2, 14, 2, mr, bpr);
        // Board: 24x12x2 scaled by 2/3 -> 16 x 8 x 1.3333 at x=[0..16], y=[9.3333..17.3333], z=[7.3333..8.6667]
        addModelBox(b, sprite, 64, 64, 0.0F, 9.3333F, 7.3333F, 16.0F, 17.3333F, 8.6667F, 0, 0, 24, 12, 2, mr, bpr);
        return b.makeBakedModel();
    }

    private static IBakedModel bakeWallSign(TextureAtlasSprite sprite, ModelRotation rot) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        // Wall sign sits against the back wall (+Z in NORTH orientation -> z=[14.6667..16], y=[4.3333..12.3333])
        addModelBox(b, sprite, 64, 64, 0.0F, 4.3333F, 14.6667F, 16.0F, 12.3333F, 16.0F, 0, 0, 24, 12, 2, rot, null);
        return b.makeBakedModel();
    }

    // --- Shulker Box (64x64) ---
    private static IBakedModel bakeShulker(TextureAtlasSprite sprite, ModelRotation rot, boolean bottom, boolean lid) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        if (bottom && lid) {
            // Lid has transparent cutout windows on y=[4..8]; keep full base slightly inset (0.02px) behind lid so base shows through with zero z-fighting
            addModelBox(b, sprite, 64, 64, 0.02F, 0.0F, 0.02F, 15.98F, 8.0F, 15.98F, 0, 28, 16, 8, 16, rot, null);
            addModelBox(b, sprite, 64, 64, 0.0F, 4.0F, 0.0F, 16.0F, 16.0F, 16.0F, 0, 0, 16, 12, 16, rot, null);
        } else {
            if (bottom) {
                addModelBox(b, sprite, 64, 64, 0, 0, 0, 16, 8, 16, 0, 28, 16, 8, 16, rot, null);
                // Add inward-facing interior faces so the open shulker box shows the inside of its base walls & floor
                addQuad(b, sprite, 64, 64, 0, 0, 15.98F, 16, 8, 15.98F, EnumFacing.NORTH, 48, 44, 64, 52, rot, null);
                addQuad(b, sprite, 64, 64, 0, 0, 0.02F, 16, 8, 0.02F, EnumFacing.SOUTH, 16, 44, 32, 52, rot, null);
                addQuad(b, sprite, 64, 64, 15.98F, 0, 0, 15.98F, 8, 16, EnumFacing.WEST, 0, 44, 16, 52, rot, null);
                addQuad(b, sprite, 64, 64, 0.02F, 0, 0, 0.02F, 8, 16, EnumFacing.EAST, 32, 44, 48, 52, rot, null);
                addQuad(b, sprite, 64, 64, 0, 0.02F, 0, 16, 0.02F, 16, EnumFacing.UP, 32, 28, 48, 44, rot, null);
            }
            if (lid) {
                addModelBox(b, sprite, 64, 64, 0, 4, 0, 16, 16, 16, 0, 0, 16, 12, 16, rot, null);
            }
        }
        return b.makeBakedModel();
    }

    // --- Bed (64x64) ---
    private static IBakedModel bakeBedPiece(TextureAtlasSprite sprite, ModelRotation rot, boolean isHead) {
        SimpleBakedModel.Builder b = new SimpleBakedModel.Builder(new ModelBlockStub(), ItemOverrideList.NONE).setTexture(sprite);
        // ModelBed has 16x16x6 boxes rotated 90 deg around X
        float v = isHead ? 0 : 22;
        addQuad(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.UP, 6, v + 6, 22, v + 22, rot, null);
        addQuad(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.DOWN, 28, v + 6, 44, v + 22, rot, null);
        if (isHead) {
            addQuadRot(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.NORTH, 6, v, 22, v + 6, 180, rot, null);
        } else {
            addQuadRot(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.SOUTH, 22, v, 38, v + 6, 180, rot, null);
        }
        addQuadRot(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.EAST, 22, v + 6, 28, v + 22, 90, rot, null);
        addQuadRot(b, sprite, 64, 64, 0, 3, 0, 16, 9, 16, EnumFacing.WEST, 0, v + 6, 6, v + 22, 270, rot, null);

        // 2 legs at corners: 3x3x3 at y=[0..3]
        if (isHead) {
            addModelBox(b, sprite, 64, 64, 0, 0, 0, 3, 3, 3, 50, 6, 3, 3, 3, rot, null);
            addModelBox(b, sprite, 64, 64, 13, 0, 0, 16, 3, 3, 50, 18, 3, 3, 3, rot, null);
        } else {
            addModelBox(b, sprite, 64, 64, 0, 0, 13, 3, 3, 16, 50, 0, 3, 3, 3, rot, null);
            addModelBox(b, sprite, 64, 64, 13, 0, 13, 16, 3, 16, 50, 12, 3, 3, 3, rot, null);
        }
        return b.makeBakedModel();
    }

    // Standard ModelBox UV layout mapped to world coords (NORTH = front -Z)
    private static void addModelBox(SimpleBakedModel.Builder b, TextureAtlasSprite sprite, float texW, float texH,
                                    float x1, float y1, float z1, float x2, float y2, float z2,
                                    float u, float v, float dx, float dy, float dz,
                                    ModelRotation rot, @Nullable BlockPartRotation partRot) {
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.NORTH, u + dz, v + dz, u + dz + dx, v + dz + dy, rot, partRot);
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.SOUTH, u + dz + dx + dz, v + dz, u + dz + dx + dz + dx, v + dz + dy, rot, partRot);
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.WEST, u + dz + dx, v + dz, u + dz + dx + dz, v + dz + dy, rot, partRot);
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.EAST, u, v + dz, u + dz, v + dz + dy, rot, partRot);
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.UP, u + dz, v, u + dz + dx, v + dz, rot, partRot);
        addQuad(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, EnumFacing.DOWN, u + dz + dx, v, u + dz + dx + dx, v + dz, rot, partRot);
    }

    private static void addQuad(SimpleBakedModel.Builder b, TextureAtlasSprite sprite, float texW, float texH,
                                float x1, float y1, float z1, float x2, float y2, float z2,
                                EnumFacing face, float u1, float v1, float u2, float v2,
                                ModelRotation rot, @Nullable BlockPartRotation partRot) {
        addQuadRot(b, sprite, texW, texH, x1, y1, z1, x2, y2, z2, face, u1, v1, u2, v2, 0, rot, partRot);
    }

    private static void addQuadRot(SimpleBakedModel.Builder b, TextureAtlasSprite sprite, float texW, float texH,
                                   float x1, float y1, float z1, float x2, float y2, float z2,
                                   EnumFacing face, float u1, float v1, float u2, float v2, int uvRot,
                                   ModelRotation rot, @Nullable BlockPartRotation partRot) {
        float[] uvs = new float[]{
                (u1 / texW) * 16.0F,
                (v1 / texH) * 16.0F,
                (u2 / texW) * 16.0F,
                (v2 / texH) * 16.0F
        };
        BlockFaceUV faceUV = new BlockFaceUV(uvs, uvRot);
        BlockPartFace partFace = new BlockPartFace(null, -1, "", faceUV);
        BakedQuad quad = FACE_BAKERY.makeBakedQuad(
                new Vector3f(x1, y1, z1),
                new Vector3f(x2, y2, z2),
                partFace,
                sprite,
                face,
                rot,
                partRot,
                false,
                true
        );
        EnumFacing rotatedFace = rot.rotateFace(face);
        b.addGeneralQuad(quad);
        // Also add as face quad if axis-aligned (no partRot) for culling
        if (partRot == null) {
            // SimpleBakedModel.Builder.addFaceQuad or addGeneralQuad - addGeneralQuad is always rendered and safe for non-full blocks
        }
    }

    private static TextureAtlasSprite registerNonSquareSprite(TextureMap map, String path) {
        ResourceLocation loc = new ResourceLocation("minecraft", path);
        TextureAtlasSprite existing = map.getTextureExtry(loc.toString());
        if (existing != null) {
            return existing;
        }
        NonSquareSprite sprite = new NonSquareSprite(loc.toString());
        map.setTextureEntry(sprite);
        return sprite;
    }

    private static final class NonSquareSprite extends TextureAtlasSprite {
        NonSquareSprite(String spriteName) {
            super(spriteName);
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        @Override
        public boolean load(IResourceManager manager, ResourceLocation location, java.util.function.Function<ResourceLocation, TextureAtlasSprite> textureGetter) {
            this.clearFramesTextureData();
            try (IResource res = manager.getResource(location)) {
                java.awt.image.BufferedImage img = TextureUtil.readBufferedImage(res.getInputStream());
                int origW = img.getWidth();
                int origH = img.getHeight();
                int size = Math.max(origW, origH);
                this.width = size;
                this.height = size;
                int[][] data = new int[Minecraft.getMinecraft().gameSettings.mipmapLevels + 1][];
                data[0] = new int[size * size];
                img.getRGB(0, 0, origW, origH, data[0], 0, size);
                this.framesTextureData.add(data);
                return false;
            } catch (java.io.IOException e) {
                EnhancedBlockEntities.LOG.error("Failed to load non-square sprite {}", location, e);
                return true;
            }
        }
    }

    private static final class ModelBlockStub extends net.minecraft.client.renderer.block.model.ModelBlock {
        ModelBlockStub() {
            super(null, java.util.Collections.emptyList(), new java.util.HashMap<>(), false, false, ItemCameraTransforms.DEFAULT, java.util.Collections.emptyList());
        }
    }
}
