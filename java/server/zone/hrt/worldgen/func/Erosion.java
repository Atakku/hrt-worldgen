// Copyright 2026 Atakku <https://atakku.dev>
//
// This project is dual licensed under MIT and Apache.

package zone.hrt.worldgen.func;

import java.util.List;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import zone.hrt.worldgen.Worldgen;
import zone.hrt.worldgen.Util;

public record Erosion(DensityFunction mountain, DensityFunction edgeNoise)
    implements DensityFunction.SimpleFunction {
  public static final KeyDispatchDataCodec<Erosion> CODEC_HOLDER = KeyDispatchDataCodec
      .of(RecordCodecBuilder.mapCodec(instance -> instance.group(
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("mountain").forGetter(Erosion::mountain),
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("edge_noise").forGetter(Erosion::edgeNoise))
          .apply(instance, Erosion::new)));

  private static final double FAC = 0f;

  public double compute(DensityFunction.FunctionContext pos) {
    if (Util.isOutside(pos, Worldgen.R_BLOCKS))
      return 0;

    Vec3 samplePos = Util.getSamplePos(edgeNoise, pos);
    List<Vec3> positions = Util.getNearestPoints(pos, samplePos).toList();
    Vec3 a = positions.get(0);

    double plateau = Util.sample(a.x, a.z) * 0.05;

    double edgeDist = Util.minEdge(samplePos, positions);
    double riverDist = Math.max(0, edgeDist - Worldgen.RIVER);
    double landDist = samplePos.distanceTo(a);

    double endTresh = (riverDist + landDist) * 0.7;
    double startTresh = Math.max(0, endTresh - 20 - plateau * 2000);

    double delta = Math.clamp((riverDist - startTresh) / (endTresh - startTresh), 0, 1);

    double mountain = this.mountain.compute(pos) * (0.51f + FAC) ;
    double terrain = Mth.lerp(delta, 0.5, 0.3275 - plateau);

    return Math.copySign(Math.min(mountain, terrain), mountain < terrain + FAC ? -1 : 1);
  }

  @Override
  public void fillArray(double[] doubles, ContextProvider ctx) {
    ctx.fillAllDirectly(doubles, this);
  }

  @Override
  public DensityFunction mapAll(Visitor visitor) {
    return visitor.apply(new Erosion(mountain.mapAll(visitor), edgeNoise.mapAll(visitor)));
  }

  @Override
  public double minValue() {
    return mountain.minValue();
  }

  @Override
  public double maxValue() {
    return mountain.maxValue();
  }

  @Override
  public KeyDispatchDataCodec<? extends DensityFunction> codec() {
    return CODEC_HOLDER;
  }
}
