package com.gameplay.uiux.screen.battle.hp;

import java.awt.*;

//	Thanh HP phẳng dùng chung và là nguồn duy nhất của màu HP: xanh khi còn nhiều, vàng dưới 50%, đỏ dưới 20%
public final class HpBar {

	private HpBar() {
	}

	//	Màu HP theo tỉ lệ còn lại (BevelBar và mọi thanh khác dùng hàm này nên màu luôn khớp)
	public static Color colorOf(float ratio) {
		return ratio > 0.5f ? new Color(60, 240, 110) : ratio > 0.2f ? new Color(255, 220, 40) : new Color(255, 70, 60);
	}

	public static void paint(Graphics2D g, int x, int y, int w, int h, float ratio) {
		g.setColor(new Color(255, 255, 255, 40));
		g.fillRoundRect(x, y, w, h, h, h);
		g.setColor(colorOf(ratio));
		g.fillRoundRect(x, y, Math.round(w * ratio), h, h, h);
	}
}