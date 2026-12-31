package cn.aurorian.oasis.world;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

public enum UmbrellaTreeKind implements StringRepresentable {
    LEANING("leaning_umbrella_tree"),
    HOLLOW("hollow_umbrella_tree"),
    MAIN("main_umbrella_tree");

    public static final com.mojang.serialization.Codec<UmbrellaTreeKind> CODEC =
            StringRepresentable.fromEnum(UmbrellaTreeKind::values);
    private final String id;

    UmbrellaTreeKind(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public Map<BlockPos, BlockState> plan(BlockPos origin, long seed) {
        Map<BlockPos, BlockState> base =
                switch (this) {
                    case LEANING -> LeaningUmbrellaTreeGenerator.plan(origin, seed);
                    case HOLLOW -> HollowUmbrellaTreeGenerator.plan(origin, seed, 0).blocks();
                    case MAIN -> MainUmbrellaTreeGenerator.plan(origin, seed, 0, 0, 0).blocks();
                };
        Map<BlockPos, BlockState> varied = UmbrellaTreeHeight.vary(base, seed);
        if (this == MAIN) {
            varied = UmbrellaTreeCanopy.vary(varied, seed);
            varied = UmbrellaTreeThickness.vary(varied, seed);
        }
        return UmbrellaTreePalette.prepare(varied);
    }
}
