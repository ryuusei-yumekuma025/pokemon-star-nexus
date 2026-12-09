package com.gameplay.uiux.screen.starpartner.training;

import com.gameplay.data.masterdata.data.config.LevelConfig;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.play.collection.ownedstarpartner.OwnedStarPartner;
import com.gameplay.uiux.core.Screen;
import com.gameplay.uiux.screen.battle.move.MoveTypeStyle;
import com.gameplay.uiux.widget.button.Button;
import com.gameplay.uiux.widget.collection.team.GlassPainter;
import com.gameplay.uiux.widget.collection.unit.UnitIconCache;
import com.gameplay.uiux.widget.font.ScreenFonts;
import com.gameplay.uiux.widget.font.StyledText;
import com.i18n.I18n;
import com.utils.StringUtils;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

//	Màn luyện tập Star Partner: thẻ chân dung (ảnh, tên, cấp) bên trái; bên phải là cấp + thanh EXP, cấp tiến hoá Nexus (hàng ngọc) và bộ chiêu
//	(mỗi chiêu một thẻ màu theo hệ). Phong cách kính của GlassPainter, chữ cách điệu của StyledText
public class TrainingScreen implements Screen {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long TEST_EXP = 1000000000L;

	private static final int CONTENT_MAX_WIDTH = 1040;
	private static final int PORTRAIT_CARD_WIDTH = 330;
	private static final int GAP = 28;
	private static final int PADDING = 28;
	private static final int PORTRAIT_SIZE = 220;
	private static final int CHIP_HEIGHT = 46;
	private static final int MIN_CHIP_HEIGHT = 30;
	private static final int CHIP_GAP = 12;
	private static final int GEM_SIZE = 18;
	private static final int GEM_GAP = 6;

