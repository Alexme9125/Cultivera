package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A two-level test garden for checking the field atlas and root overlays on a live client. */
public final class FieldShowcase {
    private static final String[] BACK = {
        "corn",
        "sorghum",
        "pearl_millet",
        "grape",
        "dewberry",
        "golden_hops",
        "hops",
        "moon_grape",
        "lantern_fruit",
        "honey_flax",
        "long_flax",
        "honey_sorghum",
        "flax"
    };
    private static final String[] FRONT = {
        "long_flax",
        "dewberry",
        "golden_hops",
        "lantern_fruit",
        "honey_flax",
        "moon_grape",
        "long_flax",
        "hops",
        "grape"
    };

    private FieldShowcase() {}

    private static void row(ServerLevel level, BlockPos center, String[] row) {
        for (int i = 0; i < row.length; i++) {
            var pos = center.offset(i - row.length / 2, 0, 0);
            var crop = Fields.plant("cvera:" + row[i]);
            level.setBlock(
                    pos.below(),
                    Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7),
                    2);
            if (crop.vine)
                level.setBlockAndUpdate(pos.north(), Blocks.OAK_FENCE.defaultBlockState());
            int mark = row == FRONT && i % 2 == 0 ? i / 2 : 0;
            var state =
                    crop.defaultBlockState()
                            .setValue(CropBlock.AGE, 7)
                            .setValue(FieldCrop.MARK, mark);
            level.setBlock(pos, state, 2);
            if (crop.tall) level.setBlock(pos.above(), state.setValue(FieldCrop.TOP, true), 2);
        }
    }

    /** Places only in the new disposable world checked by the capture driver. */
    public static void build(ServerLevel level, BlockPos at) {
        var species = java.util.Set.of(BACK);
        if (!species.containsAll(FieldVarieties.FOUNDERS)
                || !species.containsAll(FieldVarieties.HYBRIDS))
            throw new IllegalStateException("Missing field variety in showcase");
        var plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        var leaf =
                Blocks.OAK_LEAVES
                        .defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, true);
        for (int x = -9; x <= 9; x++) {
            for (int z = -5; z <= 6; z++) {
                var floor = at.offset(x, -2, z);
                for (int y = 1; y <= 9; y++) {
                    var space = floor.above(y);
                    if (!level.isEmptyBlock(space))
                        level.setBlock(space, Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(
                        floor,
                        (z == 4 || z == 5) && Math.abs(x) < 3
                                ? Blocks.DIRT_PATH.defaultBlockState()
                                : Blocks.GRASS_BLOCK.defaultBlockState(),
                        2);
                if (z <= -1 && Math.abs(x) <= 7) level.setBlock(floor.above(), plank, 2);
                if ((Math.abs(x) == 5 && z >= 0 && z <= 2) || z == 2 && Math.abs(x) <= 5) {
                    level.setBlock(floor, plank, 2);
                }
            }
            if (Math.abs(x) <= 7) {
                level.setBlock(at.offset(x, 3, -2), plank, 2);
                if (Math.abs(x) == 7) {
                    for (int y = 0; y <= 3; y++)
                        level.setBlock(
                                at.offset(x, y, -2),
                                Blocks.STRIPPED_OAK_LOG.defaultBlockState(),
                                2);
                }
                for (int z = -3; z <= -2; z++) level.setBlock(at.offset(x, 4, z), leaf, 2);
            }
        }
        row(level, at.north(2), BACK);
        row(level, at.below().south(), FRONT);
        var lamp = ((BlockItem) Content.item(HangingFruit.ID)).getBlock().defaultBlockState();
        for (int n = 0; n <= 4; n++) {
            level.setBlock(at.offset(2 * n - 4, 2, -2), lamp.setValue(HangingFruit.BERRIES, n), 2);
        }
    }

    /**
     * Waits until both plant segments and all marker and fruit values actually reached the client.
     */
    public static boolean ready(BlockGetter client, BlockPos at) {
        for (var row : new String[][] {BACK, FRONT}) {
            var center = row == BACK ? at.north(2) : at.below().south();
            for (int i = 0; i < row.length; i++) {
                var crop = Fields.plant("cvera:" + row[i]);
                var pos = center.offset(i - row.length / 2, 0, 0);
                var state = client.getBlockState(pos);
                int mark = row == FRONT && i % 2 == 0 ? i / 2 : 0;
                if (!state.is(crop)
                        || state.getValue(CropBlock.AGE) != 7
                        || state.getValue(FieldCrop.MARK) != mark) return false;
                if (crop.tall && !client.getBlockState(pos.above()).is(crop)) return false;
            }
        }
        for (int n = 0; n <= 4; n++) {
            var state = client.getBlockState(at.offset(2 * n - 4, 2, -2));
            if (!(state.getBlock() instanceof HangingFruit)
                    || state.getValue(HangingFruit.BERRIES) != n) return false;
        }
        return true;
    }
}
