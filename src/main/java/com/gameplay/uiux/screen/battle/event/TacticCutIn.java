package com.gameplay.uiux.screen.battle.event;

import com.gameplay.uiux.widget.collection.unit.UnitIconCache;
import com.gameplay.uiux.widget.font.ScreenFonts;
import com.gameplay.uiux.widget.font.StyledText;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

//	Khung chéo giữa màn hình khi trainer dùng tactic move: hình trainer nhô lên ở trên, tên chiêu ở dưới. Trượt vào từ bên phải, giữ một lúc,
//	trượt ra bên trái; nền sân tối đi trong lúc hiện. Gọi show từ luồng nào cũng được, vẽ ở luồng giao diện
public class TacticCutIn {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final long SLIDE_IN_MS = 260;
	public static final long HOLD_MS = 1100;
	public static final long SLIDE_OUT_MS = 260;
	public static final long TOTAL_MS = SLIDE_IN_MS + HOLD_MS + SLIDE_OUT_MS;			//	Người gọi chờ chừng này rồi mới thực hiện chiêu

	private static final int MAX_FRAME_WIDTH = 720;
	private static final double FRAME_RATIO = 0.46;										//	Cao / rộng của khung
	private static final double SKEW_RATIO = 0.30;										//	Độ nghiêng (so với chiều cao)
	private static final double PORTRAIT_SPLIT = 0.60;									//	Phần trên (hình trainer) chiếm bấy nhiêu chiều cao khung
	private static final int DIM_ALPHA = 120;

	private static final Color FRAME_TOP = new Color(54, 36, 130, 245);
	private static final Color FRAME_BOTTOM = new Color(14, 16, 52, 248);
	private static final Color BAND_TOP = new Color(255, 214, 96);
	private static final Color BAND_BOTTOM = new Color(255, 150, 60);
	private static final Color LABEL = new Color(196, 214, 255);

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private volatile long startMillis;
	private volatile String unitId;
	private volatile List<String> trainerKeys = List.of();
	private volatile String moveName = "";

	/*------------------------------------------------------------------------------------------------------------------
	.	Control																											*/

	//	trainerKeys: các tên thử lần lượt để tìm assets/trainer/<tên>.png (nửa trên của ảnh); không có ảnh nào thì dùng icon của unitId (UnitIconCache).
	//	moveName: tên chiêu đã dịch
	public void show(List<String> trainerKeys, String unitId, String moveName) {
		this.trainerKeys = (trainerKeys == null) ? List.of() : trainerKeys.stream().filter(java.util.Objects::nonNull).toList();	//	Bỏ tên null (mã trainer có thể trống)
		this.unitId = unitId;
		this.moveName = (moveName == null) ? "" : moveName;
		this.startMillis = System.currentTimeMillis();
	}

