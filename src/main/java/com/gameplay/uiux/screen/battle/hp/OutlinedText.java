package com.gameplay.uiux.screen.battle.hp;

import java.awt.*;

public final class OutlinedText {

	private OutlinedText() {
	}

	//	Vẽ text bắt đầu từ left, đường cơ sở baseline; viền dày hơn khi chữ lớn
	public static void draw(Graphics2D g, String text, int left, int baseline, Color color) {
		Font font = g.getFont();
		Shape outline = font.createGlyphVector(g.getFontRenderContext(), text).getOutline((float) left, (float) baseline);

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		g.setStroke(new BasicStroke(font.getSize2D() > 16f ? 4f : 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(10, 16, 24, 235));
		g.draw(outline);
		g.setStroke(oldStroke);
		g.setColor(color);
		g.fill(outline);

		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	public static void drawCentered(Graphics2D g, String text, int centerX, int baseline, Color color) {
		draw(g, text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline, color);
	}

	//	Vẽ text bên phải: kết thúc tại right
	public static void drawRight(Graphics2D g, String text, int right, int baseline, Color color) {
		draw(g, text, right - g.getFontMetrics().stringWidth(text), baseline, color);
	}
}