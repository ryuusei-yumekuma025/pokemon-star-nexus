package com.gameplay.uiux.widget.font;

import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

//	Chữ cách điệu: giãn cách chữ (tracking), đổ màu gradient trên-dưới, viền và bóng đổ. Vẽ theo đường nét của từng ký tự nên giữ nguyên
//	hình chữ của font (Phantom Guardians, Tektur...) ở mọi cỡ. Không giữ trạng thái
public final class StyledText {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final Color NO_COLOR = null;										//	Không vẽ lớp đó (viền / bóng)

	private StyledText() {}

	/*------------------------------------------------------------------------------------------------------------------
	.	Measure																											*/

	//	Bề ngang của chuỗi khi vẽ với cỡ chữ size và giãn cách tracking (pixel giữa hai ký tự)
	public static int width(Graphics2D g, Font font, String text, float size, float tracking) {
		if (text == null || text.isEmpty()) {
			return 0;
		}

		FontMetrics metrics = g.getFontMetrics(font.deriveFont(size));
		return Math.round(metrics.stringWidth(text) + tracking * (text.length() - 1));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Draw																											*/

	//	Vẽ chữ bắt đầu từ x (mép trái), baseline là đường chân chữ. top / bottom là hai màu gradient; outline, shadow null = không vẽ
	public static void draw(Graphics2D g, Font font, String text, int x, int baseline, float size, float tracking,
							Color top, Color bottom, Color outline, Color shadow) {
		if (text == null || text.isEmpty()) {
			return;
		}

		Font sized = font.deriveFont(size);
		Shape shape = layout(g, sized, text, x, baseline, tracking);
		Paint oldPaint = g.getPaint();
		Stroke oldStroke = g.getStroke();
		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		if (shadow != null) {
			g.setColor(shadow);
			g.fill(AffineTransform.getTranslateInstance(0, Math.max(1.5, size * 0.07)).createTransformedShape(shape));
		}
		if (outline != null) {
			g.setStroke(new BasicStroke(Math.max(1.5f, size * 0.11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(outline);
			g.draw(shape);
		}
		g.setPaint(new GradientPaint(0, baseline - size * 0.78f, top, 0, baseline + size * 0.05f, bottom));
		g.fill(shape);

		g.setPaint(oldPaint);
		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);
	}

	//	Như draw nhưng canh giữa theo centerX
	public static void drawCentered(Graphics2D g, Font font, String text, int centerX, int baseline, float size, float tracking,
									Color top, Color bottom, Color outline, Color shadow) {
		int w = width(g, font, text, size, tracking);
		draw(g, font, text, centerX - w / 2, baseline, size, tracking, top, bottom, outline, shadow);
	}

	//	Như draw nhưng canh phải: mép phải của chữ nằm ở rightEdge
	public static void drawRight(Graphics2D g, Font font, String text, int rightEdge, int baseline, float size, float tracking,
								 Color top, Color bottom, Color outline, Color shadow) {
		int w = width(g, font, text, size, tracking);
		draw(g, font, text, rightEdge - w, baseline, size, tracking, top, bottom, outline, shadow);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Layout																											*/

	//	Ghép đường nét từng ký tự, mỗi ký tự cách nhau advance + tracking
	private static Shape layout(Graphics2D g, Font font, String text, int x, int baseline, float tracking) {
		java.awt.font.FontRenderContext context = g.getFontRenderContext();
		Path2D.Double path = new Path2D.Double();
		double cursor = x;
		for (int i = 0; i < text.length(); i++) {
			GlyphVector glyph = font.createGlyphVector(context, String.valueOf(text.charAt(i)));
			path.append(glyph.getOutline((float) cursor, baseline), false);
			cursor += glyph.getGlyphMetrics(0).getAdvance() + tracking;
		}
		return path;
	}
}