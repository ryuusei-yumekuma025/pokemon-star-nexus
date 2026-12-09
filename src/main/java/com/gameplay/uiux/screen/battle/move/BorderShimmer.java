package com.gameplay.uiux.screen.battle.move;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Stroke;

//	Viền cầu vồng pastel quanh lục giác (dùng cho chiêu Resonance): dải màu phủ kín cả vòng viền (vàng nhạt - hồng - tím - xanh dương - xanh ngọc - xanh lá), xoay liên tục, phần đầu dải sáng trắng hơn.
//	Mỗi cạnh lục giác là một nét liền tô gradient tuyến tính nên nét sắc, không nhòe
public class BorderShimmer {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final Color[] RAINBOW = {									//	Các mốc màu quanh viền (pastel, nối vòng về mốc đầu)
			new Color(255, 244, 176),											//	Vàng nhạt
			new Color(255, 170, 218),											//	Hồng
			new Color(182, 142, 255),											//	Tím
			new Color(120, 190, 255),											//	Xanh dương
			new Color(116, 240, 228),											//	Xanh ngọc
			new Color(172, 240, 150)											//	Xanh lá
	};
	private static final double GLARE_SHARE = 0.34;								//	Phần đầu dải (so với cả vòng) được pha sáng trắng
	private static final double GLARE_AMOUNT = 0.6;								//	Mức pha trắng tối đa ở đầu dải
	private static final double PERIOD_SECONDS = 3.2;							//	Thời gian chạy hết một vòng
	private static final int STOPS_PER_EDGE = 24;								//	Số mốc màu trên mỗi cạnh của gradient
	private static final float EXTRA_WIDTH = 1f;								//	Dày hơn nét viền thường chừng này để phủ kín nó

	private BorderShimmer() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	Vẽ lên viền của shape (nét thường dày strokeWidth); gọi SAU khi đã vẽ viền thường. c không còn dùng (giữ để đổi chỗ gọi cũ không phải sửa)
	public static void paint(Graphics2D g, Polygon shape, Point c, float strokeWidth, long nowNanos) {
		int n = shape.npoints;
		double[] cumulative = new double[n + 1];									//	Độ dài cộng dồn tới từng đỉnh (đỉnh n = đỉnh 0, hết một vòng)
		for (int i = 0; i < n; i++) {
			int j = (i + 1) % n;
			cumulative[i + 1] = cumulative[i] + Math.hypot(shape.xpoints[j] - shape.xpoints[i], shape.ypoints[j] - shape.ypoints[i]);
		}
		double perimeter = cumulative[n];
		if (perimeter <= 0) {
			return;
		}

		double head = (nowNanos / 1e9) / PERIOD_SECONDS % 1.0 * perimeter;			//	Vị trí đầu dải trên viền
		Stroke oldStroke = g.getStroke();
		Paint oldPaint = g.getPaint();
		g.setStroke(new BasicStroke(strokeWidth + EXTRA_WIDTH, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_ROUND));	//	Đầu vuông nhô ra nửa nét để phủ kín khe ở các đỉnh

		for (int i = 0; i < n; i++) {													//	Mỗi cạnh một nét liền tô gradient tuyến tính: không có đường nối nào nên không nhòe, không vằn
			int j = (i + 1) % n;
			double length = cumulative[i + 1] - cumulative[i];
			if (length <= 0) {
				continue;
			}

			float[] fractions = new float[STOPS_PER_EDGE];
			Color[] colors = new Color[STOPS_PER_EDGE];
			for (int k = 0; k < STOPS_PER_EDGE; k++) {
				fractions[k] = (float) k / (STOPS_PER_EDGE - 1);
				double s = cumulative[i] + length * fractions[k];
				colors[k] = colorAt(((head - s) % perimeter + perimeter) % perimeter / perimeter);
			}
			g.setPaint(new LinearGradientPaint(shape.xpoints[i], shape.ypoints[i], shape.xpoints[j], shape.ypoints[j], fractions, colors));
			g.drawLine(shape.xpoints[i], shape.ypoints[i], shape.xpoints[j], shape.ypoints[j]);
		}

		g.setPaint(oldPaint);
		g.setStroke(oldStroke);
	}

	//	Màu tại vị trí u quanh vòng (u = 0 là đầu dải): cầu vồng pha thêm trắng ở phần đầu
	private static Color colorAt(double u) {
		double glare = Math.max(0, 1 - u / GLARE_SHARE) * GLARE_AMOUNT;
		return mix(rainbowAt(u), Color.WHITE, glare);
	}

	//	Màu tại vị trí u (0..1) quanh vòng: nội suy giữa các mốc, mốc cuối nối lại mốc đầu
	private static Color rainbowAt(double u) {
		double pos = u * RAINBOW.length;
		int i = (int) Math.floor(pos) % RAINBOW.length;
		return mix(RAINBOW[i], RAINBOW[(i + 1) % RAINBOW.length], pos - Math.floor(pos));
	}

	private static Color mix(Color a, Color b, double t) {
		return new Color(
				(int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
				(int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				(int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
	}
}