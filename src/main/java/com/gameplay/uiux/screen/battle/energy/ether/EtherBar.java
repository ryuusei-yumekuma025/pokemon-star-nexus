package com.gameplay.uiux.screen.battle.energy.ether;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.screen.battle.hp.BevelBar;
import com.gameplay.uiux.screen.battle.hp.OutlinedText;

import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

//	Thanh năng lượng Ether (sync ether) của một unit: chữ "SyncEther" cách điệu bên trái, sát thanh, thanh nổi khối
//	màu xanh dương, số Ether còn lại (có viền) đè giữa thanh, và những ngôi sao lấp lánh trôi dọc phần đầy như thanh loading.
//	Hoạt ảnh tính theo đồng hồ (System.nanoTime) nên chỉ cần màn hình repaint đều (battle đã repaint liên tục cho sprite). Chỉ đọc dữ liệu
public class EtherBar {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int LABEL_WIDTH = 74;								//	Chỗ dành cho chữ "SyncEther" bên trái thanh

	private static final int LABEL_GAP = 4;									//	Chữ dựa sát vào thanh (canh phải), chỉ cách chừng này
	private static final String LABEL = "SyncEther";
	private static final Color COLOR = new Color(70, 170, 255);
	private static final float NUMBER_OUTLINE = 4f;								//	Độ dày viền quanh số Ether
	private static final float NUMBER_LIFT = 0f;								//	Nâng số lên chừng này pixel để ngang giữa thanh (viền + bóng kéo mắt xuống dưới)
	private static final float NUMBER_SIZE = 17f;								//	Cỡ số cố định, to hơn thanh (thanh thấp, số vẫn căn giữa thanh)
	private static final double BLINK_HZ = 0.8;								//	Số nhịp mờ-hiện mỗi giây của phần Ether sắp tiêu hao
	private static final int STARS = 7;
	private static final double DRIFT_SECONDS = 4.0;							//	Một ngôi sao trôi hết chiều dài thanh trong bấy nhiêu giây
	private static final double TWINKLE_SECONDS = 1.2;						//	Một nhịp sáng-tắt của mỗi ngôi sao

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final EtherSpend spend;										//	Lượng Ether sắp tiêu hao (xem trước khi chọn chiêu)

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public EtherBar(EtherSpend spend) {
		this.spend = (spend == null) ? new EtherSpend() : spend;
	}

