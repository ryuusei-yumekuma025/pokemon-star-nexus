package com.gameplay.uiux.screen.battle.move;

import java.awt.Color;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//	Kiểu hiển thị của một hệ (type): màu nền, viền, viền chữ và hình biểu tượng chìm; ảnh ở resources/assets/ui/battle/type/<tên hệ viết thường>.png
public class MoveTypeStyle {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final String ICON_DIR = "ui/battle/type/";
	private static final float EDGE_DARKNESS = 0.30f;				//	Viền ô: tối hơn nhiều so với màu hệ
	private static final float OUTLINE_LIGHTEN = 0.22f;			//	Viền chữ = màu nền pha thêm trắng chừng này (sáng hơn nền một chút)
	private static final float SHADOW_DARKNESS = 0.5f;				//	Bóng đổ dưới chữ = màu nền nhân hệ số này (tối rõ)
	private static final float TONE_DARKNESS = 1.0f;				//	Hệ số làm tối màu nền (1 = giữ đúng màu hệ gốc)
	private static final float BOTTOM_DARKNESS = 0.82f;
	private static final float TOP_LIGHTEN = 0.15f;

	private static final Map<String, Color> BASE_COLORS = Map.ofEntries(
			Map.entry("normal", new Color(160, 160, 158)),
			Map.entry("fire", new Color(233, 38, 44)),
			Map.entry("water", new Color(41, 129, 239)),
			Map.entry("electric", new Color(247, 186, 0)),
			Map.entry("grass", new Color(60, 155, 35)),
			Map.entry("ice", new Color(59, 218, 255)),
			Map.entry("fighting", new Color(255, 128, 0)),
			Map.entry("poison", new Color(144, 61, 201)),
			Map.entry("ground", new Color(145, 78, 35)),
			Map.entry("flying", new Color(129, 183, 243)),
			Map.entry("psychic", new Color(239, 64, 121)),
			Map.entry("bug", new Color(136, 159, 19)),
			Map.entry("rock", new Color(176, 168, 132)),
			Map.entry("ghost", new Color(111, 65, 112)),
			Map.entry("dragon", new Color(75, 100, 219)),
			Map.entry("dark", new Color(80, 65, 58)),
			Map.entry("steel", new Color(89, 157, 178)),
			Map.entry("fairy", new Color(237, 111, 244)));

	private static final Map<String, MoveTypeStyle> CACHE = new ConcurrentHashMap<>();

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Color top;
	private final Color bottom;
	private final Color edge;
	private final Color outline;
	private final Color shadow;
	private final HexIcon icon;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	private MoveTypeStyle(String typeName, Color baseColor) {
		Color base = scale(baseColor, TONE_DARKNESS);
		this.top = mix(base, Color.WHITE, TOP_LIGHTEN);
		this.bottom = scale(base, BOTTOM_DARKNESS);
		this.edge = scale(base, EDGE_DARKNESS);
		this.outline = mix(base, Color.WHITE, OUTLINE_LIGHTEN);
		this.shadow = scale(base, SHADOW_DARKNESS);
		this.icon = new HexIcon(ICON_DIR + typeName + ".png");
	}

	//	typeName: tên hệ (không phân biệt hoa thường, vd. "FIRE"); hệ lạ (TYPELESS...) hoặc null thì trả null để dùng kiểu mặc định
	public static MoveTypeStyle of(String typeName) {
		if (typeName == null) {
			return null;
		}

		String key = typeName.toLowerCase(Locale.ROOT);
		Color base = BASE_COLORS.get(key);
		return (base == null) ? null : CACHE.computeIfAbsent(key, k -> new MoveTypeStyle(k, base));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Getters																											*/

	public Color getTop() {
		return top;
	}

	public Color getBottom() {
		return bottom;
	}

	public Color getEdge() {
		return edge;
	}

	public Color getOutline() {
		return outline;
	}

	public Color getShadow() {
		return shadow;
	}

	public HexIcon getIcon() {
		return icon;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Helpers																											*/

	private static Color scale(Color c, float factor) {
		return new Color((int) (c.getRed() * factor), (int) (c.getGreen() * factor), (int) (c.getBlue() * factor));
	}

	private static Color mix(Color c, Color other, float amount) {
		return new Color(
				(int) (c.getRed() + (other.getRed() - c.getRed()) * amount),
				(int) (c.getGreen() + (other.getGreen() - c.getGreen()) * amount),
				(int) (c.getBlue() + (other.getBlue() - c.getBlue()) * amount));
	}
}