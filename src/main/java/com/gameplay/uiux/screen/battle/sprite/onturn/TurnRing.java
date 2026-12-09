package com.gameplay.uiux.screen.battle.sprite.onturn;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

//	Vòng báo đến lượt dưới chân (dưới cả bóng) của unit đang được chọn hành động: hai vệt sáng cách nhau nửa vòng, mỗi vệt dài một phần tư
//	vòng, đầu sáng nhất và mờ dần về đuôi (tổng cộng chiếm nửa hình tròn), cả cặp xoay đều như vòng loading, đầu vệt này đuổi về đuôi vệt kia.
//	Vẽ theo đồng hồ (System.nanoTime), không giữ trạng thái
public final class TurnRing {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final double SQUASH = 0.40;									//	Dẹt theo phối cảnh, cùng tỉ lệ với AimRing
	private static final double PERIOD_SECONDS = 1.5;							//	Thời gian xoay hết một vòng
	private static final double SPAN = Math.PI / 2;								//	Độ dài mỗi vệt (một phần tư vòng; hai vệt = nửa vòng)
	private static final int SEGMENTS = 48;										//	Số điểm dọc mỗi mép vệt (độ mịn của đường cong)
	private static final float TAIL_WIDTH = 1.5f;
	private static final float HEAD_WIDTH = 5f;
	private static final Color COLOR = new Color(190, 236, 255);

	private TurnRing() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(cx, cy): tâm bóng trên màn hình, rx: bán kính ngang của vòng
	public static void paint(Graphics2D g, int cx, int cy, int rx, long nowNanos) {
		double seconds = nowNanos / 1_000_000_000.0;
		double rotation = seconds * 2 * Math.PI / PERIOD_SECONDS;
		double ry = rx * SQUASH;

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		for (int comet = 0; comet < 2; comet++) {
			paintComet(g, cx, cy, rx, ry, rotation + comet * Math.PI);
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Một vệt: đầu ở góc head (chạy theo chiều kim đồng hồ), đuôi nằm sau đầu SPAN radian và mờ hẳn.
	//	Cả vệt là MỘT hình thon (đuôi mảnh, đầu to) tô một lần bằng dải màu trong suốt dần về đuôi nên liền mịn, không có mối nối
	private static void paintComet(Graphics2D g, int cx, int cy, int rx, double ry, double head) {
		double tail = head - SPAN;
		Path2D.Double path = new Path2D.Double();

		for (int i = 0; i <= SEGMENTS; i++) {										//	Cạnh ngoài: đuôi → đầu
			addEdge(path, cx, cy, rx, ry, tail + SPAN * i / SEGMENTS, widthAt((double) i / SEGMENTS) / 2, i == 0);
		}
		for (int i = SEGMENTS; i >= 0; i--) {										//	Cạnh trong: đầu → đuôi
			addEdge(path, cx, cy, rx, ry, tail + SPAN * i / SEGMENTS, -widthAt((double) i / SEGMENTS) / 2, false);
		}
		path.closePath();

		Point2D tailPoint = new Point2D.Double(cx + Math.cos(tail) * rx, cy + Math.sin(tail) * ry);
		Point2D headPoint = new Point2D.Double(cx + Math.cos(head) * rx, cy + Math.sin(head) * ry);
		Color clear = new Color(COLOR.getRed(), COLOR.getGreen(), COLOR.getBlue(), 0);
		Color mid = new Color(COLOR.getRed(), COLOR.getGreen(), COLOR.getBlue(), 90);
		g.setPaint(new LinearGradientPaint(tailPoint, headPoint, new float[] {0f, 0.55f, 1f}, new Color[] {clear, mid, COLOR}));
		g.fill(path);
	}

	private static double widthAt(double t) {
		return TAIL_WIDTH + (HEAD_WIDTH - TAIL_WIDTH) * t;
	}

	//	Thêm một điểm của mép vệt: nằm trên elip tại góc angle, lệch offset pixel theo pháp tuyến (+ ra ngoài, - vào trong)
	private static void addEdge(Path2D.Double path, int cx, int cy, int rx, double ry, double angle, double offset, boolean first) {
		double nx = Math.cos(angle) / rx;
		double ny = Math.sin(angle) / ry;
		double length = Math.hypot(nx, ny);
		double x = cx + Math.cos(angle) * rx + nx / length * offset;
		double y = cy + Math.sin(angle) * ry + ny / length * offset;
		if (first) {
			path.moveTo(x, y);
		} else {
			path.lineTo(x, y);
		}
	}
}