	//	Bản cũ: không xem trước Ether tiêu hao
	public EtherBar() {
		this(null);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(x, y) là góc trên trái cả cụm (gồm chữ), width là tổng chiều ngang cả cụm, height là chiều cao thanh
	public void paint(Graphics2D g, BattleUnit unit, int x, int y, int width, int height) {
		paint(g, unit, x, y, width, height, true, System.nanoTime());
	}

	//	showNumber = false: vẫn vẽ thanh nhưng không hiện số (dùng cho đối thủ)
	public void paint(Graphics2D g, BattleUnit unit, int x, int y, int width, int height, boolean showNumber) {
		paint(g, unit, x, y, width, height, showNumber, System.nanoTime());
	}

	//	Như trên nhưng truyền sẵn thời điểm (nanoTime) để kiểm thử / quay lại đúng một khung hình
	public void paint(Graphics2D g, BattleUnit unit, int x, int y, int width, int height, boolean showNumber, long nowNanos) {
		int current = unit.getSyncEther();
		int max = unit.getMaxSyncEther();
		float ratio = max <= 0 ? 0f : Math.max(0f, Math.min(1f, (float) current / max));

		int cost = Math.min(current, spend.of(unit));								//	Phần sắp tiêu hao mờ dần rồi hiện lại (còn -> mất -> còn), không chớp đột ngột
		double wave = 0.5 - 0.5 * Math.cos(2 * Math.PI * (nowNanos / 1_000_000_000.0) * BLINK_HZ);
		double fade = Math.max(0.0, Math.min(1.0, (wave - 0.12) / 0.76));			//	0 = còn nguyên, 1 = mất hẳn; giữ yên một lúc ở hai đầu rồi đổi mượt

		int barX = x + LABEL_WIDTH;
		int barWidth = width - LABEL_WIDTH;

		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();											//	Trả lại nét vẽ cũ để không ảnh hưởng thanh HP vẽ sau
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		paintLabel(g, x + LABEL_WIDTH - LABEL_GAP, y, height);
		BevelBar.paint(g, barX, y, barWidth, height, ratio, COLOR);
		paintStars(g, barX + 2, y + 2, Math.round((barWidth - 4) * ratio), height - 4, nowNanos);
		if (cost > 0 && max > 0) {													//	Phủ sau cùng để che luôn cả sao: fade = 1 thì đoạn này mất hẳn, không còn lờ mờ
			paintSpend(g, barX + 2, y + 2, barWidth - 4, height - 4, current, cost, max, fade);
		}

		if (showNumber) {
			paintNumber(g, Integer.toString(current), barX + barWidth / 2, y, height);		//	Số Ether hiện tại, đứng yên (chỉ thanh nhấp nháy)
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Label																											*/

	//	Chữ "SyncEther" (liền, không dấu cách) cách điệu: nghiêng đậm, chuyển trắng-xanh từ trên xuống, viền xanh đậm.
	//	Canh phải tại right để sát thanh, canh giữa theo chiều dọc cho ngang thanh
	private static void paintLabel(Graphics2D g, int right, int barY, int barHeight) {
		Font font = g.getFont().deriveFont(Font.BOLD | Font.ITALIC, 13f);
		GlyphVector glyphs = font.createGlyphVector(g.getFontRenderContext(), LABEL);
		Rectangle2D visual = glyphs.getVisualBounds();
		float x = (float) (right - visual.getWidth() - visual.getX());
		float baseline = (float) (barY + barHeight / 2.0 - visual.getHeight() / 2.0 - visual.getY());
		Shape outline = glyphs.getOutline(x, baseline);
		Rectangle bounds = outline.getBounds();

		g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(6, 16, 60, 230));
		g.translate(0, 1);
		g.draw(outline);
		g.translate(0, -1);
		g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(40, 100, 220));
		g.draw(outline);

		g.setPaint(new GradientPaint(0, bounds.y, new Color(245, 252, 255), 0, bounds.y + bounds.height, new Color(90, 190, 255)));
		g.fill(outline);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Spend																											*/

	//	Phủ lên đoạn [current - cost, current] của thanh một lớp màu nền tối với độ đậm = fade: fade 0 thì đoạn còn nguyên, fade 1 thì như đã mất
	private static void paintSpend(Graphics2D g, int x, int y, int width, int height, int current, int cost, int max, double fade) {
		int from = x + (int) Math.round((double) width * (current - cost) / max);
		int to = x + (int) Math.round((double) width * current / max);
		if (to <= from) {
			return;
		}
		g.setPaint(new GradientPaint(0, y, new Color(8, 10, 14, (int) Math.round(255 * fade)), 0, y + height, new Color(34, 40, 50, (int) Math.round(255 * fade))));
		g.fillRect(from, y, to - from, height);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Number																											*/

	//	Số Ether còn lại, cách điệu giống nhãn: nghiêng đậm, to hơn thanh một chút, chuyển trắng sang xanh nhạt từ trên xuống,
	//	viền hai lớp (xanh đen ngoài, xanh dương trong) và bóng đổ nhẹ; căn giữa cả hai chiều
	private static void paintNumber(Graphics2D g, String text, int centerX, int barY, int barHeight) {
		Font font = g.getFont().deriveFont(Font.BOLD | Font.ITALIC, NUMBER_SIZE);
		GlyphVector glyphs = font.createGlyphVector(g.getFontRenderContext(), text);
		Rectangle2D visual = glyphs.getVisualBounds();
		float x = (float) (centerX - visual.getWidth() / 2 - visual.getX());
		float baseline = (float) (barY + barHeight / 2.0 - visual.getHeight() / 2.0 - visual.getY() - NUMBER_LIFT);
		Shape outline = glyphs.getOutline(x, baseline);
		Rectangle bounds = outline.getBounds();

		g.setStroke(new BasicStroke(NUMBER_OUTLINE + 1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));	//	Bóng đổ + viền ngoài
		g.setColor(new Color(4, 12, 40, 245));
		g.translate(0, 1);
		g.draw(outline);
		g.translate(0, -1);
		g.setStroke(new BasicStroke(NUMBER_OUTLINE - 1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));	//	Viền trong màu xanh dương
		g.setColor(new Color(40, 110, 230));
		g.draw(outline);

		g.setPaint(new GradientPaint(0, bounds.y, new Color(255, 255, 255), 0, bounds.y + bounds.height, new Color(150, 215, 255)));
		g.fill(outline);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Stars																											*/

	//	Mỗi sao có vị trí xuất phát + nhịp riêng (cố định theo chỉ số), trôi sang phải theo thời gian và chỉ vẽ trong phần đầy
	private static void paintStars(Graphics2D g, int x, int y, int fillWidth, int height, long nowNanos) {
		if (fillWidth <= 4) {
			return;
		}
		Shape oldClip = g.getClip();
		g.clipRect(x, y, fillWidth, height);

		double seconds = nowNanos / 1_000_000_000.0;
		for (int i = 0; i < STARS; i++) {
			double seed = i / (double) STARS;
			double travel = (seconds / DRIFT_SECONDS + seed) % 1.0;				//	0..1: đã trôi bao xa
			double twinkle = ((seconds / TWINKLE_SECONDS) + seed * 3.7) % 1.0;
			double brightness = Math.sin(Math.PI * twinkle);						//	0 -> 1 -> 0 trong một nhịp
			if (brightness < 0.05) {
				continue;
			}

			double cx = x + travel * (fillWidth + 8) - 4;
			double cy = y + height * (0.2 + 0.6 * ((i * 0.618) % 1.0));
			double radius = (2.2 + 2.2 * (i % 3) / 2.0) * (0.5 + 0.5 * brightness) * Math.max(0.8, height / 10.0);
			paintStar(g, cx, cy, radius, brightness);
		}

		g.setClip(oldClip);
	}

	//	Sao bốn cánh: quầng sáng mờ phía sau + hai mũi nhọn đan chéo
	private static void paintStar(Graphics2D g, double cx, double cy, double r, double brightness) {
		int alpha = (int) Math.round(255 * Math.min(1.0, brightness));
		g.setColor(new Color(180, 230, 255, alpha / 4));
		g.fillOval((int) Math.round(cx - r), (int) Math.round(cy - r), (int) Math.round(r * 2), (int) Math.round(r * 2));

		double thin = r * 0.22;
		Path2D star = new Path2D.Double();
		star.moveTo(cx, cy - r);
		star.lineTo(cx + thin, cy - thin);
		star.lineTo(cx + r, cy);
		star.lineTo(cx + thin, cy + thin);
		star.lineTo(cx, cy + r);
		star.lineTo(cx - thin, cy + thin);
		star.lineTo(cx - r, cy);
		star.lineTo(cx - thin, cy - thin);
		star.closePath();
		g.setColor(new Color(255, 255, 255, alpha));
		g.fill(star);
	}
}