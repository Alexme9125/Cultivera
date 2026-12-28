package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.SaveTags;
import com.machinera.mhera.api.crop.CropLineage;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import com.machinera.mhera.crop.CropGenomeCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Non-ticking root. No timer, marker or generation counter is added to old ordinary produce. */
final class FieldRoot extends RootBody {
    static final int PRODUCTION = 0, PENDING = 1, PROTECTED = 2, SEED = 3, LATE = 4;
    static final long LATE_TICKS = 1200;
    private long revision;

    FieldRoot(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    static String encode(Seed seed) {
        return CropGenomeCodec.encode(
                new CropGenomeCodec.Seed(seed.speciesId(), seed.genome(), seed.scan()));
    }

    static Seed decode(String value) {
        var seed = CropGenomeCodec.decode(value);
        return seed == null ? null : new Seed(seed.speciesId(), seed.genes(), seed.scan());
    }

    static Seed ordinary(String species) {
        return new Seed(species, CropSeedAccess.catalog().defaultGenome(species), 0);
    }

    static boolean available(Seed seed) {
        return seed != null && CropSeedAccess.catalog().available(seed.speciesId(), seed.genome());
    }

    static boolean stable(Seed seed) {
        return available(seed) && CropLineage.stable(seed.speciesId(), seed.genome());
    }

    String value(String key) {
        return SaveTags.getString(data, key);
    }

    Seed stock(String species) {
        if (!data.contains("stock")) return ordinary(species);
        var seed = decode(value("stock"));
        return seed != null && species.equals(seed.speciesId()) ? seed : null;
    }

    boolean bredOrPending() {
        return data.contains("stock") || data.contains("child");
    }

    boolean pending() {
        return data.contains("child");
    }

    long revision() {
        return revision;
    }

    long harvests() {
        return SaveTags.getLong(data, "harvests");
    }

    void changed() {
        revision++;
        setChanged();
    }

    void plant(Seed seed) {
        data.putString("stock", encode(seed));
        changed();
    }

    void pollinate(Seed pollen, Seed child, String condition) {
        data.putString("pollen", encode(pollen));
        data.putString("condition", condition);
        data.putString("child", encode(child));
        changed();
    }

    void mature(long now) {
        data.putLong("ripe", now);
        changed();
    }

    int lateDelay(long now) {
        if (!data.contains("ripe")) return -1;
        long elapsed = Math.max(0, now - SaveTags.getLong(data, "ripe"));
        return (int) Math.max(0, LATE_TICKS - elapsed);
    }

    boolean late(long now) {
        return lateDelay(now) == 0;
    }

    void collected() {
        data.remove("pollen");
        data.remove("condition");
        data.remove("child");
        data.remove("ripe");
        data.putLong("harvests", harvests() + 1);
        changed();
    }
}