	private static final Color LABEL = new Color(176, 200, 255);						//	Nhãn mục (LEVEL, NEXUS EVOLUTION...)
	private static final Color WHITE_TOP = new Color(255, 255, 255);
	private static final Color WHITE_BOTTOM = new Color(196, 214, 255);
	private static final Color GOLD_TOP = new Color(255, 236, 150);
	private static final Color GOLD_BOTTOM = new Color(255, 168, 60);
	private static final Color OUTLINE = new Color(8, 14, 50, 230);
	private static final Color SHADOW = new Color(0, 0, 0, 110);

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Supplier<String> nameGetter;
	private final OwnedStarPartner<?> partner;
	private final Button gainExpButton;
	private final Button unlockButton;
	private final Button backButton;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	onChanged: partner vừa đổi (gọi session.save()); onBack: quay lại màn Collection
	public TrainingScreen(OwnedStarPartner<?> partner, Runnable onChanged, Runnable onBack, Supplier<String> nameGetter) {
		this.partner = partner;
		this.gainExpButton = new Button("Train  +" + String.format(Locale.ROOT, "%,d", TEST_EXP) + " EXP", () -> {
			partner.gainEXP(TEST_EXP);
			onChanged.run();
		}).setFont(ScreenFonts.BUTTON).setColors(GlassPainter.BLUE_TOP, GlassPainter.BLUE_BOTTOM);
		this.unlockButton = new Button("Unlock Level Cap", () -> {
			partner.unlockLevelCap();
			onChanged.run();
		}).setFont(ScreenFonts.BUTTON).setColors(GlassPainter.PURPLE_TOP, GlassPainter.PURPLE_BOTTOM);
		this.nameGetter = nameGetter;
		this.backButton = new Button("Back", onBack).setFont(ScreenFonts.BUTTON).setColors(GlassPainter.RED_TOP, GlassPainter.RED_BOTTOM);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public void paint(Graphics2D g, int width, int height) {
		GlassPainter.background(g, width, height);
		paintStars(g, width, height);

		int contentWidth = Math.min(CONTENT_MAX_WIDTH, width - 80);
		int left = (width - contentWidth) / 2;
		int top = 118;
		int bottomBar = height - 96;
		int cardHeight = Math.max(360, bottomBar - top - 16);

		paintHeader(g, width);
		paintPortraitCard(g, left, top, PORTRAIT_CARD_WIDTH, cardHeight);

		int rightX = left + PORTRAIT_CARD_WIDTH + GAP;
		int rightWidth = contentWidth - PORTRAIT_CARD_WIDTH - GAP;
		paintStatsPanel(g, rightX, top, rightWidth, cardHeight);

		int buttonHeight = 52;
		int buttonY = height - 80;
		backButton.setBounds(left, buttonY, 160, buttonHeight).paint(g);
		int unlockWidth = 240;
		int gainWidth = 340;
		unlockButton.setBounds(left + contentWidth - unlockWidth, buttonY, unlockWidth, buttonHeight).paint(g);
		gainExpButton.setBounds(left + contentWidth - unlockWidth - 16 - gainWidth, buttonY, gainWidth, buttonHeight).paint(g);
	}

	//	Vài ngôi sao nền (vị trí cố định theo kích thước màn hình, nhấp nháy chậm)
	private void paintStars(Graphics2D g, int width, int height) {
		double time = System.nanoTime() / 1e9;
		for (int i = 0; i < 46; i++) {
			double fx = (i * 0.6180339887) % 1.0;
			double fy = (i * 0.3819660113 + 0.17) % 1.0;
			double twinkle = 0.5 + 0.5 * Math.sin(time * (0.8 + (i % 5) * 0.3) + i);
			int size = 1 + (i % 3 == 0 ? 1 : 0);
			g.setColor(new Color(210, 225, 255, (int) (50 + 120 * twinkle)));
			g.fillOval((int) (fx * width), (int) (fy * height), size, size);
		}
	}

	private void paintHeader(Graphics2D g, int width) {
		int ribbonWidth = 560;
		int ribbonHeight = 58;
		int x = (width - ribbonWidth) / 2;
		GlassPainter.ribbon(g, x, 34, ribbonWidth, ribbonHeight, GlassPainter.PURPLE_TOP, GlassPainter.PURPLE_BOTTOM);
		StyledText.drawCentered(g, ScreenFonts.TITLE, "STAR PARTNER TRAINING", width / 2, 34 + 40, 28f, 3f,
				WHITE_TOP, WHITE_BOTTOM, new Color(60, 30, 130, 230), SHADOW);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Portrait card																									*/

	private void paintPortraitCard(Graphics2D g, int x, int y, int w, int h) {
		GlassPainter.panel(g, x, y, w, h);

		int centerX = x + w / 2;
		int portraitY = y + 34;

		double pulse = 0.5 + 0.5 * Math.sin(System.nanoTime() / 1e9 * 1.6);
		int glow = (int) (PORTRAIT_SIZE * (0.78 + 0.06 * pulse));
		g.setPaint(new RadialGradientPaint(centerX, portraitY + PORTRAIT_SIZE / 2f, glow,
				new float[]{0f, 1f}, new Color[]{new Color(120, 170, 255, (int) (110 + 40 * pulse)), new Color(120, 170, 255, 0)}));
		g.fill(new Ellipse2D.Double(centerX - glow, portraitY + PORTRAIT_SIZE / 2.0 - glow, glow * 2, glow * 2));

		String id = partner.getStarUnit().getStarUnitId();
		UnitIconCache.draw(g, id, centerX - PORTRAIT_SIZE / 2, portraitY, PORTRAIT_SIZE);

		paintLevelBadge(g, centerX + PORTRAIT_SIZE / 2 - 8, portraitY + 8);

		String label = String.valueOf(I18n.get("star_partner." + StringUtils.lowerSnakeCase(id), nameGetter.get()));
		int ribbonY = portraitY + PORTRAIT_SIZE + 26;
		GlassPainter.ribbon(g, x + 22, ribbonY, w - 44, 50, GlassPainter.BLUE_TOP, GlassPainter.BLUE_BOTTOM);
		fitTitle(g, label, centerX, ribbonY + 35, 28f, w - 44 - 56);

		StyledText.drawCentered(g, ScreenFonts.BODY, "NEXUS RANK " + partner.getNexusEvolutionRank(), centerX, ribbonY + 50 + 36, 14f, 2f,
				LABEL, LABEL, null, null);
	}

	//	Huy hiệu cấp tròn vàng ở góc ảnh: "LV" nhỏ trên, số cấp lớn dưới
	private void paintLevelBadge(Graphics2D g, int cx, int cy) {
		int r = 34;
		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(0, 0, 0, 90));
		g.fill(new Ellipse2D.Double(cx - r + 2, cy - r + 4, r * 2, r * 2));
		g.setPaint(new GradientPaint(0, cy - r, GOLD_TOP, 0, cy + r, GOLD_BOTTOM));
		g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
		g.setStroke(new BasicStroke(2.4f));
		g.setColor(new Color(255, 255, 255, 230));
		g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
		g.setStroke(new BasicStroke(1f));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);

		Color ink = new Color(110, 52, 10);
		StyledText.drawCentered(g, ScreenFonts.BODY, "LV", cx, cy - 8, 13f, 2f, ink, ink, null, null);
		String level = String.valueOf(partner.getLevel());
		StyledText.drawCentered(g, ScreenFonts.TITLE, level, cx, cy + 22, level.length() > 2 ? 22f : 28f, 0f,
				Color.WHITE, new Color(255, 245, 220), new Color(130, 62, 8), null);
	}

