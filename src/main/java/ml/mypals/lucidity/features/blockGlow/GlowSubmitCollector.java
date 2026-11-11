package ml.mypals.lucidity.features.blockGlow;

import ml.mypals.lucidity.selectiverendering.region.Region;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public final class GlowSubmitCollector extends GlowSubmitForwarder implements SubmitNodeCollector {
	private final SubmitNodeCollector base;
	private final int outline;

	private GlowSubmitCollector(SubmitNodeCollector base, int outline) {
		this.base = base;
		this.outline = outline;
	}

	public static SubmitNodeCollector wrap(SubmitNodeCollector collector, BlockPos pos) {
		UUID id = GlowMeshes.blockEntityRegion(pos);
		if (id == null) {
			return collector;
		}

		Region region = BlockGlow.STORE.find(id);
		return region == null ? collector : new GlowSubmitCollector(collector, 0xFF000000 | GlowColorOverrides.colorOf(region));
	}

	@Override
	protected int outline() {
		return outline;
	}

	@Override
	protected OrderedSubmitNodeCollector target() {
		return base.order(0);
	}

	@Override
	public @NonNull OrderedSubmitNodeCollector order(int order) {
		return new Layer(base.order(order), outline);
	}

	private static final class Layer extends GlowSubmitForwarder {
		private final OrderedSubmitNodeCollector base;
		private final int outline;

		Layer(OrderedSubmitNodeCollector base, int outline) {
			this.base = base;
			this.outline = outline;
		}

		@Override
		protected int outline() {
			return outline;
		}

		@Override
		protected OrderedSubmitNodeCollector target() {
			return base;
		}
	}
}
