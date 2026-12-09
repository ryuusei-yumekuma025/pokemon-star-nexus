package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Energy Ball (cầu năng lượng): pha nạp (hạt sáng xanh và lá nhỏ xoáy tụ về quả cầu trước miệng, cầu lớn dần và đập nhịp) -> bắn: quả cầu lục sáng
//	bay vòng cung tới từng mục tiêu, kéo đuôi sáng và rải hạt, chạm thì nổ bùng, toé tia sáng và lá xoay bay ra, vòng sóng xanh nở rồi tan.
//	Vẽ theo thời gian, không giữ trạng thái; hạt / lá lấy theo hạt giống cố định nên cùng thời điểm luôn cùng một hình
public class EnergyBallEffect implements MoveEffect {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long FLIGHT_MS = 420;									//	Quả cầu bay từ miệng tới mục tiêu (cũng là lúc chạm)
	private static final long BURST_MS = 520;									//	Nổ + lá bay + vòng sóng
	private static final int SPARKLES = 20;										//	Hạt sáng xoáy tụ lúc nạp
	private static final int TRAIL = 10;										//	Số vệt đuôi phía sau quả cầu
	private static final int SHARDS = 10;										//	Tia sáng toé khi chạm
	private static final int LEAVES = 8;										//	Lá bay ra khi chạm
	private static final double ARC = 38;										//	Độ vồng của đường bay (scale 1)
	private static final double SQUASH = 0.40;									//	Vòng sóng dẹt theo phối cảnh, như vòng aim

	private static final Color CORE = new Color(235, 255, 200);
	private static final Color BRIGHT = new Color(140, 235, 80);
	private static final Color MID = new Color(60, 185, 60);
	private static final Color LEAF = new Color(70, 170, 70);

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	@Override
	public long impactAfterLaunchMs() {
		return FLIGHT_MS;
	}

	@Override
	public long totalMs(EffectScene scene) {
		return scene.launchMs() + FLIGHT_MS + BURST_MS;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public void paint(Graphics2D g, EffectScene scene, long elapsedMs) {
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		AffineTransform oldTransform = g.getTransform();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, elapsedMs);
		} else {
			long t = elapsedMs - launch;
			for (int i = 0; i < scene.targets().size(); i++) {
				Point2D target = scene.targets().get(i);
				if (t < FLIGHT_MS) {
					paintFlight(g, scene, target, t);
				} else {
					paintBurst(g, scene, target, i, t - FLIGHT_MS);
				}
			}
		}

		g.setTransform(oldTransform);
		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Pha nạp: hạt sáng xoáy tụ về tâm, quả cầu lớn dần và đập nhịp
	private void paintCharge(Graphics2D g, EffectScene scene, long t) {
		double p = Math.min(1, t / (double) scene.launchMs());
		double s = scene.scale();
		Point2D o = scene.origin();

		for (int i = 0; i < SPARKLES; i++) {
			Random rnd = new Random(i * 7919L + 13);
			double phase = (rnd.nextDouble() + t / 700.0) % 1.0;							//	0 = ngoài rìa, 1 = đã tụ vào cầu
			double angle = rnd.nextDouble() * Math.PI * 2 + phase * 3.2;
			double dist = (64 * (1 - phase) + 6) * s;
			double x = o.getX() + Math.cos(angle) * dist;
			double y = o.getY() + Math.sin(angle) * dist * 0.85;
			double size = (1.6 + 2.2 * rnd.nextDouble()) * s * (0.5 + phase);
			g.setColor(withAlpha(i % 3 == 0 ? CORE : BRIGHT, (int) (230 * Math.min(1, phase * 1.6) * (0.35 + 0.65 * p))));
			g.fill(new Ellipse2D.Double(x - size, y - size, size * 2, size * 2));
		}
		paintBall(g, o, (0.3 + 0.7 * p) * (0.94 + 0.06 * Math.sin(t / 60.0)), s, 1);
	}

