package com.gameplay.uiux.widget.collection.team;

import java.awt.*;

//	Thanh cuộn dọc kiểu collection: rãnh + con trượt; bấm vào rãnh ngoài con trượt thì cuộn cả trang
public class ScrollTrack {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int WIDTH = 10;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private Rectangle track = new Rectangle();
	private Rectangle thumb = new Rectangle();

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, int x, int y, int h, int viewH, int contentH, double scroll, double maxScroll) {
		track = new Rectangle(x, y, WIDTH, h);
		g.setColor(new Color(255, 255, 255, 40));
		g.fillRoundRect(x, y, WIDTH, h, WIDTH, WIDTH);

		int thumbH = (contentH <= viewH) ? h : Math.max(40, (int) Math.round(h * (viewH / (double) contentH)));
		int thumbY = y;
		if (maxScroll > 0) {
			thumbY = y + (int) Math.round((scroll / maxScroll) * (h - thumbH));
		}
		thumb = new Rectangle(x, thumbY, WIDTH, thumbH);
		g.setColor(new Color(255, 255, 255, 170));
		g.fillRoundRect(x, thumbY, WIDTH, thumbH, WIDTH, WIDTH);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Hit Test																										*/

	//	-1 = bấm phía trên con trượt, +1 = phía dưới, 0 = không trúng rãnh (hoặc trúng chính con trượt)
	public int pageDirection(int x, int y) {
		if (!track.contains(x, y) || thumb.contains(x, y)) {
			return 0;
		}
		return y < thumb.y ? -1 : 1;
	}
}
