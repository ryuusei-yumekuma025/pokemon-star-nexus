package com.gameplay.uiux.screen.battle.sprite.animation.sleep;

import java.awt.*;

//	Các chữ "z" nổi dần lên và mờ đi phía trên đầu unit đang ngủ. Không giữ trạng thái: vị trí tính từ đồng hồ nên vẽ đâu cũng được
public final class SleepBubbles {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int COUNT = 3;
	private static final double CYCLE_SECONDS = 2.4;						//	Thời gian một chữ z bay từ đầu tới lúc tan
	private static final double RISE = 9; 									//	Độ cao bay lên (đơn vị ứng với scale 1)
	private static final double SWAY = 3;									//	Độ lắc ngang
	private static final float MIN_SIZE = 8f;
	private static final float MAX_SIZE = 15f;

	private SleepBubbles() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(x, y): điểm trên đầu unit mà chữ z bắt đầu bay lên; scale cùng tỉ lệ với sprite
	public static void paint(Graphics2D g, int x, int y, int scale) {
		double now = System.nanoTime() / 1_000_000_000.0;
		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		for (int i = 0; i < COUNT; i++) {
			double t = ((now + i * CYCLE_SECONDS / COUNT) % CYCLE_SECONDS) / CYCLE_SECONDS;		//	0 -> 1 trong một chu kỳ
			double fade = Math.min(1.0, (1.0 - t) * 2.0) * Math.min(1.0, t * 6.0);				//	Hiện nhanh, mờ dần ở nửa sau

			float size = (float) ((MIN_SIZE + (MAX_SIZE - MIN_SIZE) * t) * Math.max(1, scale) / 2.0);
			int px = x + (int) Math.round((t * RISE * 0.6 + Math.sin(t * Math.PI * 2) * SWAY) * scale / 2.0);
			int py = y - (int) Math.round(t * RISE * scale);

			g.setFont(g.getFont().deriveFont(Font.BOLD | Font.ITALIC, size));
			g.setColor(new Color(0, 20, 70, (int) Math.round(120 * fade)));
			g.drawString("z", px + 1, py + 1);
			g.setColor(new Color(235, 245, 255, (int) Math.round(255 * fade)));
			g.drawString("z", px, py);
		}

		if (oldAntialias != null) {
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, oldAntialias);
		}
	}
}