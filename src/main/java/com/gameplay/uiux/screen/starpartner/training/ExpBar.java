package com.gameplay.uiux.screen.starpartner.training;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

//	Thanh EXP dạng kính: rãnh tối có vạch chia, phần đầy gradient xanh lam -> tím, vệt bóng phía trên và một vệt sáng chạy ngang
public final class ExpBar {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final Color TRACK = new Color(8, 12, 36, 190);
	private static final Color TRACK_EDGE = new Color(160, 200, 255, 90);
	private static final Color FILL_LEFT = new Color(90, 200, 255);
	private static final Color FILL_RIGHT = new Color(176, 120, 255);
	private static final Color FILL_FULL_LEFT = new Color(255, 214, 96);
	private static final Color FILL_FULL_RIGHT = new Color(255, 150, 70);
	private static final int TICKS = 10;
	private static final double SHINE_PERIOD_SECONDS = 2.6;

	private ExpBar() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	full: đã chạm giới hạn cấp (đổi sang màu vàng cam)
	public static void paint(Graphics2D g, int x, int y, int w, int h, float ratio, boolean full) {
		float clamped = Math.max(0f, Math.min(1f, ratio));
		Shape oldClip = g.getClip();
		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		RoundRectangle2D track = new RoundRectangle2D.Double(x, y, w, h, h, h);
		g.setColor(TRACK);
		g.fill(track);

		int fillWidth = Math.round(w * clamped);
		if (fillWidth > 0) {
			Color left = full ? FILL_FULL_LEFT : FILL_LEFT;
			Color right = full ? FILL_FULL_RIGHT : FILL_RIGHT;
			RoundRectangle2D fill = new RoundRectangle2D.Double(x, y, Math.max(fillWidth, h), h, h, h);
			g.clip(fill);
			g.setPaint(new LinearGradientPaint(x, 0, x + Math.max(fillWidth, h), 0, new float[]{0f, 1f}, new Color[]{left, right}));
			g.fillRect(x, y, Math.max(fillWidth, h), h);

			g.setPaint(new GradientPaint(0, y, new Color(255, 255, 255, 120), 0, y + h * 0.55f, new Color(255, 255, 255, 0)));	//	Vệt bóng nửa trên
			g.fillRect(x, y, Math.max(fillWidth, h), Math.round(h * 0.55f));

			double phase = (System.nanoTime() / 1e9 / SHINE_PERIOD_SECONDS) % 1.0;											//	Vệt sáng chạy ngang
			int shineX = x - h * 2 + (int) ((Math.max(fillWidth, h) + h * 4) * phase);
			g.setPaint(new LinearGradientPaint(shineX, 0, shineX + h * 2, 0, new float[]{0f, 0.5f, 1f},
					new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 110), new Color(255, 255, 255, 0)}));
			g.fillRect(shineX, y, h * 2, h);
			g.setClip(oldClip);
		}

		g.setColor(new Color(255, 255, 255, 38));																		//	Vạch chia mỗi 10%
		for (int i = 1; i < TICKS; i++) {
			int tx = x + w * i / TICKS;
			g.drawLine(tx, y + h / 4, tx, y + h - h / 4);
		}

		g.setStroke(new BasicStroke(1.4f));
		g.setColor(TRACK_EDGE);
		g.draw(track);
		g.setStroke(new BasicStroke(1f));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);
	}
}