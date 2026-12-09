package com.gameplay.uiux.screen.team;

import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartner;
import com.gameplay.data.play.collection.teampreset.TeamPreset;
import com.gameplay.uiux.widget.collection.unit.UnitIconCache;
import com.gameplay.uiux.widget.collection.team.GlassPainter;
import com.gameplay.uiux.widget.font.ScreenFonts;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

//	Ba ô đội hình của đội đang chọn (nằm trong khung kính phía trên)
public class TeamSlotsPanel {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int SLOT_COUNT = 3;
	public static final int SLOT_WIDTH = 170;
	public static final int SLOT_HEIGHT = 172;
	private static final int SLOT_GAP = 24;
	private static final int ICON_SIZE = 110;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private List<Rectangle> slotBounds = List.of();

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	centerX: giữa vùng vẽ; selectedSlot: 1..3; focused: vùng này đang nhận phím
	public void paint(Graphics2D g, TeamPreset preset, int selectedSlot, boolean focused, int centerX, int y) {
		int total = SLOT_COUNT * SLOT_WIDTH + (SLOT_COUNT - 1) * SLOT_GAP;
		int left = centerX - total / 2;
		List<Rectangle> bounds = new ArrayList<>();

		for (int slot = 1; slot <= SLOT_COUNT; slot++) {
			Rectangle card = new Rectangle(left + (slot - 1) * (SLOT_WIDTH + SLOT_GAP), y, SLOT_WIDTH, SLOT_HEIGHT);
			bounds.add(card);
			paintCard(g, card, slot, preset.getStarPartner(slot), slot == selectedSlot, focused);
		}
		slotBounds = bounds;
	}

	private void paintCard(Graphics2D g, Rectangle card, int slot, OwnedStarPartner<?> partner, boolean selected, boolean focused) {
		RoundRectangle2D shape = new RoundRectangle2D.Double(card.x, card.y, card.width, card.height, 16, 16);
		g.setColor(new Color(255, 255, 255, 26));
		g.fill(shape);

		g.setStroke(new BasicStroke(selected ? 3f : 1.5f));
		g.setColor(selected ? (focused ? Color.YELLOW : new Color(255, 255, 0, 130)) : new Color(255, 255, 255, 70));
		g.draw(shape);
		g.setStroke(new BasicStroke(1f));

		GlassPainter.centered(g, ScreenFonts.BODY, String.valueOf(slot), card.x + 16, card.y + 22, 14f, new Color(255, 255, 255, 170));

		int centerX = card.x + card.width / 2;
		if (partner == null) {
			GlassPainter.centered(g, ScreenFonts.BODY, "Empty", centerX, card.y + card.height / 2 + 6, 18f, new Color(255, 255, 255, 110));
			return;
		}

		UnitIconCache.draw(g, String.valueOf(partner.getStarUnit().getStarUnitId()), centerX - ICON_SIZE / 2, card.y + 14, ICON_SIZE);
		GlassPainter.centered(g, ScreenFonts.BODY, "Lv." + partner.getLevel() + "/" + partner.getLevelCap(), centerX, card.y + ICON_SIZE + 38, 15f, Color.WHITE);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Hit Test																										*/

	//	Slot (1..3) ở vị trí chuột, 0 nếu không trúng
	public int slotAt(int x, int y) {
		for (int i = 0; i < slotBounds.size(); i++) {
			if (slotBounds.get(i).contains(x, y)) {
				return i + 1;
			}
		}
		return 0;
	}
}