	//	Quả cầu: quầng xanh rộng, thân lục sáng, lõi trắng xanh
	private void paintBall(Graphics2D g, Point2D c, double size, double s, double alpha) {
		double r = 17 * s * size;
		g.setColor(withAlpha(MID, (int) (70 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r * 2, c.getY() - r * 2, r * 4, r * 4));
		g.setColor(withAlpha(BRIGHT, (int) (120 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r * 1.35, c.getY() - r * 1.35, r * 2.7, r * 2.7));
		g.setColor(withAlpha(BRIGHT, (int) (235 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r, c.getY() - r, r * 2, r * 2));
		g.setColor(withAlpha(CORE, (int) (255 * alpha)));
		g.fill(new Ellipse2D.Double(c.getX() - r * 0.5, c.getY() - r * 0.5, r, r));
	}

	//	Bay vòng cung từ miệng tới mục tiêu, đuôi sáng mờ dần phía sau
	private void paintFlight(Graphics2D g, EffectScene scene, Point2D target, long t) {
		double s = scene.scale();
		double p = Math.min(1, t / (double) FLIGHT_MS);

		for (int i = TRAIL; i >= 1; i--) {
			double tp = Math.max(0, p - i * 0.022);
			Point2D q = along(scene.origin(), target, tp, s);
			double fade = 1 - i / (double) (TRAIL + 1);
			paintBall(g, q, 0.55 * fade + 0.15, s, 0.35 * fade);
		}
		paintBall(g, along(scene.origin(), target, p, s), 1.0 + 0.1 * Math.sin(t / 40.0), s, 1);
	}

	private Point2D along(Point2D from, Point2D to, double p, double s) {
		double x = from.getX() + (to.getX() - from.getX()) * p;
		double y = from.getY() + (to.getY() - from.getY()) * p - ARC * s * 4 * p * (1 - p);
		return new Point2D.Double(x, y);
	}

	//	Chạm: nổ bùng, tia sáng toé, lá xoay bay ra, vòng sóng xanh dẹt nở ra rồi tan
	private void paintBurst(Graphics2D g, EffectScene scene, Point2D c, int index, long t) {
		double s = scene.scale();
		double p = Math.min(1, t / (double) BURST_MS);
		double fade = 1 - p;

		double flash = (20 + 38 * Math.min(1, p * 2.2)) * s;
		g.setColor(withAlpha(BRIGHT, (int) (120 * fade)));
		g.fill(new Ellipse2D.Double(c.getX() - flash, c.getY() - flash, flash * 2, flash * 2));
		double core = flash * 0.45 * (1 - p * 0.5);
		g.setColor(withAlpha(CORE, (int) (240 * Math.pow(fade, 1.6))));
		g.fill(new Ellipse2D.Double(c.getX() - core, c.getY() - core, core * 2, core * 2));

		double ring = (14 + 76 * p) * s;
		g.setStroke(new BasicStroke((float) Math.max(1, 4 * s * fade)));
		g.setColor(withAlpha(BRIGHT, (int) (210 * fade)));
		g.draw(new Ellipse2D.Double(c.getX() - ring, c.getY() - ring * SQUASH, ring * 2, ring * 2 * SQUASH));

		for (int i = 0; i < SHARDS; i++) {
			Random rnd = new Random((index * 31 + i) * 6151L + 5);
			double angle = rnd.nextDouble() * Math.PI * 2;
			double from = (8 + 30 * p) * s;
			double to = from + (14 + rnd.nextDouble() * 20) * s * (1 - p * 0.5);
			g.setStroke(new BasicStroke((float) Math.max(1, 2.4 * s * fade), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(withAlpha(i % 2 == 0 ? CORE : BRIGHT, (int) (230 * fade)));
			g.drawLine((int) (c.getX() + Math.cos(angle) * from), (int) (c.getY() + Math.sin(angle) * from * 0.85),
					(int) (c.getX() + Math.cos(angle) * to), (int) (c.getY() + Math.sin(angle) * to * 0.85));
		}

		for (int i = 0; i < LEAVES; i++) {
			paintLeaf(g, c, s, (index * 17 + i), t, p);
		}
	}

	//	Một chiếc lá: bay ra rồi rơi chậm, xoay, nhỏ dần và mờ
	private void paintLeaf(Graphics2D g, Point2D c, double s, int seed, long t, double p) {
		Random rnd = new Random(seed * 104729L + 7);
		double angle = rnd.nextDouble() * Math.PI * 2;
		double speed = (36 + rnd.nextDouble() * 42) * s;
		double x = c.getX() + Math.cos(angle) * speed * p;
		double y = c.getY() + Math.sin(angle) * speed * p * 0.8 + 26 * s * p * p - 14 * s * p;
		double size = (4.5 + rnd.nextDouble() * 3) * s * (1 - p * 0.4);
		double spin = rnd.nextDouble() * Math.PI * 2 + p * (4 + rnd.nextDouble() * 4);

		AffineTransform saved = g.getTransform();
		g.translate(x, y);
		g.rotate(spin);
		g.setColor(withAlpha(LEAF, (int) (235 * (1 - p))));
		g.fill(new Ellipse2D.Double(-size, -size * 0.45, size * 2, size * 0.9));
		g.setColor(withAlpha(CORE, (int) (160 * (1 - p))));
		g.setStroke(new BasicStroke(1f));
		g.drawLine((int) -size, 0, (int) size, 0);
		g.setTransform(saved);
	}

	private static Color withAlpha(Color c, int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
	}
}