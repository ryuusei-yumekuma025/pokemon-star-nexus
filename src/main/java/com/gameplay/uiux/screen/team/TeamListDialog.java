package com.gameplay.uiux.screen.team;

import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartner;
import com.gameplay.data.play.collection.teampreset.TeamPreset;
import com.gameplay.data.play.collection.teampreset.TeamPresetStorage;
import com.gameplay.uiux.widget.button.Button;
import com.gameplay.uiux.widget.collection.team.GlassPainter;
import com.gameplay.uiux.widget.font.ScreenFonts;
import com.gameplay.uiux.widget.collection.team.ScrollTrack;
import com.gameplay.uiux.widget.collection.unit.UnitIconCache;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

//	Hộp thoại "Teams": danh sách đội được giấu, chỉ hiện khi mở (cùng kiểu hộp thoại Filter của collection)
public class TeamListDialog {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int MARGIN = 60;
	private static final int ROW_H = 56;
	private static final int ROW_GAP = 8;
	private static final int MINI_ICON = 40;
	private static final int CONTROL_H = 48;

	private record Row(Rectangle bounds, int id) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final IntConsumer onSelect;										//	Nhận id (1-based) của đội được chọn
	private final Button doneButton;
	private final ScrollTrack scrollTrack = new ScrollTrack();

	private boolean open;
	private int highlight = 1;												//	id (1-based) đang tô sáng bằng bàn phím
	private double scroll;
	private double maxScroll;
	private int viewH;
	private Rectangle viewport = new Rectangle();
	private List<Row> rows = List.of();

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public TeamListDialog(IntConsumer onSelect) {
		this.onSelect = onSelect;
		this.doneButton = new Button("Done", this::close).setFont(ScreenFonts.BUTTON);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	State																											*/

	public boolean isOpen() {
		return open;
	}

	public void open(int activeId) {
		this.open = true;
		this.highlight = activeId;
		this.scroll = 0;
		this.lastHighlight = -1;
	}

	public void close() {
		this.open = false;
	}

	private int lastHighlight = -1;

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, TeamPresetStorage storage, int width, int height) {
		g.setColor(new Color(4, 8, 30, 170));
		g.fillRect(0, 0, width, height);

		int dw = Math.min(width - 2 * MARGIN, 760);
		int dh = Math.min(height - 100, 560);
		int dx = (width - dw) / 2;
		int dy = (height - dh) / 2;

		g.setColor(new Color(14, 18, 44, 240));
		g.fill(new RoundRectangle2D.Double(dx, dy, dw, dh, GlassPainter.PANEL_ARC, GlassPainter.PANEL_ARC));
		GlassPainter.panel(g, dx, dy, dw, dh);

		GlassPainter.ribbon(g, dx + (dw - 220) / 2, dy + 14, 220, 44, GlassPainter.BLUE_TOP, GlassPainter.BLUE_BOTTOM);
		GlassPainter.label(g, ScreenFonts.TITLE, "Teams", dx + dw / 2, dy + 14 + 30, 22f);

		List<TeamPreset> presets = storage.getTeamPresetList();
		int vx = dx + 28;
		int vy = dy + 72;
		int vw = dw - 28 - 14 - ScrollTrack.WIDTH;
		viewH = dh - 72 - 84;
		viewport = new Rectangle(vx, vy, vw, viewH);

		int contentH = Math.max(0, presets.size() * (ROW_H + ROW_GAP) - ROW_GAP);
		maxScroll = Math.max(0, contentH - viewH);
		if (highlight != lastHighlight) {									//	Dòng tô sáng vừa đổi: đưa vào vùng nhìn thấy
			int top = (highlight - 1) * (ROW_H + ROW_GAP);
			if (top < scroll) {
				scroll = top;
			} else if (top + ROW_H > scroll + viewH) {
				scroll = top + ROW_H - viewH;
			}
		}
		lastHighlight = highlight;
		scroll = Math.max(0, Math.min(maxScroll, scroll));

		int active = presets.indexOf(storage.getActiveTeamPreset()) + 1;
		List<Row> next = new ArrayList<>();
		Shape oldClip = g.getClip();
		g.clip(viewport);
		for (int i = 0; i < presets.size(); i++) {
			int y = (int) Math.round(vy + i * (ROW_H + ROW_GAP) - scroll);
			if (y + ROW_H < vy || y > vy + viewH) {
				continue;
			}
			Rectangle bounds = new Rectangle(vx, y, vw, ROW_H);
			paintRow(g, presets.get(i), bounds, i + 1 == active, i + 1 == highlight);
			next.add(new Row(bounds.intersection(viewport), i + 1));
		}
		g.setClip(oldClip);
		rows = next;

		scrollTrack.paint(g, dx + dw - 14 - ScrollTrack.WIDTH, vy, viewH, viewH, contentH, scroll, maxScroll);
		doneButton.setBounds(dx + dw / 2 - 85, dy + dh - 66, 170, CONTROL_H).paint(g);
	}

