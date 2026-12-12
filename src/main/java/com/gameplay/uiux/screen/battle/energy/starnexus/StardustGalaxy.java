package com.gameplay.uiux.screen.battle.energy.starnexus;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.unit.starnexus.StardustTuning;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.uiux.screen.battle.move.MoveTypeStyle;
import com.gameplay.uiux.screen.battle.unit.BattleUnitIcon;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class StardustGalaxy {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int RADIUS = 42;										//	Bán kính khung tròn (tới giữa viền chia 7 phần)
	private static final int ROW_GAP = 8;										//	Khe giữa hai hàng unit
	private static final int ICON = 56;											//	Cạnh icon unit (bên trái khung tròn)
	private static final int ICON_GAP = 10;										//	Khe giữa icon và khung tròn
	private static final int RING_WIDTH = 5;
	private static final int SEGMENTS = StardustTuning.STARDUST_PER_NOVA;		//	Viền chia 7 phần: mỗi phần = 1 stardust
	private static final double SEGMENT_GAP_DEGREES = 9;
	private static final double GRAY_DARKEN = 0.7;								//	Độ sáng còn lại của hàng unit đã ngã xuống
	private static final double FILL_PER_SECOND = 9;							//	Tốc độ nạp thêm (stardust / giây)
	private static final double DRAIN_PER_SECOND = 30;							//	Tốc độ tụt khi tiêu nova
	private static final long POP_NANOS = 520_000_000L;						//	Một ngôi sao mới "bật" ra trong chừng này thời gian
	private static final int HOTKEY_COUNT = 3;									//	Số hàng đầu có phím tắt (1 / 2 / 3) và được ghi số vị trí bên cạnh

	//	Vị trí 7 ngôi sao (theo tỉ lệ bán kính trong), đi thành một đường gấp khúc: sao n nối với n + 1
	private static final double[][] STARS = {
			{-0.60, 0.40}, {-0.38, -0.20}, {-0.02, 0.18}, {0.18, -0.46}, {0.50, -0.10}, {0.62, 0.40}, {0.12, 0.62}
	};

	private static final Color TRACK = new Color(70, 80, 130, 130);
	private static final Color DEFAULT_A = new Color(150, 96, 232);				//	Màu vũ trụ khi chiêu không có hệ
	private static final Color DEFAULT_B = new Color(70, 190, 255);
	private static final Color GOLD = new Color(255, 214, 120);
	private static final Color EDGE = new Color(10, 14, 40, 235);

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private static final class UnitState {
		double shown;															//	Số stardust đang hiển thị (chạy dần về giá trị thật)
		final long[] born = new long[StardustTuning.NOVA_PER_CONSTELLATION];	//	Lúc mỗi ngôi sao xuất hiện (cho hiệu ứng bật ra)
		long lastNanos;
	}

	private final Map<BattleUnit, UnitState> states = new IdentityHashMap<>();
	private List<BattleUnit> shownUnits = List.of();
	private List<Shape> circleHits = List.of();							//	Vùng bấm của từng hàng (icon + khung tròn)
	private BattleUnit selected;												//	Unit được chọn bằng chuột (null = theo chủ lượt)
	private BattleUnit selectedNow;												//	Unit đang được dùng ở lần vẽ gần nhất
	private volatile boolean animating;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public StardustGalaxy() {
		//	Không có trạng thái khởi tạo: dữ liệu lấy từ unit mỗi lần vẽ
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Accessors																										*/

	//	Unit sẽ dùng tuyệt kĩ khi bấm phím / nút phase (null nếu không có unit nào có tuyệt kĩ)
	public BattleUnit getSelectedUser() {
		return selectedNow;
	}

	public boolean isAnimating() {
		return animating;
	}

	//	Bấm vào khung tròn = chọn unit đó và chọn luôn Star Nexus ở mức năng lượng hiện tại: trả về phase (1..3), 0 nếu chưa đủ nova hoặc không trúng gì
	public int onClick(int x, int y) {
		for (int i = 0; i < circleHits.size() && i < shownUnits.size(); i++) {
			if (circleHits.get(i).contains(x, y)) {
				selected = shownUnits.get(i);
				selectedNow = selected;
				return bestPhase();
			}
		}
		return 0;
	}

	//	Chọn unit ở vị trí (hàng) thứ position tính từ 1 (phím 1 / 2 / 3): true nếu có hàng đó; sau đó getSelectedUser() trả đúng unit này
	public boolean selectPosition(int position) {
		if (position < 1 || position > HOTKEY_COUNT || position > shownUnits.size()) {
			return false;
		}

		selected = shownUnits.get(position - 1);
		selectedNow = selected;
		return true;
	}

	//	Phase cao nhất unit đang chọn dùng được với năng lượng hiện tại (0 = chưa đủ nova cho phase nào)
	public int bestPhase() {
		for (int phase = StardustTuning.PHASES; phase >= 1; phase--) {
			if (isReady(phase)) {
				return phase;
			}
		}
		return 0;
	}

	//	Phase này dùng được không (đủ nova và unit đang chọn có dữ liệu phase đó)
	public boolean isReady(int phase) {
		BattleUnit user = selectedNow;
		return user != null && user.getStarNexusMove() != null && user.getStarNexusMove().hasPhase(phase)
				&& user.getStardustTuning().canUse(phase);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	left, bottom: góc trái dưới của cả khối. allies: các unit bên mình; active: chủ lượt hiện tại (null nếu không phải lượt bên mình)
	public void paint(Graphics2D g, int left, int bottom, List<BattleUnit> allies, BattleUnit active) {
		List<BattleUnit> units = new ArrayList<>();
		for (BattleUnit unit : allies) {
			if (unit != null && unit.getStarNexusMove() != null) {
				units.add(unit);
			}
		}
		shownUnits = units;
		if (units.isEmpty()) {
			selectedNow = null;
			circleHits = List.of();
			animating = false;
			return;
		}

		if (selected != null && !units.contains(selected)) {
			selected = null;
		}
		selectedNow = (selected != null) ? selected : (active != null && units.contains(active) ? active : units.get(0));

		Object oldAa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		long now = System.nanoTime();
		int diameter = RADIUS * 2 + RING_WIDTH + 6;
		int rowHeight = Math.max(diameter, ICON);
		int top = bottom - units.size() * rowHeight - (units.size() - 1) * ROW_GAP;
		int circleX = left + ICON + ICON_GAP + diameter / 2;
		boolean busy = false;
		List<Shape> hits = new ArrayList<>();

		for (int i = 0; i < units.size(); i++) {
			BattleUnit unit = units.get(i);
			int rowTop = top + i * (rowHeight + ROW_GAP);
			int cy = rowTop + rowHeight / 2;
			UnitState state = states.computeIfAbsent(unit, u -> new UnitState());
			busy |= advance(state, unit.getStardustTuning(), now);

			MoveTypeStyle style = styleOf(unit);									//	Màu vũ trụ theo hệ của Star Nexus move hiện tại (đổi mode thì đổi chiêu, đổi màu theo)
			Color colorA = (style == null) ? DEFAULT_A : style.getTop();
			Color colorB = (style == null) ? DEFAULT_B : style.getBottom();
			boolean isSelected = (unit == selectedNow);
			boolean isActive = (unit == active);
			int rowLeft = left;
			int rowCy = cy;
			if (unit.isFainted()) {													//	Ngã xuống: cả hàng (icon + ngân hà) xám xịt
				paintGray(g, left, rowTop, ICON + ICON_GAP + diameter, rowHeight, (gg, ox, oy) -> {
					paintIcon(gg, unit, rowLeft - ox, rowCy - ICON / 2 - oy, isSelected, colorA);
					paintGalaxy(gg, state, unit.getStardustTuning(), circleX - ox, rowCy - oy, now, isSelected, isActive, colorA, colorB);
				});
			} else {
				paintIcon(g, unit, left, cy - ICON / 2, isSelected, colorA);
				paintGalaxy(g, state, unit.getStardustTuning(), circleX, cy, now, isSelected, isActive, colorA, colorB);
			}
			if (i < HOTKEY_COUNT) {
				paintPosition(g, i + 1, left, cy - ICON / 2, unit.isFainted(), isSelected);					//	Số vị trí = phím tắt dùng Star Nexus của hàng này
			}
			hits.add(new Rectangle2D.Double(left, rowTop, ICON + ICON_GAP + diameter, rowHeight));
			busy |= unit.getStardustTuning().getNova() > 0;						//	Sao lấp lánh liên tục nên cần vẽ lại đều
		}
		circleHits = hits;

		animating = busy;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAa);
	}

	//	Số vị trí (1 / 2 / 3) ở góc trên trái icon unit: bấm phím số đó là dùng Star Nexus của hàng này
	private static void paintPosition(Graphics2D g, int position, int iconX, int iconY, boolean fainted, boolean isSelected) {
		int size = 18;
		int x = iconX - size / 2 + 2;
		int y = iconY - size / 2 + 2;
		g.setColor(new Color(8, 14, 36, 225));
		g.fill(new Ellipse2D.Double(x, y, size, size));
		g.setStroke(new BasicStroke(1.6f));
		g.setColor(fainted ? new Color(150, 150, 160) : (isSelected ? new Color(255, 220, 90) : new Color(210, 220, 255)));
		g.draw(new Ellipse2D.Double(x, y, size, size));
		g.setStroke(new BasicStroke(1f));
		String text = String.valueOf(position);
		Font font = g.getFont().deriveFont(Font.BOLD, 13f);
		FontMetrics metrics = g.getFontMetrics(font);
		g.setFont(font);
		g.setColor(fainted ? new Color(170, 170, 180) : Color.WHITE);
		g.drawString(text, x + (size - metrics.stringWidth(text)) / 2, y + (size + metrics.getAscent() - metrics.getDescent()) / 2);
	}

	//	Vẽ phần việc vào ảnh nháp rồi khử màu (xám, tối hơn) trước khi đặt lên màn hình; painter nhận toạ độ gốc của ảnh nháp (ox, oy) để trừ đi
	private interface RowPainter {
		void paint(Graphics2D g, int originX, int originY);
	}

	private static void paintGray(Graphics2D g, int x, int y, int width, int height, RowPainter painter) {
		int pad = 8;
		java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width + 2 * pad, height + 2 * pad, java.awt.image.BufferedImage.TYPE_INT_ARGB);
		Graphics2D ig = image.createGraphics();
		ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		painter.paint(ig, x - pad, y - pad);
		ig.dispose();

		for (int py = 0; py < image.getHeight(); py++) {
			for (int px = 0; px < image.getWidth(); px++) {
				int argb = image.getRGB(px, py);
				int alpha = argb >>> 24;
				if (alpha == 0) {
					continue;
				}
				int gray = (int) (0.299 * ((argb >> 16) & 0xFF) + 0.587 * ((argb >> 8) & 0xFF) + 0.114 * (argb & 0xFF));
				gray = (int) (gray * GRAY_DARKEN);
				image.setRGB(px, py, (alpha << 24) | (gray << 16) | (gray << 8) | gray);
			}
		}
		g.drawImage(image, x - pad, y - pad, null);
	}

	//	Icon unit (cùng kiểu icon ở thanh hành động) có viền: vàng nếu đang được chọn
	private static MoveTypeStyle styleOf(BattleUnit unit) {
		StarNexusMove move = unit.getStarNexusMove();
		return (move == null || move.getMoveType() == null) ? null : MoveTypeStyle.of(move.getMoveType().name());
	}

	private static void paintIcon(Graphics2D g, BattleUnit unit, int x, int y, boolean isSelected, Color edge) {
		BattleUnitIcon.draw(g, unit, x, y, ICON);
		g.setStroke(new BasicStroke(isSelected ? 3f : 2f));
		g.setColor(isSelected ? new Color(255, 220, 90) : edge);
		g.drawRoundRect(x, y, ICON, ICON, 10, 10);
		g.setStroke(new BasicStroke(1f));
	}

	//	Đưa số stardust hiển thị tiến dần về số thật; ghi lại lúc mỗi ngôi sao mới xuất hiện. true nếu còn đang chạy
	private boolean advance(UnitState state, StardustTuning tuning, long now) {
		double target = tuning.getStardust();
		double dt = (state.lastNanos == 0) ? 0 : Math.min(0.1, (now - state.lastNanos) / 1e9);
		state.lastNanos = now;

		int before = (int) (state.shown / SEGMENTS);
		if (state.shown < target) {
			state.shown = Math.min(target, state.shown + FILL_PER_SECOND * dt);
		} else if (state.shown > target) {
			state.shown = Math.max(target, state.shown - DRAIN_PER_SECOND * dt);
		}
		int after = (int) (state.shown / SEGMENTS);
		for (int star = before; star < after && star < state.born.length; star++) {
			state.born[star] = now;
		}
		return state.shown != target;
	}

	private void paintGalaxy(Graphics2D g, UnitState state, StardustTuning tuning, int cx, int cy, long now, boolean isSelected, boolean isActive, Color colorA, Color colorB) {
		int inner = RADIUS - RING_WIDTH / 2 - 2;
		boolean full = state.shown >= StardustTuning.MAX_STARDUST - 1e-6;

		//	Nền thiên hà trong khung
		Shape oldClip = g.getClip();
		Ellipse2D disc = new Ellipse2D.Double(cx - inner, cy - inner, inner * 2, inner * 2);
		g.setPaint(new RadialGradientPaint(cx, cy, inner, new float[]{0f, 1f}, new Color[]{scale(mix(colorA, colorB, 0.5), 0.38), scale(colorB, 0.1)}));
		g.fill(disc);
		g.clip(disc);
		g.setPaint(new RadialGradientPaint(cx - inner * 0.35f, cy + inner * 0.25f, inner * 0.8f, new float[]{0f, 1f},
				new Color[]{alpha(colorA, 120), alpha(colorA, 0)}));
		g.fillRect(cx - inner, cy - inner, inner * 2, inner * 2);
		g.setPaint(new RadialGradientPaint(cx + inner * 0.4f, cy - inner * 0.3f, inner * 0.7f, new float[]{0f, 1f},
				new Color[]{alpha(colorB, 100), alpha(colorB, 0)}));
		g.fillRect(cx - inner, cy - inner, inner * 2, inner * 2);
		paintDust(g, cx, cy, inner, now);

		//	Chòm sao: sao n nối với sao n + 1
		int novas = Math.min(tuning.getNova(), STARS.length);
		novas = Math.min(novas, (int) (state.shown / SEGMENTS));
		double[] pop = new double[STARS.length];
		for (int i = 0; i < novas; i++) {
			pop[i] = pop(now - state.born[i]);
		}
		g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int i = 0; i + 1 < novas; i++) {
			double reach = Math.min(1, pop[i + 1]);									//	Đường nối dài dần tới sao mới
			double ax = cx + STARS[i][0] * inner;
			double ay = cy + STARS[i][1] * inner;
			double bx = cx + STARS[i + 1][0] * inner;
			double by = cy + STARS[i + 1][1] * inner;
			g.setColor(full ? new Color(255, 230, 160, 200) : new Color(200, 215, 255, 170));
			g.draw(new java.awt.geom.Line2D.Double(ax, ay, ax + (bx - ax) * reach, ay + (by - ay) * reach));
		}
		for (int i = 0; i < novas; i++) {
			double twinkle = 1 + 0.18 * Math.sin(now / 1e9 * 3.2 + i * 1.7);
			double scale = Math.max(0, pop[i]) * twinkle;
			paintSparkle(g, cx + STARS[i][0] * inner, cy + STARS[i][1] * inner, inner * 0.14 * scale, full ? GOLD : Color.WHITE, full ? GOLD : mix(colorA, Color.WHITE, 0.35));
		}
		g.setClip(oldClip);

		//	Viền ngoài chia 7 phần, nạp dần
		double ring = full ? SEGMENTS : state.shown - SEGMENTS * Math.floor(state.shown / SEGMENTS);
		double span = 360.0 / SEGMENTS;
		Color lit = full ? GOLD : null;
		for (int k = 0; k < SEGMENTS; k++) {
			double start = 90 - k * span - SEGMENT_GAP_DEGREES / 2;					//	Bắt đầu từ đỉnh, đi theo chiều kim đồng hồ
			double length = -(span - SEGMENT_GAP_DEGREES);
			g.setStroke(new BasicStroke(RING_WIDTH, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
			g.setColor(TRACK);
			g.draw(new Arc2D.Double(cx - RADIUS, cy - RADIUS, RADIUS * 2, RADIUS * 2, start, length, Arc2D.OPEN));

			double fill = Math.max(0, Math.min(1, ring - k));
			if (fill > 0) {
				g.setPaint(lit != null ? lit : mix(mix(colorA, Color.WHITE, 0.3), mix(colorB, Color.WHITE, 0.3), k / (double) (SEGMENTS - 1)));
				g.draw(new Arc2D.Double(cx - RADIUS, cy - RADIUS, RADIUS * 2, RADIUS * 2, start, length * fill, Arc2D.OPEN));
			}
		}

		//	Viền khung (đậm hơn nếu đang được chọn / đang đến lượt)
		g.setStroke(new BasicStroke(isSelected ? 3f : 2f));
		g.setColor(isSelected ? new Color(255, 255, 255, 235) : EDGE);
		g.draw(new Ellipse2D.Double(cx - RADIUS - RING_WIDTH / 2.0 - 2, cy - RADIUS - RING_WIDTH / 2.0 - 2, (RADIUS + RING_WIDTH / 2.0 + 2) * 2, (RADIUS + RING_WIDTH / 2.0 + 2) * 2));
		if (isActive) {
			g.setColor(new Color(255, 214, 120, 220));
			g.fill(new Ellipse2D.Double(cx - 3, cy - RADIUS - RING_WIDTH - 6, 6, 6));		//	Chấm vàng trên đỉnh: unit đang đến lượt
		}
		g.setStroke(new BasicStroke(1f));
	}

	//	Vài hạt bụi sao nhỏ trong nền (cố định theo vị trí, nhấp nháy nhẹ)
	private void paintDust(Graphics2D g, int cx, int cy, int inner, long now) {
		for (int i = 0; i < 14; i++) {
			double angle = i * 2.399963;												//	Góc vàng: rải đều
			double dist = inner * (0.15 + 0.8 * ((i * 37) % 100) / 100.0);
			double x = cx + Math.cos(angle) * dist;
			double y = cy + Math.sin(angle) * dist;
			double alpha = 0.35 + 0.3 * Math.sin(now / 1e9 * 1.5 + i * 2.1);
			g.setColor(new Color(255, 255, 255, (int) (255 * Math.max(0.1, alpha))));
			g.fill(new Ellipse2D.Double(x - 0.8, y - 0.8, 1.6, 1.6));
		}
	}

	//	Ngôi sao bốn cánh có quầng sáng
	private static void paintSparkle(Graphics2D g, double x, double y, double size, Color color, Color glow) {
		if (size <= 0.2) {
			return;
		}
		g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) (size * 2.4), new float[]{0f, 1f},
				new Color[]{alpha(glow, 170), alpha(glow, 0)}));
		g.fill(new Ellipse2D.Double(x - size * 2.4, y - size * 2.4, size * 4.8, size * 4.8));

		double waist = size * 0.28;
		Path2D.Double star = new Path2D.Double();
		star.moveTo(x, y - size);
		star.quadTo(x + waist, y - waist, x + size, y);
		star.quadTo(x + waist, y + waist, x, y + size);
		star.quadTo(x - waist, y + waist, x - size, y);
		star.quadTo(x - waist, y - waist, x, y - size);
		star.closePath();
		g.setPaint(color);
		g.fill(star);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Helpers																											*/

	//	0 -> 1 vọt quá một chút rồi lùi về 1
	private static double pop(long sinceBorn) {
		double t = Math.max(0, Math.min(1, sinceBorn / (double) POP_NANOS));
		double c1 = 1.70158;
		double c3 = c1 + 1;
		return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
	}

	private static Color alpha(Color c, int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}

	private static Color scale(Color c, double factor) {
		return new Color((int) (c.getRed() * factor), (int) (c.getGreen() * factor), (int) (c.getBlue() * factor));
	}

	private static Color mix(Color a, Color b, double t) {
		return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
				(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
	}

	private static void drawOutlined(Graphics2D g, String text, int x, int baseline, float size, Color fill) {
		Font font = g.getFont().deriveFont(Font.BOLD, size);
		Shape outline = font.createGlyphVector(g.getFontRenderContext(), text).getOutline(x, baseline);
		Stroke oldStroke = g.getStroke();
		g.setStroke(new BasicStroke(size * 0.28f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(8, 14, 36, 235));
		g.draw(outline);
		g.setStroke(oldStroke);
		g.setColor(fill);
		g.fill(outline);
	}
}