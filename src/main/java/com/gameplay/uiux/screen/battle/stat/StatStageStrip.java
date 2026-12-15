package com.gameplay.uiux.screen.battle.stat;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.attribute.stat.StatType;
import com.gameplay.uiux.widget.image.ImageAssets;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

//	Dãy icon chỉ số đang bị đổi bậc, vẽ dưới thanh HP của unit. Chỉ hiện chỉ số có bậc khác 0.
//	Khi bậc đổi: icon phóng to rồi thu nhỏ về cỡ thường, xong số bậc (+2, -1...) mới hiện dưới icon.
//	Tự đọc bậc từ StatStageTracker mỗi lần vẽ nên không phụ thuộc engine bắn event nào
public class StatStageStrip {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final String ICON_FOLDER = "ui/stat/icon/";				//	Trong assets/, tên file = tên chỉ số viết thường: attack.png, special_attack.png...
	private static final int ICON_SIZE = 20;
	private static final int SLOT_WIDTH = 28;
	private static final int NUMBER_GAP = 11;								//	Từ đáy icon tới chân chữ số
	public static final int HEIGHT = ICON_SIZE + NUMBER_GAP + 4;

	private static final long GROW_MILLIS = 220;							//	Phóng to
	private static final long SHRINK_MILLIS = 180;							//	Thu nhỏ về cỡ thường
	private static final long NUMBER_FADE_MILLIS = 160;					//	Số hiện dần sau khi icon đã yên
	private static final float PEAK_SCALE = 1.45f;

	private static final Color POSITIVE = new Color(0x8DF5A8);
	private static final Color NEGATIVE = new Color(0xFF8A8A);
	private static final Color OUTLINE = new Color(20, 24, 40, 230);

	private static final StatType[] ORDER = {
			StatType.ATTACK, StatType.DEFENSE, StatType.SPECIAL_ATTACK, StatType.SPECIAL_DEFENSE,
			StatType.SPEED, StatType.ACCURACY, StatType.EVASIVENESS
	};

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Map<BattleUnit, Map<StatType, Slot>> slots = new IdentityHashMap<>();
	private StatChangeListener changeListener;								//	null = không báo ra ngoài
	private boolean animating;

	//	Báo khi bậc chỉ số của một unit vừa đổi (gộp mọi chỉ số đổi cùng lần vẽ): stages > 0 là tổng bậc tăng, < 0 là tổng bậc giảm
	public interface StatChangeListener {
		void onChange(BattleUnit unit, int stages);
	}

	private static final class Slot {
		private int stage;													//	Bậc đang hiển thị
		private long changedAt = Long.MIN_VALUE;							//	Lúc bậc đổi gần nhất (nano), để chạy hiệu ứng
	}