	private void paintRow(Graphics2D g, TeamPreset preset, Rectangle row, boolean active, boolean highlighted) {
		RoundRectangle2D shape = new RoundRectangle2D.Double(row.x, row.y, row.width, row.height, row.height, row.height);
		if (active) {
			g.setPaint(new GradientPaint(0, row.y, new Color(96, 152, 240), 0, row.y + row.height, new Color(40, 84, 190)));
		} else {
			g.setColor(new Color(255, 255, 255, 28));
		}
		g.fill(shape);
		g.setStroke(new BasicStroke(highlighted ? 3f : 1.5f));
		g.setColor(highlighted ? Color.YELLOW : new Color(255, 255, 255, active ? 200 : 90));
		g.draw(shape);
		g.setStroke(new BasicStroke(1f));

		g.setFont(ScreenFonts.BUTTON.deriveFont(18f));
		g.setColor(Color.WHITE);
		g.drawString(preset.getTeamName(), row.x + 28, row.y + (row.height + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2);

		List<OwnedStarPartner<?>> members = preset.getStarPartners();
		int iconX = row.x + row.width - 24 - members.size() * (MINI_ICON + 6) + 6;
		for (OwnedStarPartner<?> member : members) {
			UnitIconCache.draw(g, String.valueOf(member.getStarUnit().getStarUnitId()), iconX, row.y + (row.height - MINI_ICON) / 2, MINI_ICON);
			iconX += MINI_ICON + 6;
		}
		if (members.isEmpty()) {
			GlassPainter.centered(g, ScreenFonts.BODY, "Empty", row.x + row.width - 70, row.y + row.height / 2 + 5, 14f, new Color(255, 255, 255, 140));
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	//	Hộp thoại nuốt mọi cú bấm khi đang mở: bấm dòng = chọn đội rồi đóng
	public void click(int x, int y) {
		if (doneButton.click(x, y)) {
			return;
		}
		if (!viewport.contains(x, y)) {
			return;
		}
		for (Row row : rows) {
			if (row.bounds().contains(x, y)) {
				onSelect.accept(row.id());
				close();
				return;
			}
		}
	}

	public void mouseMoved(int x, int y) {
		doneButton.mouseMoved(x, y);
	}

	public void key(int keyCode, int presetCount) {
		switch (keyCode) {
			case java.awt.event.KeyEvent.VK_ESCAPE -> close();
			case java.awt.event.KeyEvent.VK_UP -> highlight = Math.max(1, highlight - 1);
			case java.awt.event.KeyEvent.VK_DOWN -> highlight = Math.min(presetCount, highlight + 1);
			case java.awt.event.KeyEvent.VK_ENTER -> {
				onSelect.accept(highlight);
				close();
			}
			default -> {
			}
		}
	}

	//	Lăn chuột: dương = cuộn xuống
	public void wheel(int rotation) {
		scroll = Math.max(0, Math.min(maxScroll, scroll + rotation * ROW_H / 2.0));
	}
}
