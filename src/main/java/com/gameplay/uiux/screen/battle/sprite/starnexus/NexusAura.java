package com.gameplay.uiux.screen.battle.sprite.starnexus;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

//	Unit đã chọn Star Nexus và đang chờ dùng: trụ năng lượng nhiều màu bao quanh thân (mặt liền hoà gradient nhiều màu, thấp hơn thân) cùng bụi sao bốc lên quanh trụ.
//	Vẽ theo đồng hồ (System.nanoTime), không giữ trạng thái.
//	Thứ tự vẽ trong BattleSprites: paintAura(back = true) -> paintDust(back = true) -> sprite -> paintAura(back = false) -> paintDust(back = false), để bụi sao đi ra phía sau và phía trước sprite
public final class NexusAura {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final double SQUASH = 0.40;									//	Cùng tỉ lệ dẹt với TurnRing / AimRing
	private static final double FLOW_SECONDS = 3.0;								//	Dải màu chảy hết một vòng
	private static final double COLUMN_RATIO = 0.65;							//	Chiều cao trụ so với thân (thấp hơn thân)
	private static final double SPIN_SECONDS = 6.0;
	private static final int STRIPS = 120;										//	Số dải mảnh quanh trụ (nhiều để mịn, đừng đặt số lẻ)
	private static final double HUE_CYCLES = 2.0;								//	Dải màu bảy sắc lặp lại mấy vòng quanh trụ (càng nhiều càng nhiều màu)
	private static final double HUE_RISE = 0.18;								//	Lên tới đỉnh trụ màu trôi bao nhiêu vòng màu
	private static final int STRIP_ALPHA = 70;									//	Độ đậm mỗi dải (hai lớp chồng nhau)
	private static final int DUST_COUNT = 60;
	private static final double DUST_MIN_SECONDS = 1.6;						//	Một hạt bụi bay hết chiều cao mất chừng này tới + DUST_SPREAD_SECONDS
	private static final double DUST_SPREAD_SECONDS = 1.2;
	private static final double ORBIT_SECONDS = 3.2;							//	Một vòng quay quanh aura
	private static final double GOLDEN = 0.6180339887;

