package com.gameplay.uiux.screen.team;

import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartner;
import com.gameplay.uiux.widget.collection.unit.UnitIconCache;
import com.gameplay.uiux.widget.collection.team.GlassPainter;
import com.gameplay.uiux.widget.font.ScreenFonts;
import com.gameplay.uiux.widget.collection.team.ScrollTrack;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

//	Collection thu nhỏ dưới ba slot: lưới icon + "Lv.x/y" + thanh cuộn, như StarPartnerCollectionScreen
public class PartnerPickerPanel {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int CELL = 84;
	private static final int GAP = 14;
	private static final int LABEL_H = 22;
	private static final int ROW_H = CELL + LABEL_H + GAP;
	private static final int PAD = 24;
	private static final int CAPTION_H = 26;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final ScrollTrack scrollTrack = new ScrollTrack();

	private List<Rectangle> cellBounds = List.of();
	private List<Integer> cellIndexes = List.of();
	private Rectangle viewport = new Rectangle();
	private double scroll;
	private double maxScroll;
	private int viewH;
	private int columns = 1;
	private int lastFocus = -1;												//	Ô chọn ở lần vẽ trước (chỉ khi nó đổi mới ép cuộn theo)

	/*------------------------------------------------------------------------------------------------------------------
	.	Getters																											*/

	//	Số cột của lần vẽ gần nhất (để phím ↑/↓ nhảy đúng một hàng)
	public int getColumns() {
		return columns;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, List<OwnedStarPartner<?>> partners, Predicate<OwnedStarPartner<?>> inTeam,
					  int focusIndex, boolean focused, int x, int y, int w, int h) {
		GlassPainter.panel(g, x, y, w, h);
		g.setFont(ScreenFonts.BODY.deriveFont(16f));
		g.setColor(new Color(190, 215, 255));
		g.drawString("Star Partner  " + partners.size(), x + PAD, y + PAD + 4);

		int viewX = x + PAD;
		int viewY = y + PAD + CAPTION_H;
		int viewW = w - PAD - ScrollTrack.WIDTH;
		viewH = Math.max(40, h - 2 * PAD - CAPTION_H);
		viewport = new Rectangle(viewX, viewY, viewW, viewH);

		columns = Math.max(1, (viewW + GAP) / (CELL + GAP));
		int rows = (partners.size() + columns - 1) / columns;
		int contentH = (rows == 0) ? 0 : rows * ROW_H - GAP + 8;
		maxScroll = Math.max(0, contentH - viewH);

		if (!partners.isEmpty() && focusIndex != lastFocus) {				//	Ô chọn vừa đổi: đưa vào vùng nhìn thấy
			int top = (Math.max(0, Math.min(focusIndex, partners.size() - 1)) / columns) * ROW_H;
			if (top < scroll) {
				scroll = top;
			} else if (top + ROW_H > scroll + viewH) {
				scroll = top + ROW_H - viewH;
			}
		}
		lastFocus = focusIndex;
		scroll = Math.max(0, Math.min(maxScroll, scroll));

		int gridW = columns * CELL + (columns - 1) * GAP;
		int left = viewX + (viewW - gridW) / 2;

		if (partners.isEmpty()) {
			GlassPainter.centered(g, ScreenFonts.BODY, "Empty", viewX + viewW / 2, viewY + viewH / 2, 22f, new Color(255, 255, 255, 170));
		}

		List<Rectangle> bounds = new ArrayList<>();
		List<Integer> indexes = new ArrayList<>();
		Shape oldClip = g.getClip();
		g.clip(viewport);
		for (int i = 0; i < partners.size(); i++) {
			int cx = left + (i % columns) * (CELL + GAP);
			int cy = (int) Math.round(viewY + 4 + (i / columns) * ROW_H - scroll);
			if (cy + CELL + LABEL_H + 8 < viewY || cy - 4 > viewY + viewH) {
				continue;
			}

			OwnedStarPartner<?> partner = partners.get(i);
			Rectangle cell = new Rectangle(cx - 4, cy - 4, CELL + 8, CELL + 8 + LABEL_H);
			paintCell(g, partner, cx, cy, inTeam.test(partner), i == focusIndex, focused, cell);
			bounds.add(cell.intersection(viewport));
			indexes.add(i);
		}
		g.setClip(oldClip);
		cellBounds = bounds;
		cellIndexes = indexes;

		scrollTrack.paint(g, x + w - ScrollTrack.WIDTH, y + 16, h - 32, viewH, contentH, scroll, maxScroll);
	}

	private void paintCell(Graphics2D g, OwnedStarPartner<?> partner, int x, int y, boolean inTeam, boolean focusedCell, boolean areaFocused, Rectangle cell) {
		if (focusedCell) {
			g.setStroke(new BasicStroke(areaFocused ? 3f : 2f));
			g.setColor(areaFocused ? Color.YELLOW : new Color(255, 255, 0, 120));
			g.draw(new RoundRectangle2D.Double(cell.x, cell.y, cell.width, cell.height, 12, 12));
			g.setStroke(new BasicStroke(1f));
		}

		Composite old = g.getComposite();
		if (inTeam) {
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
		}
		UnitIconCache.draw(g, String.valueOf(partner.getStarUnit().getStarUnitId()), x, y, CELL);
		GlassPainter.centered(g, ScreenFonts.BODY, "Lv." + partner.getLevel() + "/" + partner.getLevelCap(), x + CELL / 2, y + CELL + 16, 14f, Color.WHITE);
		g.setComposite(old);

		if (inTeam) {															//	Chấm xanh: đã nằm trong đội này
			g.setColor(new Color(110, 220, 140));
			g.fillOval(x + CELL - 14, y + 4, 10, 10);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	//	Chỉ số (0-based) của ô ở vị trí chuột, -1 nếu không trúng
	public int indexAt(int x, int y) {
		for (int i = 0; i < cellBounds.size(); i++) {
			if (cellBounds.get(i).contains(x, y)) {
				return cellIndexes.get(i);
			}
		}
		return -1;
	}

	//	Bấm vào rãnh thanh cuộn: cuộn cả một trang; true nếu trúng rãnh
	public boolean clickTrack(int x, int y) {
		int direction = scrollTrack.pageDirection(x, y);
		if (direction == 0) {
			return false;
		}
		scrollBy(direction * viewH);
		return true;
	}

	//	Về đầu danh sách (khi đổi đội)
	public void resetScroll() {
		scroll = 0;
		lastFocus = -1;
	}

	//	Lăn chuột: dương = cuộn xuống
	public void wheel(int rotation) {
		scrollBy(rotation * ROW_H / 2.0);
	}

	private void scrollBy(double delta) {
		scroll = Math.max(0, Math.min(maxScroll, scroll + delta));
	}
}
