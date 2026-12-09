package com.gameplay.uiux.screen.battle.sprite.target;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

//	Vòng aim dưới chân (dưới cả bóng) của unit khi đang chọn mục tiêu: mục tiêu đang nhắm thì đỏ, đậm, các đoạn vòng và bốn vạch ngắm xoay quanh;
//	các mục tiêu còn lại chỉ có vòng trắng mảnh xoay chậm. Vẽ theo đồng hồ (System.nanoTime), không giữ trạng thái
public final class AimRing {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final double SQUASH = 0.40;									//	Dẹt theo phối cảnh: chiều cao = SQUASH * chiều rộng
	private static final Color FOCUS = new Color(255, 80, 64);
	private static final Color CANDIDATE = new Color(255, 255, 255, 150);

	private AimRing() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(cx, cy): tâm bóng trên màn hình, rx: bán kính ngang của vòng
	public static void paint(Graphics2D g, int cx, int cy, int rx, boolean focused, long nowNanos) {
		double seconds = nowNanos / 1_000_000_000.0;
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		if (focused) {
			paintFocused(g, cx, cy, rx, seconds);
		} else {
			paintCandidate(g, cx, cy, rx, seconds);
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Pha nét đứt luôn dương (BasicStroke không nhận pha âm), quay lại sau mỗi chu kỳ nét đứt
	private static float phase(double distance, float period) {
		return (float) (distance % period);
	}

	private static void paintFocused(Graphics2D g, int cx, int cy, int rx, double seconds) {
		double ry = rx * SQUASH;
		double pulse = 0.5 + 0.5 * Math.sin(seconds * 5.0);						//	Nhịp thở của vòng

		g.setColor(new Color(255, 70, 50, (int) (36 + 24 * pulse)));				//	Nền đỏ mờ trong vòng
		g.fill(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));

		g.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f, new float[] {16f, 10f}, phase(seconds * 70, 26f)));
		g.setColor(new Color(10, 0, 0, 160));										//	Bóng đậm sau vòng cho rõ trên mọi nền
		g.draw(new Ellipse2D.Double(cx - rx, cy - ry + 1, rx * 2, ry * 2));
		g.setColor(FOCUS);
		g.draw(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));			//	Vòng ngoài, các đoạn chạy quanh

		double irx = rx * 0.62;
		double iry = irx * SQUASH;
		g.setStroke(new BasicStroke(2f));
		g.setColor(new Color(255, 190, 170, 210));
		g.draw(new Ellipse2D.Double(cx - irx, cy - iry, irx * 2, iry * 2));		//	Vòng trong liền

		g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int k = 0; k < 4; k++) {												//	Bốn vạch ngắm xoay quanh vòng
			double angle = seconds * 1.8 + k * Math.PI / 2;
			double inner = 0.80 + 0.06 * pulse;
			double outer = 1.16 + 0.06 * pulse;
			Line2D tick = new Line2D.Double(
					cx + Math.cos(angle) * rx * inner, cy + Math.sin(angle) * ry * inner,
					cx + Math.cos(angle) * rx * outer, cy + Math.sin(angle) * ry * outer);
			g.setColor(new Color(10, 0, 0, 170));
			g.draw(AffineTransform.getTranslateInstance(0, 1).createTransformedShape(tick));
			g.setColor(Color.WHITE);
			g.draw(tick);
		}
	}

	private static void paintCandidate(Graphics2D g, int cx, int cy, int rx, double seconds) {
		double ry = rx * SQUASH;
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f, new float[] {10f, 12f}, phase(seconds * 28, 22f)));
		g.setColor(new Color(0, 0, 0, 110));
		g.draw(new Ellipse2D.Double(cx - rx, cy - ry + 1, rx * 2, ry * 2));
		g.setColor(CANDIDATE);
		g.draw(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
	}
}