	//	Tên partner: thu nhỏ chữ cho vừa maxWidth
	private void fitTitle(Graphics2D g, String text, int centerX, int baseline, float size, int maxWidth) {
		float fitted = size;
		while (fitted > 12f && StyledText.width(g, ScreenFonts.TITLE, text, fitted, 1.5f) > maxWidth) {
			fitted -= 1f;
		}
		StyledText.drawCentered(g, ScreenFonts.TITLE, text, centerX, baseline, fitted, 1.5f, WHITE_TOP, WHITE_BOTTOM,
				new Color(20, 50, 130, 230), SHADOW);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Stats panel																										*/

	private void paintStatsPanel(Graphics2D g, int x, int y, int w, int h) {
		GlassPainter.panel(g, x, y, w, h);
		int left = x + PADDING;
		int right = x + w - PADDING;
		int inner = right - left;
		int cursor = y + PADDING + 14;

		//	Level + EXP
		sectionLabel(g, "LEVEL", left, cursor);
		String level = partner.getLevel() + " / " + partner.getLevelCap();
		StyledText.drawRight(g, ScreenFonts.TITLE, level, right, cursor + 4, 34f, 1.5f, WHITE_TOP, WHITE_BOTTOM, OUTLINE, SHADOW);

		//	getEXPToNextLevel() là EXP cần cho cấp hiện tại (0 nếu đã chạm giới hạn): đầy rồi thì hiện đầy
		long need = partner.getEXPToNextLevel();
		boolean capped = need <= 0;
		float ratio = capped ? 1f : Math.min(1f, partner.getCurrentEXP() / (float) need);
		cursor += 22;
		ExpBar.paint(g, left, cursor, inner, 20, ratio, capped);

		cursor += 20 + 26;
		if (capped) {
			StyledText.drawRight(g, ScreenFonts.BODY, "LEVEL CAP REACHED", right, cursor, 16f, 2f, GOLD_TOP, GOLD_BOTTOM, OUTLINE, null);
		} else {
			String exp = String.format(Locale.ROOT, "%,d / %,d EXP", partner.getCurrentEXP(), need);
			StyledText.drawRight(g, ScreenFonts.BODY, exp, right, cursor, 16f, 1f, WHITE_TOP, WHITE_BOTTOM, null, null);
			StyledText.draw(g, ScreenFonts.BODY, Math.round(ratio * 100) + "%", left, cursor, 16f, 1f, LABEL, LABEL, null, null);
		}

		cursor += 22;
		divider(g, left, right, cursor);

		//	Nexus Evolution: nhãn + số cấp ở trên, các viên ngọc dàn nhiều hàng bên dưới (cấp tối đa lớn nên tự xuống hàng)
		cursor += 38;
		sectionLabel(g, "NEXUS EVOLUTION", left, cursor);
		int rank = partner.getNexusEvolutionRank();
		int max = LevelConfig.MAX_EVOLUTION_RANK;
		StyledText.drawRight(g, ScreenFonts.TITLE, rank + " / " + max, right, cursor + 2, 26f, 1f,
				rank >= max ? GOLD_TOP : WHITE_TOP, rank >= max ? GOLD_BOTTOM : WHITE_BOTTOM, OUTLINE, SHADOW);
		cursor += 16;
		int gemsHeight = RankGems.paint(g, left, cursor, rank, max, GEM_SIZE, GEM_GAP, inner);

		cursor += gemsHeight + 16;
		divider(g, left, right, cursor);

		//	Move set
		cursor += 36;
		sectionLabel(g, "MOVE SET", left, cursor);
		cursor += 18;
		paintMoves(g, partner.getMoveset(), left, cursor, inner, y + h - PADDING);
	}

	private void sectionLabel(Graphics2D g, String text, int x, int baseline) {
		StyledText.draw(g, ScreenFonts.BODY, text, x, baseline, 17f, 3f, LABEL, new Color(138, 164, 235), null, null);
	}

	private void divider(Graphics2D g, int left, int right, int y) {
		g.setPaint(new LinearGradientPaint(left, 0, right, 0, new float[]{0f, 0.5f, 1f},
				new Color[]{new Color(160, 200, 255, 0), new Color(160, 200, 255, 90), new Color(160, 200, 255, 0)}));
		g.fillRect(left, y, right - left, 1);
	}

	//	Thẻ chiêu xếp hai cột. Không đủ chỗ cho cỡ thẻ chuẩn thì thu thấp thẻ lại (tối thiểu MIN_CHIP_HEIGHT) để chiêu nào cũng hiện, không bỏ chiêu nào
	private void paintMoves(Graphics2D g, List<Move> moves, int left, int top, int width, int limitY) {
		int columns = 2;
		int rows = Math.max(1, (moves.size() + columns - 1) / columns);
		int fitted = (limitY - top - (rows - 1) * CHIP_GAP) / rows;
		int chipHeight = Math.max(MIN_CHIP_HEIGHT, Math.min(CHIP_HEIGHT, fitted));
		int chipWidth = (width - CHIP_GAP) / columns;
		for (int i = 0; i < moves.size(); i++) {
			int cx = left + (i % columns) * (chipWidth + CHIP_GAP);
			int cy = top + (i / columns) * (chipHeight + CHIP_GAP);
			paintChip(g, moves.get(i), cx, cy, chipWidth, chipHeight);
		}
	}

	//	Một thẻ chiêu: nền gradient theo màu hệ, tên chiêu bên trái, tên hệ bên phải
	private void paintChip(Graphics2D g, Move move, int x, int y, int w, int chipHeight) {
		String typeName = (move.getMoveType() == null) ? null : move.getMoveType().name();
		MoveTypeStyle style = MoveTypeStyle.of(typeName);
		Color top = (style == null) ? new Color(120, 130, 170) : style.getTop();
		Color bottom = (style == null) ? new Color(70, 78, 120) : style.getBottom();
		Color edge = (style == null) ? new Color(190, 200, 235) : style.getOutline();

		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		RoundRectangle2D chip = new RoundRectangle2D.Double(x, y, w, chipHeight, 16, 16);
		g.setColor(new Color(0, 0, 0, 60));
		g.fill(new RoundRectangle2D.Double(x, y + 3, w, chipHeight, 16, 16));
		g.setPaint(new GradientPaint(0, y, withAlpha(top, 235), 0, y + chipHeight, withAlpha(bottom, 235)));
		g.fill(chip);
		g.setPaint(new GradientPaint(0, y, new Color(255, 255, 255, 90), 0, y + chipHeight * 0.5f, new Color(255, 255, 255, 0)));
		g.fill(new RoundRectangle2D.Double(x + 2, y + 2, w - 4, chipHeight / 2.0, 14, 14));
		g.setStroke(new BasicStroke(1.6f));
		g.setColor(withAlpha(edge, 200));
		g.draw(chip);
		g.setStroke(new BasicStroke(1f));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);

		String type = (typeName == null) ? "" : titleCase(typeName);
		int typeWidth = StyledText.width(g, ScreenFonts.BODY, type, 13f, 1.5f);
		StyledText.drawRight(g, ScreenFonts.BODY, type, x + w - 16, y + chipHeight / 2 + 6, 13f, 1.5f, new Color(255, 255, 255, 215), new Color(255, 255, 255, 215), null, null);

		String name = titleCase(move.getMoveCode());
		float size = 18f;
		int maxName = w - 32 - typeWidth - 12;
		while (size > 11f && StyledText.width(g, ScreenFonts.MOVE, name, size, 0.5f) > maxName) {
			size -= 1f;
		}
		StyledText.draw(g, ScreenFonts.MOVE, name, x + 16, y + chipHeight / 2 + 7, size, 0.5f, Color.WHITE, new Color(236, 242, 255), new Color(20, 24, 60, 190), SHADOW);
	}

	//	THUNDER_BOLT -> "Thunder Bolt"
	private static String titleCase(String code) {
		if (code == null || code.isBlank()) {
			return "";
		}

		StringBuilder builder = new StringBuilder();
		for (String word : code.toLowerCase(Locale.ROOT).split("[_\\s]+")) {
			if (word.isEmpty()) {
				continue;
			}
			if (builder.length() > 0) {
				builder.append(' ');
			}
			builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return builder.toString();
	}

	private static Color withAlpha(Color c, int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	@Override
	public void onMouseMove(int x, int y) {
		gainExpButton.mouseMoved(x, y);
		unlockButton.mouseMoved(x, y);
		backButton.mouseMoved(x, y);
	}

	@Override
	public void onClick(int x, int y) {
		if (gainExpButton.click(x, y) || unlockButton.click(x, y)) {
			return;
		}
		backButton.click(x, y);
	}
}