	private NexusAura() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(cx, cy): tâm bóng trên màn hình, rx: bán kính ngang, rise: chiều cao thân (pixel màn hình).
	//	Trụ năng lượng bao quanh thân (như Sync Move trong Pokémon Masters EX): mặt trụ liền, màu hoà gradient vào nhau, mờ dần ở đỉnh.
	//	Trụ chỉ cao COLUMN_RATIO so với thân. back = true vẽ nửa trụ phía sau thân (vẽ trước sprite), false vẽ nửa phía trước (vẽ sau sprite)
	public static void paintAura(Graphics2D g, int cx, int cy, int rx, int rise, long nowNanos, boolean back) {
		double seconds = nowNanos / 1_000_000_000.0;
		double ry = rx * SQUASH;
		double height = rise * COLUMN_RATIO;
		double spin = seconds * 2 * Math.PI / SPIN_SECONDS;

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		if (back) {
			g.setPaint(new RadialGradientPaint(cx, cy, rx * 1.15f, new float[]{0f, 1f},			//	Mặt đất sáng lên dưới trụ
					new Color[]{new Color(255, 255, 255, 110), new Color(255, 255, 255, 0)}));
			g.fill(new Ellipse2D.Double(cx - rx * 1.15, cy - ry * 1.15, rx * 2.3, ry * 2.3));
		}

		double step = 2 * Math.PI / STRIPS;
		for (int k = 0; k < STRIPS; k++) {														//	Trụ là một mặt liền: các dải mảnh phủ chồng đúng 2 lần nên không thấy mép, màu hoà dần từ dải này sang dải kế
			double a0 = spin + step * k;
			double a1 = a0 + step * 2;
			if ((Math.sin(a0 + step) < 0) != back) {
				continue;
			}
			double flicker = 0.9 + 0.1 * Math.sin(seconds * 3.5 + k * 0.35);					//	Đỉnh trụ gợn nhẹ
			double top = height * flicker;
			float hue = (float) (((double) k / STRIPS * HUE_CYCLES + seconds / FLOW_SECONDS) % 1.0);
			Color low = Color.getHSBColor(hue, 0.6f, 1f);
			Color mid = Color.getHSBColor((float) ((hue + HUE_RISE * 0.5) % 1.0), 0.55f, 1f);		//	Lên cao màu trôi sang tông kế: hoà gradient theo cả chiều đứng
			Color high = Color.getHSBColor((float) ((hue + HUE_RISE) % 1.0), 0.45f, 1f);
			int alpha = (int) (STRIP_ALPHA * (0.7 + 0.3 * Math.abs(Math.sin(a0 + step))));		//	Giữa mặt trước đậm hơn hai bên rìa

			Path2D.Double strip = new Path2D.Double();
			strip.moveTo(cx + Math.cos(a0) * rx, cy + Math.sin(a0) * ry);
			strip.lineTo(cx + Math.cos(a1) * rx, cy + Math.sin(a1) * ry);
			strip.lineTo(cx + Math.cos(a1) * rx, cy + Math.sin(a1) * ry - top);
			strip.lineTo(cx + Math.cos(a0) * rx, cy + Math.sin(a0) * ry - top);
			strip.closePath();
			g.setPaint(new LinearGradientPaint(0, (float) cy, 0, (float) (cy - top), new float[]{0f, 0.5f, 1f},
					new Color[]{new Color(low.getRed(), low.getGreen(), low.getBlue(), alpha),
							new Color(mid.getRed(), mid.getGreen(), mid.getBlue(), alpha * 2 / 3),
							new Color(high.getRed(), high.getGreen(), high.getBlue(), 0)}));
			g.fill(strip);
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Vô số bụi sao quanh thân (cx, cy, rx, rise như paintAura): bốc lên từ chân thành hào quang, xoay chậm quanh thân, càng lên cao càng hẹp và tan dần.
	//	back = true chỉ vẽ các hạt phía sau thân (vẽ trước sprite), false chỉ vẽ các hạt phía trước (vẽ sau sprite)
	public static void paintDust(Graphics2D g, int cx, int cy, int rx, int rise, long nowNanos, boolean back) {
		double seconds = nowNanos / 1_000_000_000.0;
		double ry = rx * SQUASH;

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		for (int i = 0; i < DUST_COUNT; i++) {
			double period = DUST_MIN_SECONDS + DUST_SPREAD_SECONDS * fract(i * GOLDEN * 3.7);
			double life = (seconds / period + fract(i * GOLDEN)) % 1.0;							//	0 = vừa nhú dưới chân, 1 = tan hết trên đầu
			double angle = 2 * Math.PI * fract(i * GOLDEN * 5.3) + seconds * 2 * Math.PI / ORBIT_SECONDS * (0.6 + 0.8 * fract(i * GOLDEN * 1.3));
			double orbit = (0.7 + 0.5 * fract(i * GOLDEN * 2.9)) * (1 - 0.3 * life);			//	Ôm sát thân, hơi thu hẹp khi lên cao

			double depth = Math.sin(angle);														//	> 0: phía trước thân, < 0: phía sau
			if ((depth < 0) != back) {
				continue;
			}

			double x = cx + Math.cos(angle) * rx * orbit + Math.sin(seconds * 3 + i) * 2;
			double y = cy + depth * ry * orbit - life * rise * COLUMN_RATIO * 1.35;
			double fade = Math.sin(Math.PI * Math.min(1, life * 1.1)) ;							//	Hiện dần rồi tan dần
			double size = (1.2 + 2.2 * fract(i * GOLDEN * 1.7)) * (0.8 + 0.2 * depth) * (1 - 0.5 * life);
			double twinkle = 0.65 + 0.35 * Math.sin(seconds * 9 + i * 2.3);
			Color c = Color.getHSBColor((float) ((fract(i * GOLDEN * 0.37) + seconds / FLOW_SECONDS) % 1.0), 0.4f, 1f);

			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (90 * fade * twinkle)));
			g.fill(new Ellipse2D.Double(x - size * 1.9, y - size * 1.9, size * 3.8, size * 3.8));	//	Quầng
			g.setColor(new Color(255, 255, 255, (int) (245 * fade * twinkle)));
			if (size > 2.3) {
				sparkle(g, x, y, size * 1.6);
			} else {
				g.fill(new Ellipse2D.Double(x - size / 2, y - size / 2, size, size));
			}
		}

		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Helpers																											*/

	private static void sparkle(Graphics2D g, double x, double y, double size) {
		double waist = size * 0.22;
		Path2D.Double star = new Path2D.Double();
		star.moveTo(x, y - size);
		star.quadTo(x + waist, y - waist, x + size, y);
		star.quadTo(x + waist, y + waist, x, y + size);
		star.quadTo(x - waist, y + waist, x - size, y);
		star.quadTo(x - waist, y - waist, x, y - size);
		star.closePath();
		g.fill(star);
	}

	private static double fract(double v) {
		return v - Math.floor(v);
	}
}