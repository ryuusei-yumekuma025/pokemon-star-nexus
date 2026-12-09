package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Thunderbolt (phóng điện): pha nạp (tia điện nhỏ chạy xoáy tụ về quả cầu điện trước miệng) -> bắn: tia sét ngoằn ngoèo giật từ người ra đòn
//	xuống từng mục tiêu, chớp nháy vài nhịp, chạm thì loé sáng, toé hồ quang và vòng sóng điện rồi tắt dần.
//	Vẽ theo thời gian, không giữ trạng thái; hình dạng tia lấy theo nhịp chớp (hạt giống cố định) nên mỗi nhịp một dáng nhưng cùng thời điểm luôn cùng một hình
public class ThunderboltEffect implements MoveEffect {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long STRIKE_MS = 140;									//	Tia sét đánh tới mục tiêu: từ lúc bắn tới lúc chạm
	private static final long BOLT_MS = 420;										//	Tia sét còn chớp tới lúc tắt (tính từ lúc bắn)
	private static final long FLICKER_MS = 45;									//	Mỗi nhịp chớp đổi một dáng tia
	private static final long AFTERGLOW_MS = 380;								//	Hồ quang + vòng sóng ở mục tiêu sau khi tia tắt
	private static final int SEGMENTS = 16;										//	Số đoạn gấp khúc của một tia
	private static final int BRANCHES = 4;										//	Số nhánh rẽ mỗi tia
	private static final int CHARGE_ARCS = 14;									//	Tia điện nhỏ xoáy tụ lúc nạp
	private static final int ARCS = 7;											//	Hồ quang toé quanh mục tiêu lúc chạm
	private static final double JAG = 0.09;										//	Độ lệch ngang của tia so với chiều dài
	private static final double SQUASH = 0.40;									//	Vòng sóng dẹt theo phối cảnh, như vòng aim

	private static final Color CORE = new Color(255, 255, 245);
	private static final Color BRIGHT = new Color(255, 240, 90);
	private static final Color GLOW = new Color(255, 205, 30);

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	@Override
	public long impactAfterLaunchMs() {
		return STRIKE_MS;
	}