	public boolean isActive() {
		return unitId != null && System.currentTimeMillis() - startMillis < TOTAL_MS;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, int width, int height) {
		long elapsed = System.currentTimeMillis() - startMillis;
		String id = unitId;
		if (id == null || elapsed >= TOTAL_MS) {
			return;
		}

		double slide;															//	Độ lệch ngang: > 0 còn ở bên phải, < 0 đã trượt sang trái
		double dim;
		if (elapsed < SLIDE_IN_MS) {
			double p = ease(elapsed / (double) SLIDE_IN_MS);
			slide = (1 - p) * width;
			dim = p;
		} else if (elapsed < SLIDE_IN_MS + HOLD_MS) {
			slide = 0;
			dim = 1;
		} else {
			double p = ease((elapsed - SLIDE_IN_MS - HOLD_MS) / (double) SLIDE_OUT_MS);
			slide = -p * width;
			dim = 1 - p;
		}

		Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Shape oldClip = g.getClip();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		g.setColor(new Color(0, 0, 0, (int) (DIM_ALPHA * dim)));
		g.fillRect(0, 0, width, height);

		int frameWidth = Math.min(MAX_FRAME_WIDTH, (int) (width * 0.62));
		int frameHeight = (int) (frameWidth * FRAME_RATIO);
		int skew = (int) (frameHeight * SKEW_RATIO);
		double x0 = (width - frameWidth) / 2.0 + slide;
		double y0 = height * 0.46 - frameHeight / 2.0;

		Path2D.Double frame = parallelogram(x0, y0, frameWidth, frameHeight, skew);
		g.setColor(new Color(0, 0, 0, 120));
		g.translate(8, 10);
		g.fill(frame);
		g.translate(-8, -10);

		g.setPaint(new GradientPaint(0, (float) y0, FRAME_TOP, 0, (float) (y0 + frameHeight), FRAME_BOTTOM));
		g.fill(frame);

		paintSheen(g, frame, x0, y0, frameWidth, frameHeight, skew);
		paintBorder(g, frame);												//	Viền vẽ trước hình trainer để hình nhô lên đè lên viền, không bị viền cắt ngang mặt
		paintPortrait(g, id, x0, y0, frameWidth, frameHeight, skew);
		paintBand(g, x0, y0, frameWidth, frameHeight, skew);
		paintName(g, x0, y0, frameWidth, frameHeight, skew);

		g.setClip(new Rectangle2D.Double(0, y0 + frameHeight * PORTRAIT_SPLIT - 2, width, height));	//	Viền phần dưới dải vàng vẽ lại cho nằm trên dải
		paintBorder(g, frame);
		g.setClip(oldClip);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAntialias);
	}

	private static void paintBorder(Graphics2D g, Shape frame) {
		g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(255, 255, 255, 235));
		g.draw(frame);
		g.setStroke(new BasicStroke(1f));
	}

	//	Hình bình hành nghiêng "/": cạnh trên lệch phải skew so với cạnh dưới
	private static Path2D.Double parallelogram(double x, double y, double w, double h, double skew) {
		Path2D.Double p = new Path2D.Double();
		p.moveTo(x + skew, y);
		p.lineTo(x + w, y);
		p.lineTo(x + w - skew, y + h);
		p.lineTo(x, y + h);
		p.closePath();
		return p;
	}

	//	Vệt sáng chéo chạy ngang khung
	private void paintSheen(Graphics2D g, Shape frame, double x0, double y0, int w, int h, int skew) {
		g.clip(frame);
		double phase = ((System.currentTimeMillis() - startMillis) % 1400) / 1400.0;
		double sx = x0 - w * 0.2 + w * 1.4 * phase;
		Path2D.Double stripe = parallelogram(sx, y0, w * 0.16, h, skew);
		g.setColor(new Color(255, 255, 255, 36));
		g.fill(stripe);
		g.setClip(null);
	}

	//	Hình trainer nằm trên, nhô khỏi cạnh trên khung nhưng bị cắt theo hai cạnh nghiêng; nửa trên của ảnh trainer nằm sát dải vàng (phần cắt ở eo bị dải che)
	private void paintPortrait(Graphics2D g, String id, double x0, double y0, int w, int h, int skew) {
		double bandTop = y0 + h * PORTRAIT_SPLIT;
		double centerX = x0 + w / 2.0 + skew * 0.18;
		double top = y0 - h * 0.30;

		Path2D.Double window = parallelogram(x0 - skew * 0.6, y0 - h * 0.6, w + skew * 0.6, h * (0.6 + PORTRAIT_SPLIT), skew);
		g.setClip(window);
		g.setPaint(new RadialGradientPaint((float) centerX, (float) (top + (bandTop - top) * 0.5), (float) ((bandTop - top) * 0.75),
				new float[]{0f, 1f}, new Color[]{new Color(140, 170, 255, 140), new Color(140, 170, 255, 0)}));
		g.fill(new Rectangle2D.Double(centerX - w, top - 10, w * 2, bandTop - top + 20));

		BufferedImage trainer = TrainerPortrait.upperHalf(trainerKeys);
		if (trainer != null) {
			int drawHeight = (int) (bandTop - top);
			int drawWidth = (int) Math.round(drawHeight * (trainer.getWidth() / (double) trainer.getHeight()));
			Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(trainer, (int) (centerX - drawWidth / 2.0), (int) top, drawWidth, drawHeight, null);
			if (oldInterpolation != null) {
				g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterpolation);
			}
		} else {
			int size = (int) (h * 1.08);
			UnitIconCache.draw(g, id, (int) (centerX - size / 2.0), (int) top, size);
		}
		g.setClip(null);
	}

	//	Dải vàng chéo ngăn giữa hình trainer và tên chiêu
	private void paintBand(Graphics2D g, double x0, double y0, int w, int h, int skew) {
		double by = y0 + h * PORTRAIT_SPLIT;
		double bh = h * 0.05;
		g.setPaint(new GradientPaint(0, (float) by, BAND_TOP, 0, (float) (by + bh), BAND_BOTTOM));
		Path2D.Double strip = new Path2D.Double();
		double leftTop = x0 + skew * (1 - PORTRAIT_SPLIT);
		double rightTop = x0 + w - skew * PORTRAIT_SPLIT;
		double leftBottom = x0 + skew * (1 - PORTRAIT_SPLIT - 0.05);
		double rightBottom = x0 + w - skew * (PORTRAIT_SPLIT + 0.05);
		strip.moveTo(leftTop, by);
		strip.lineTo(rightTop, by);
		strip.lineTo(rightBottom, by + bh);
		strip.lineTo(leftBottom, by + bh);
		strip.closePath();
		g.fill(strip);
	}

	//	"TACTIC" nhỏ trên, tên chiêu lớn dưới, canh giữa phần dưới khung (tâm lệch theo độ nghiêng)
	private void paintName(Graphics2D g, double x0, double y0, int w, int h, int skew) {
		double areaTop = y0 + h * (PORTRAIT_SPLIT + 0.05);
		double areaHeight = h * (1 - PORTRAIT_SPLIT - 0.05);
		double midY = areaTop + areaHeight / 2;
		double centerX = x0 + w / 2.0 - skew * (midY - y0 - h / 2.0) / h;
		int maxWidth = (int) (w - skew * 1.6 - 40);

		StyledText.drawCentered(g, ScreenFonts.BODY, "TACTIC", (int) centerX, (int) (areaTop + areaHeight * 0.34), Math.max(12f, h * 0.075f), 4f,
				LABEL, LABEL, null, null);

		float size = Math.max(18f, h * 0.17f);
		while (size > 14f && StyledText.width(g, ScreenFonts.TITLE, moveName, size, 2f) > maxWidth) {
			size -= 1f;
		}
		StyledText.drawCentered(g, ScreenFonts.TITLE, moveName, (int) centerX, (int) (areaTop + areaHeight * 0.80), size, 2f,
				Color.WHITE, new Color(200, 218, 255), new Color(12, 14, 60, 235), new Color(0, 0, 0, 120));
	}

	private static double ease(double t) {
		double c = Math.max(0, Math.min(1, t));
		return c * c * (3 - 2 * c);
	}
}