	public void setChangeListener(StatChangeListener listener) {
		this.changeListener = listener;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Frame																											*/

	//	Gọi một lần ở đầu mỗi lần vẽ
	public void tick() {
		animating = false;
	}

	//	Còn icon nào đang phóng to / thu nhỏ / hiện số dở không (để màn hình biết cần vẽ tiếp)
	public boolean isAnimating() {
		return animating;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	x, y: góc trên trái của dãy (thường là ngay dưới UnitPanel)
	public void paint(Graphics2D g, BattleUnit unit, int x, int y) {
		if (unit.isFainted()) {
			return;
		}

		Map<StatType, Slot> unitSlots = slots.computeIfAbsent(unit, u -> new EnumMap<>(StatType.class));
		long now = System.nanoTime();
		int column = 0;
		int raised = 0;
		int lowered = 0;

		for (StatType stat : ORDER) {
			int stage = unit.getPartnerPokemon().getStatTracker().getStatStageTracker().getStatStage(stat);
			Slot slot = unitSlots.computeIfAbsent(stat, s -> new Slot());

			if (stage != slot.stage) {
				if (stage > slot.stage) {
					raised += stage - slot.stage;
				} else {
					lowered += slot.stage - stage;
				}
				slot.stage = stage;
				slot.changedAt = now;
			}
			if (stage == 0) {
				continue;
			}

			long elapsed = (slot.changedAt == Long.MIN_VALUE) ? Long.MAX_VALUE : (now - slot.changedAt) / 1_000_000L;
			paintSlot(g, stat, stage, elapsed, x + column * SLOT_WIDTH + SLOT_WIDTH / 2, y);
			column++;
		}

		if (changeListener != null) {
			if (raised > 0) {
				changeListener.onChange(unit, raised);
			}
			if (lowered > 0) {
				changeListener.onChange(unit, -lowered);
			}
		}
	}

	private void paintSlot(Graphics2D g, StatType stat, int stage, long elapsedMillis, int centerX, int top) {
		long popMillis = GROW_MILLIS + SHRINK_MILLIS;
		float scale = scaleAt(elapsedMillis);
		float numberAlpha = (elapsedMillis <= popMillis) ? 0f : Math.min(1f, (elapsedMillis - popMillis) / (float) NUMBER_FADE_MILLIS);
		if (elapsedMillis < popMillis + NUMBER_FADE_MILLIS) {
			animating = true;
		}

		int centerY = top + ICON_SIZE / 2;
		Graphics2D ig = (Graphics2D) g.create();
		try {
			ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			ig.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			ig.translate(centerX, centerY);									//	Phóng quanh tâm icon để icon không trượt khi lớn lên
			ig.scale(scale, scale);
			paintIcon(ig, stat, stage);
		} finally {
			ig.dispose();
		}

		if (numberAlpha > 0f) {
			String text = (stage > 0 ? "+" : "") + stage;
			drawOutlined(g, text, centerX, top + ICON_SIZE + NUMBER_GAP, stage > 0 ? POSITIVE : NEGATIVE, numberAlpha);
		}
	}

	//	Phóng to nhanh tới PEAK_SCALE (chậm dần), rồi thu về 1. Chưa từng đổi (elapsed rất lớn): đúng 1
	private static float scaleAt(long elapsedMillis) {
		if (elapsedMillis >= GROW_MILLIS + SHRINK_MILLIS) {
			return 1f;
		}
		if (elapsedMillis < GROW_MILLIS) {
			float t = elapsedMillis / (float) GROW_MILLIS;
			float eased = 1f - (1f - t) * (1f - t);
			return 0.3f + (PEAK_SCALE - 0.3f) * eased;
		}
		float t = (elapsedMillis - GROW_MILLIS) / (float) SHRINK_MILLIS;
		float eased = t * t * (3f - 2f * t);
		return PEAK_SCALE + (1f - PEAK_SCALE) * eased;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Icon																											*/

	//	Vẽ quanh gốc toạ độ (0, 0) = tâm icon. Có file ảnh thì dùng, không thì vẽ huy hiệu chữ thay
	private static void paintIcon(Graphics2D g, StatType stat, int stage) {
		Optional<BufferedImage> image = ImageAssets.load(ICON_FOLDER + stat.name().toLowerCase() + ".png");
		if (image.isPresent()) {
			g.drawImage(image.get(), -ICON_SIZE / 2, -ICON_SIZE / 2, ICON_SIZE, ICON_SIZE, null);
			return;
		}

		Color base = stage > 0 ? new Color(0x3E9E62) : new Color(0xB84848);
		g.setColor(base);
		g.fillRoundRect(-ICON_SIZE / 2, -ICON_SIZE / 2, ICON_SIZE, ICON_SIZE, 8, 8);
		g.setColor(new Color(255, 255, 255, 200));
		g.setStroke(new BasicStroke(1.5f));
		g.drawRoundRect(-ICON_SIZE / 2, -ICON_SIZE / 2, ICON_SIZE, ICON_SIZE, 8, 8);

		g.setFont(g.getFont().deriveFont(Font.BOLD, 9f));
		FontMetrics fm = g.getFontMetrics();
		String label = shortName(stat);
		g.setColor(Color.WHITE);
		g.drawString(label, -fm.stringWidth(label) / 2, fm.getAscent() / 2 - 1);
	}

	private static String shortName(StatType stat) {
		return switch (stat) {
			case ATTACK -> "ATK";
			case DEFENSE -> "DEF";
			case SPECIAL_ATTACK -> "SPA";
			case SPECIAL_DEFENSE -> "SPD";
			case SPEED -> "SPE";
			case ACCURACY -> "ACC";
			case EVASIVENESS -> "EVA";
			default -> stat.name().substring(0, Math.min(3, stat.name().length()));
		};
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Text																											*/

	//	Chữ có viền tối, canh giữa quanh centerX, chân chữ ở baselineY
	private static void drawOutlined(Graphics2D g, String text, int centerX, int baselineY, Color color, float alpha) {
		Graphics2D tg = (Graphics2D) g.create();
		try {
			tg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			tg.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, alpha))));

			Font font = g.getFont().deriveFont(Font.BOLD, 12f);
			FontRenderContext frc = tg.getFontRenderContext();
			GlyphVector glyphs = font.createGlyphVector(frc, text);
			Rectangle2D bounds = glyphs.getVisualBounds();
			Shape placed = AffineTransform.getTranslateInstance(centerX - bounds.getCenterX(), baselineY).createTransformedShape(glyphs.getOutline());

			tg.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			tg.setColor(OUTLINE);
			tg.draw(placed);
			tg.setColor(color);
			tg.fill(placed);
		} finally {
			tg.dispose();
		}
	}
}