	@Override
	public long totalMs(EffectScene scene) {
		return scene.launchMs() + BOLT_MS + AFTERGLOW_MS;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public void paint(Graphics2D g, EffectScene scene, long elapsedMs) {
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, elapsedMs);
		} else {
			long t = elapsedMs - launch;
			for (int i = 0; i < scene.targets().size(); i++) {
				Point2D target = scene.targets().get(i);
				if (t < BOLT_MS) {
					paintBolt(g, scene, target, i, t);
				}
				if (t >= STRIKE_MS) {
					paintImpact(g, scene, target, i, t - STRIKE_MS);
				}
			}
			if (t < STRIKE_MS) {
				paintOrb(g, scene.origin(), 1.0, scene.scale(), 1 - t / (double) STRIKE_MS);	//	Quả cầu điện tắt nhanh khi tia phóng đi
			}
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Pha nạp: các tia điện nhỏ chạy từ ngoài vào tụ về quả cầu, quả cầu lớn dần và nhấp nháy
	private void paintCharge(Graphics2D g, EffectScene scene, long t) {
		double p = Math.min(1, t / (double) scene.launchMs());
		double s = scene.scale();
		Point2D o = scene.origin();
		Random rnd = new Random(t / FLICKER_MS * 131L + 7);

		for (int i = 0; i < CHARGE_ARCS; i++) {
			double angle = (i + rnd.nextDouble()) * Math.PI * 2 / CHARGE_ARCS;
			double outer = (60 - 30 * p) * s + rnd.nextDouble() * 14 * s;
			double inner = outer * 0.45;
			Point2D a = new Point2D.Double(o.getX() + Math.cos(angle) * outer, o.getY() + Math.sin(angle) * outer * 0.8);
			Point2D b = new Point2D.Double(o.getX() + Math.cos(angle) * inner, o.getY() + Math.sin(angle) * inner * 0.8);
			drawBolt(g, a, b, 5, 0.22, rnd, s * 0.7, 0.35 + 0.65 * p);
		}
		paintOrb(g, o, 0.35 + 0.65 * p, s, 1);
	}

	private void paintOrb(Graphics2D g, Point2D c, double size, double s, double alpha) {
		double r = 18 * s * size * (0.9 + 0.1 * Math.sin(System.nanoTime() / 25_000_000.0));
		g.setColor(withAlpha(GLOW, (int) (70 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r * 1.9, c.getY() - r * 1.9, r * 3.8, r * 3.8));
		g.setColor(withAlpha(BRIGHT, (int) (190 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
		g.setColor(withAlpha(CORE, (int) (255 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r * 0.5, c.getY() - r * 0.5, r, r));
	}

	//	Tia sét từ người ra đòn tới mục tiêu: dài dần tới lúc chạm (STRIKE_MS), rồi chớp tắt dần
	private void paintBolt(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double reach = Math.min(1, t / (double) STRIKE_MS);
		double fade = t < STRIKE_MS ? 1 : 1 - (t - STRIKE_MS) / (double) (BOLT_MS - STRIKE_MS);
		Point2D from = scene.origin();
		Point2D end = new Point2D.Double(from.getX() + (target.getX() - from.getX()) * reach, from.getY() + (target.getY() - from.getY()) * reach);

		Random rnd = new Random(t / FLICKER_MS * 7919L + index * 104729L + 3);
		double flicker = 0.55 + 0.45 * rnd.nextDouble();						//	Mỗi nhịp sáng khác nhau
		double alpha = Math.max(0, fade) * flicker;
		drawBolt(g, from, end, SEGMENTS, JAG, rnd, scene.scale(), alpha);

		for (int i = 0; i < BRANCHES; i++) {									//	Nhánh rẽ ngắn từ giữa tia
			double along = 0.2 + rnd.nextDouble() * 0.7;
			double side = (rnd.nextBoolean() ? 1 : -1) * (30 + rnd.nextDouble() * 40) * scene.scale();
			Point2D a = new Point2D.Double(from.getX() + (end.getX() - from.getX()) * along, from.getY() + (end.getY() - from.getY()) * along);
			Point2D b = new Point2D.Double(a.getX() + side, a.getY() + (rnd.nextDouble() - 0.4) * 40 * scene.scale());
			drawBolt(g, a, b, 6, 0.2, rnd, scene.scale() * 0.6, alpha * 0.8);
		}
	}

	//	Chạm: loé sáng, hồ quang toé quanh mục tiêu, vòng sóng điện dẹt nở ra rồi tắt
	private void paintImpact(Graphics2D g, EffectScene scene, Point2D c, int index, long t) {
		double s = scene.scale();
		double p = Math.min(1, t / (double) AFTERGLOW_MS);
		double fade = 1 - p;

		double flash = 42 * s * (1 - p * 0.6);
		g.setColor(withAlpha(GLOW, (int) (110 * fade)));
		g.fill(new Ellipse2D.Double(c.getX() - flash, c.getY() - flash, flash * 2, flash * 2));
		g.setColor(withAlpha(CORE, (int) (230 * Math.pow(fade, 2))));
		double core = flash * 0.4;
		g.fill(new Ellipse2D.Double(c.getX() - core, c.getY() - core, core * 2, core * 2));

		double ring = (14 + 70 * p) * s;
		g.setStroke(new BasicStroke((float) Math.max(1, 4 * s * fade)));
		g.setColor(withAlpha(BRIGHT, (int) (200 * fade)));
		g.draw(new Ellipse2D.Double(c.getX() - ring, c.getY() - ring * SQUASH, ring * 2, ring * 2 * SQUASH));

		Random rnd = new Random(t / FLICKER_MS * 613L + index * 7727L + 11);
		for (int i = 0; i < ARCS; i++) {
			double angle = rnd.nextDouble() * Math.PI * 2;
			double length = (30 + rnd.nextDouble() * 40) * s * (0.5 + p);
			Point2D b = new Point2D.Double(c.getX() + Math.cos(angle) * length, c.getY() + Math.sin(angle) * length * 0.75);
			drawBolt(g, c, b, 5, 0.25, rnd, s * 0.7, fade);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Bolt																											*/

	//	Vẽ một tia gấp khúc từ a tới b: ba nét chồng nhau (quầng vàng rộng, thân vàng sáng, lõi trắng); độ lệch ngang nhỏ dần về hai đầu
	private void drawBolt(Graphics2D g, Point2D a, Point2D b, int segments, double jag, Random rnd, double s, double alpha) {
		if (alpha <= 0.01) {
			return;
		}

		double dx = b.getX() - a.getX();
		double dy = b.getY() - a.getY();
		double length = Math.hypot(dx, dy);
		if (length < 1) {
			return;
		}

		double nx = -dy / length;
		double ny = dx / length;
		Path path = new Path();
		path.add(a.getX(), a.getY());
		for (int i = 1; i < segments; i++) {
			double f = i / (double) segments;
			double taper = Math.sin(f * Math.PI);								//	0 ở hai đầu, lớn nhất ở giữa
			double off = (rnd.nextDouble() * 2 - 1) * length * jag * taper;
			path.add(a.getX() + dx * f + nx * off, a.getY() + dy * f + ny * off);
		}
		path.add(b.getX(), b.getY());

		path.stroke(g, (float) Math.max(1.5, 11 * s), withAlpha(GLOW, (int) (55 * alpha)));
		path.stroke(g, (float) Math.max(1, 5 * s), withAlpha(BRIGHT, (int) (190 * alpha)));
		path.stroke(g, (float) Math.max(1, 2 * s), withAlpha(CORE, (int) (255 * alpha)));
	}

	private static Color withAlpha(Color c, int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
	}

	//	Đường gấp khúc nhỏ dùng để vẽ tia
	private static final class Path {
		private final java.awt.geom.Path2D.Double shape = new java.awt.geom.Path2D.Double();
		private boolean started;

		public void add(double x, double y) {
			if (!started) {
				shape.moveTo(x, y);
				started = true;
			} else {
				shape.lineTo(x, y);
			}
		}

		public void stroke(Graphics2D g, float width, Color color) {
			g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(color);
			g.draw(shape);
		}
	}
}