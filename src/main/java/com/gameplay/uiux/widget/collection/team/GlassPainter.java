package com.gameplay.uiux.widget.collection.team;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

//	Các hàm vẽ chung của phong cách "kính + băng nhọn" (nền, băng, khung, chữ)
public final class GlassPainter {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int PANEL_ARC = 20;
	public static final Color BLUE_TOP = new Color(96, 152, 240, 240);
	public static final Color BLUE_BOTTOM = new Color(40, 84, 190, 240);
	public static final Color PURPLE_TOP = new Color(150, 120, 230, 235);
	public static final Color PURPLE_BOTTOM = new Color(96, 72, 190, 235);
	public static final Color RED_TOP = new Color(226, 110, 110, 240);
	public static final Color RED_BOTTOM = new Color(160, 46, 56, 240);

	private GlassPainter() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Background / Panel																								*/

	public static void background(Graphics2D g, int width, int height) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setPaint(new GradientPaint(0, 0, new Color(8, 10, 28), 0, height, new Color(30, 22, 64)));
		g.fillRect(0, 0, width, height);
	}

	public static void panel(Graphics2D g, int x, int y, int w, int h) {
		RoundRectangle2D panel = new RoundRectangle2D.Double(x, y, w, h, PANEL_ARC, PANEL_ARC);

		for (int i = 1; i <= 5; i++) {
			g.setColor(new Color(0, 0, 0, 14));
			g.fill(new RoundRectangle2D.Double(x - i * 2, y - i * 2 + 6, w + i * 4, h + i * 4,
					PANEL_ARC + i * 4, PANEL_ARC + i * 4));
		}

		g.setPaint(new GradientPaint(0, y, new Color(255, 255, 255, 38), 0, y + h, new Color(110, 175, 255, 26)));
		g.fill(panel);
	}

	//	Băng hai đầu nhọn
	public static void ribbon(Graphics2D g, int x, int y, int w, int h, Color top, Color bottom) {
		int tip = h / 3;
		Path2D p = new Path2D.Double();
		p.moveTo(x + tip, y);
		p.lineTo(x + w - tip, y);
		p.lineTo(x + w, y + h / 2.0);
		p.lineTo(x + w - tip, y + h);
		p.lineTo(x + tip, y + h);
		p.lineTo(x, y + h / 2.0);
		p.closePath();

		g.setColor(new Color(0, 0, 0, 70));
		g.translate(0, 3);
		g.fill(p);
		g.translate(0, -3);

		g.setPaint(new GradientPaint(0, y, top, 0, y + h, bottom));
		g.fill(p);
		g.setStroke(new BasicStroke(2f));
		g.setColor(new Color(255, 255, 255, 200));
		g.draw(p);
		g.setStroke(new BasicStroke(1f));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Text																											*/

	//	Chữ trắng có bóng, canh giữa theo centerX
	public static void label(Graphics2D g, Font font, String text, int centerX, int baseline, float size) {
		g.setFont(font.deriveFont(size));
		int x = centerX - g.getFontMetrics().stringWidth(text) / 2;
		g.setColor(new Color(0, 20, 70, 130));
		g.drawString(text, x + 1, baseline + 2);
		g.setColor(Color.WHITE);
		g.drawString(text, x, baseline);
	}

	//	Như label nhưng thu nhỏ chữ cho vừa maxWidth
	public static void labelFit(Graphics2D g, Font font, String text, int centerX, int baseline, float size, int maxWidth) {
		float fitted = size;
		g.setFont(font.deriveFont(fitted));
		while (fitted > 10f && g.getFontMetrics().stringWidth(text) > maxWidth) {
			fitted -= 1f;
			g.setFont(font.deriveFont(fitted));
		}
		label(g, font, text, centerX, baseline, fitted);
	}

	public static void centered(Graphics2D g, Font font, String text, int centerX, int baseline, float size, Color color) {
		g.setFont(font.deriveFont(size));
		g.setColor(color);
		g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
	}
}
