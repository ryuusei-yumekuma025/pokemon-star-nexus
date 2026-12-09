package com.gameplay.uiux.screen.starpartner.training;

import java.awt.*;
import java.awt.geom.Path2D;

//	Các viên ngọc (hình thoi) xếp thành hàng, tự xuống hàng khi hết chỗ, cho cấp tiến hoá: viên đã đạt vàng sáng có quầng, viên chưa đạt chỉ còn viền mờ
public final class RankGems {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final Color GOLD_TOP = new Color(255, 240, 160);
	private static final Color GOLD_BOTTOM = new Color(255, 160, 50);
	private static final Color GLOW = new Color(255, 200, 80, 60);
	private static final Color EMPTY_FILL = new Color(255, 255, 255, 22);
	private static final Color EMPTY_EDGE = new Color(190, 205, 255, 110);

	private RankGems() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	Vẽ max viên từ (x, y), mỗi viên rộng size, cách nhau gap; rank viên đầu là viên đã đạt. Hết bề ngang maxWidth thì xuống hàng.
	//	Trả về chiều cao cả khối ngọc (để người gọi đặt phần tiếp theo bên dưới)
	public static int paint(Graphics2D g, int x, int y, int rank, int max, int size, int gap, int maxWidth) {
		int perRow = Math.max(1, (maxWidth + gap) / (size + gap));
		int rows = (max + perRow - 1) / perRow;
		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		for (int i = 0; i < max; i++) {
			int gx = x + (i % perRow) * (size + gap);
			int gy = y + (i / perRow) * (size + gap);
			Path2D.Double gem = diamond(gx, gy, size);
			if (i < rank) {
				g.setColor(GLOW);
				g.fill(diamond(gx - size * 0.18, gy - size * 0.18, size * 1.36));
				g.setPaint(new GradientPaint(0, gy, GOLD_TOP, 0, gy + size, GOLD_BOTTOM));
				g.fill(gem);
				g.setPaint(new GradientPaint(0, gy, new Color(255, 255, 255, 150), 0, gy + size * 0.5f, new Color(255, 255, 255, 0)));
				g.fill(diamondTopHalf(gx, gy, size));
				g.setStroke(new BasicStroke(1.4f));
				g.setColor(new Color(255, 255, 255, 220));
			} else {
				g.setColor(EMPTY_FILL);
				g.fill(gem);
				g.setStroke(new BasicStroke(1.2f));
				g.setColor(EMPTY_EDGE);
			}
			g.draw(gem);
		}

		g.setStroke(new BasicStroke(1f));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);
		return rows * size + Math.max(0, rows - 1) * gap;
	}

	private static Path2D.Double diamond(double x, double y, double size) {
		Path2D.Double p = new Path2D.Double();
		p.moveTo(x + size / 2, y);
		p.lineTo(x + size, y + size / 2);
		p.lineTo(x + size / 2, y + size);
		p.lineTo(x, y + size / 2);
		p.closePath();
		return p;
	}

	private static Path2D.Double diamondTopHalf(double x, double y, double size) {
		Path2D.Double p = new Path2D.Double();
		p.moveTo(x + size / 2, y);
		p.lineTo(x + size, y + size / 2);
		p.lineTo(x, y + size / 2);
		p.closePath();
		return p;
	}
}