package ml.mypals.lucidity.features.blockGlow;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager.Mode;

public enum GlowMode implements IConfigOptionListEntry {
	OFF(Mode.OFF),
	INSIDE_LISTED(Mode.REGION_INSIDE_LISTED),
	INSIDE_UNLISTED(Mode.REGION_INSIDE_UNLISTED),
	INSIDE(Mode.REGION_INSIDE);

	private final Mode display;

	GlowMode(Mode display) {
		this.display = display;
	}

	public Mode display() {
		return display;
	}

	public boolean usesList() {
		return this == INSIDE_LISTED || this == INSIDE_UNLISTED;
	}

	public boolean glows(boolean listed) {
		return switch (this) {
			case OFF -> false;
			case INSIDE_LISTED -> listed;
			case INSIDE_UNLISTED -> !listed;
			case INSIDE -> true;
		};
	}

	public GlowMode cycle(int direction) {
		GlowMode[] values = values();
		return values[Math.floorMod(ordinal() + direction, values.length)];
	}

	@Override
	public String getStringValue() {
		return name();
	}

	@Override
	public String getDisplayName() {
		return display.getDisplayName();
	}

	@Override
	public GlowMode cycle(boolean forward) {
		return cycle(forward ? 1 : -1);
	}

	@Override
	public GlowMode fromString(String value) {
		return parse(value);
	}

	public static GlowMode parse(String value) {
		if (value != null) {
			for (GlowMode mode : values()) {
				if (mode.name().equalsIgnoreCase(value.trim())) {
					return mode;
				}
			}
		}

		return OFF;
	}
}
