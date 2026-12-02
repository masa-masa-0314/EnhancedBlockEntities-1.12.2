package foundationgames.enhancedblockentities.util;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public final class RenderContext {
    private static final ThreadLocal<RenderContext> CONTEXT = ThreadLocal.withInitial(RenderContext::new);

    public IBlockAccess world;
    public BlockPos pos;
    public int depth;

    private RenderContext() {}

    public static RenderContext get() {
        return CONTEXT.get();
    }

    public static void push(IBlockAccess world, BlockPos pos) {
        RenderContext ctx = CONTEXT.get();
        ctx.world = world;
        ctx.pos = pos;
        ctx.depth++;
    }

    public static void pop() {
        RenderContext ctx = CONTEXT.get();
        if (ctx.depth > 0) {
            ctx.depth--;
        }
        if (ctx.depth == 0) {
            ctx.world = null;
            ctx.pos = null;
        }
    }
}
