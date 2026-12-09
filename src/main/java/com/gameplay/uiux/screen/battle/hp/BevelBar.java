package com.gameplay.uiux.screen.battle.hp;

import java.awt.*;

//	Thanh HP chữ nhật nổi khối: rãnh lõm tối, phần máu có dải sáng phía trên và tối dần phía dưới, viền sáng ở đáy.
//	Màu lấy từ HpBar.colorOf (xanh khi còn nhiều, vàng dưới 50%, đỏ dưới 20%)
public final class BevelBar {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int ARC = 6;

	private BevelBar() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public static void paint(Graphics2D g, int x, int y, int w, int h, float ratio) {
		paint(g, x, y, w, h, ratio, HpBar.colorOf(Math.max(0f, Math.min(1f, ratio))));		//	Màu HP dùng chung với HpBar
	}

	//	Cùng kiểu nhưng tự chọn màu phần đầy (thanh Ether...)
	public static void paint(Graphics2D g, int x, int y, int w, int h, float ratio, Color base) {
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		//	Rãnh: nền đen, tối dần xuống dưới, bóng ở mép trên (lõm vào)
		g.setPaint(new GradientPaint(0, y, new Color(8, 10, 14, 240), 0, y + h, new Color(34, 40, 50, 240)));
		g.fillRoundRect(x, y, w, h, ARC, ARC);

		float clamped = Math.max(0f, Math.min(1f, ratio));
		int fillWidth = Math.round((w - 4) * clamped);
		if (fillWidth > 0) {
			Shape oldClip = g.getClip();
			g.clipRect(x + 2, y + 2, fillWidth, h - 4);

			g.setPaint(new GradientPaint(0, y + 2, brighter(base, 0.32f), 0, y + h - 2, brighter(base, 0.04f)));		//	Sáng hơn màu gốc, đậm dần xuống đáy
			g.fillRoundRect(x + 2, y + 2, w - 4, h - 4, ARC - 2, ARC - 2);

			g.setColor(new Color(255, 255, 255, 70));										//	Vệt phản chiếu nửa trên
			g.fillRect(x + 2, y + 2, w - 4, Math.max(1, (h - 4) / 3));
			g.setColor(new Color(0, 0, 0, 60));												//	Mép tối ở đáy phần máu
			g.fillRect(x + 2, y + h - 3, w - 4, 1);
			g.setClip(oldClip);
		}

		g.setColor(new Color(0, 0, 0, 200));												//	Viền ngoài tối
		g.drawRoundRect(x, y, w - 1, h - 1, ARC, ARC);
		g.setColor(new Color(255, 255, 255, 70));											//	Mép sáng ở đáy (cạnh nổi lên)
		g.drawLine(x + ARC / 2, y + h, x + w - ARC / 2, y + h);

		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Colors																											*/

	private static Color brighter(Color c, float amount) {
		return new Color(mix(c.getRed(), 255, amount), mix(c.getGreen(), 255, amount), mix(c.getBlue(), 255, amount));
	}

	private static int mix(int from, int to, float amount) {
		return Math.round(from + (to - from) * amount);
	}
}