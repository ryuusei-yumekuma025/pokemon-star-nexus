package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Earthquake (động đất): pha nạp (bụi dậy quanh chân người ra đòn, mặt đất rung) -> bắn: sóng chấn động dẹt lan trên mặt đất tới từng mục tiêu,
//	mặt đất dưới chân mục tiêu nứt toác (vết nứt toả ra, rìa sáng đỏ nâu), đá văng lên rồi rơi xuống, bụi cuộn lên rồi tan, vết nứt mờ dần.
//	Vẽ theo thời gian, không giữ trạng thái; hình dạng vết nứt / đá lấy theo hạt giống cố định nên cùng thời điểm luôn cùng một hình
public class EarthquakeEffect implements MoveEffect {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long WAVE_MS = 380;									//	Sóng chấn động chạy từ người ra đòn tới mục tiêu (cũng là lúc chạm)
	private static final long CRACK_GROW_MS = 260;								//	Vết nứt toác ra
	private static final long CRACK_HOLD_MS = 500;								//	Rồi giữ, sau đó mờ dần
	private static final long CRACK_FADE_MS = 500;
	private static final long ROCK_MS = 700;									//	Đá văng lên rồi rơi xuống
	private static final long DUST_MS = 900;
	private static final int CRACKS = 9;										//	Số vết nứt toả ra dưới chân mỗi mục tiêu
	private static final int CRACK_SEGMENTS = 8;
	private static final int ROCKS = 10;
	private static final int DUST = 14;
	private static final int CHARGE_PUFFS = 12;
	private static final double SQUASH = 0.38;									//	Phối cảnh mặt đất dẹt, như vòng aim
	private static final double FEET = 26;										//	Từ tâm sprite xuống chân (scale 1)

	private static final Color DUST_COLOR = new Color(176, 146, 108);
	private static final Color ROCK_COLOR = new Color(120, 92, 66);
	private static final Color ROCK_LIGHT = new Color(170, 138, 100);
	private static final Color CRACK_DARK = new Color(40, 24, 14);
	private static final Color CRACK_GLOW = new Color(230, 120, 40);

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	@Override
	public long impactAfterLaunchMs() {
		return WAVE_MS;
	}

	@Override
	public long totalMs(EffectScene scene) {
		return scene.launchMs() + WAVE_MS + CRACK_GROW_MS + CRACK_HOLD_MS + CRACK_FADE_MS;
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
				Point2D feet = feetOf(scene, scene.targets().get(i));
				if (t < WAVE_MS) {
					paintWave(g, scene, feet, t);
				} else {
					paintImpact(g, scene, feet, i, t - WAVE_MS);
				}
			}
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	private Point2D feetOf(EffectScene scene, Point2D centre) {
		return new Point2D.Double(centre.getX(), centre.getY() + FEET * scene.scale());
	}

	//	Pha nạp: các búng bụi dậy quanh chân và mặt đất rung (vòng dẹt đập nhịp)
	private void paintCharge(Graphics2D g, EffectScene scene, long t) {
		double p = Math.min(1, t / (double) scene.launchMs());
		double s = scene.scale();
		Point2D feet = feetOf(scene, scene.origin());
		Random rnd = new Random(t / 60 * 977L + 5);

		double ring = (20 + 26 * (0.5 + 0.5 * Math.sin(t / 55.0))) * s;
		g.setStroke(new BasicStroke((float) Math.max(1, 2.5 * s)));
		g.setColor(new Color(CRACK_GLOW.getRed(), CRACK_GLOW.getGreen(), CRACK_GLOW.getBlue(), (int) (50 + 90 * p)));
		g.draw(new Ellipse2D.Double(feet.getX() - ring, feet.getY() - ring * SQUASH, ring * 2, ring * 2 * SQUASH));

		for (int i = 0; i < CHARGE_PUFFS; i++) {
			double angle = rnd.nextDouble() * Math.PI * 2;
			double dist = (14 + rnd.nextDouble() * 30) * s;
			double rise = rnd.nextDouble() * 22 * s * p;
			double size = (5 + rnd.nextDouble() * 6) * s;
			double x = feet.getX() + Math.cos(angle) * dist;
			double y = feet.getY() + Math.sin(angle) * dist * SQUASH - rise;
			fillDust(g, x, y, size, (int) (70 + 60 * p));
		}
	}

	//	Sóng chấn động: vòng dẹt nở ra từ chân người ra đòn dọc mặt đất tới chân mục tiêu, để lại vệt bụi
	private void paintWave(Graphics2D g, EffectScene scene, Point2D target, long t) {
		double p = Math.min(1, t / (double) WAVE_MS);
		double s = scene.scale();
		Point2D from = feetOf(scene, scene.origin());
		double x = from.getX() + (target.getX() - from.getX()) * p;
		double y = from.getY() + (target.getY() - from.getY()) * p;
		double r = (16 + 30 * p) * s;

		g.setStroke(new BasicStroke((float) Math.max(1.5, 4 * s * (1 - p * 0.4))));
		g.setColor(new Color(CRACK_GLOW.getRed(), CRACK_GLOW.getGreen(), CRACK_GLOW.getBlue(), (int) (200 * (1 - p * 0.3))));
		g.draw(new Ellipse2D.Double(x - r, y - r * SQUASH, r * 2, r * 2 * SQUASH));
		g.setColor(new Color(DUST_COLOR.getRed(), DUST_COLOR.getGreen(), DUST_COLOR.getBlue(), 110));
		g.fill(new Ellipse2D.Double(x - r * 0.7, y - r * SQUASH * 0.7, r * 1.4, r * 1.4 * SQUASH));

		Random rnd = new Random(t / 50 * 313L + 9);
		for (int i = 0; i < 4; i++) {													//	Bụi bắn lên theo đầu sóng
			fillDust(g, x + (rnd.nextDouble() - 0.5) * r * 1.6, y - rnd.nextDouble() * 12 * s, (4 + rnd.nextDouble() * 5) * s, 120);
		}
	}

	//	Chạm: mặt đất nứt toác dưới chân mục tiêu, đá văng, bụi cuộn lên
	private void paintImpact(Graphics2D g, EffectScene scene, Point2D feet, int index, long t) {
		double s = scene.scale();
		double grow = Math.min(1, t / (double) CRACK_GROW_MS);
		long fadeStart = CRACK_GROW_MS + CRACK_HOLD_MS;
		double fade = t < fadeStart ? 1 : Math.max(0, 1 - (t - fadeStart) / (double) CRACK_FADE_MS);

		for (int i = 0; i < CRACKS; i++) {
			paintCrack(g, feet, s, index * 100 + i, i, grow, fade);
		}
		for (int i = 0; i < ROCKS; i++) {
			paintRock(g, feet, s, index * 100 + i, t);
		}
		for (int i = 0; i < DUST; i++) {
			paintDustCloud(g, feet, s, index * 100 + i, t);
		}
	}

	//	Một vết nứt: đường gấp khúc toả ra từ chân (hướng chia đều + lệch), dài dần theo grow, dẹt theo phối cảnh; nét tối viền sáng đỏ nâu
	private void paintCrack(Graphics2D g, Point2D feet, double s, int seed, int slot, double grow, double fade) {
		if (fade <= 0.01) {
			return;
		}

		Random rnd = new Random(seed * 7919L + 17);
		double angle = (slot + rnd.nextDouble() * 0.6) * Math.PI * 2 / CRACKS;
		double length = (48 + rnd.nextDouble() * 42) * s * grow;
		Path2D.Double path = new Path2D.Double();
		path.moveTo(feet.getX(), feet.getY());
		double x = feet.getX();
		double y = feet.getY();
		for (int i = 1; i <= CRACK_SEGMENTS; i++) {
			double step = length / CRACK_SEGMENTS;
			double wobble = (rnd.nextDouble() - 0.5) * 0.9;
			x += Math.cos(angle + wobble) * step;
			y += Math.sin(angle + wobble) * step * SQUASH;
			path.lineTo(x, y);
		}

		g.setStroke(new BasicStroke((float) Math.max(2, 7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(CRACK_GLOW.getRed(), CRACK_GLOW.getGreen(), CRACK_GLOW.getBlue(), (int) (110 * fade)));
		g.draw(path);
		g.setStroke(new BasicStroke((float) Math.max(1, 3.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(CRACK_DARK.getRed(), CRACK_DARK.getGreen(), CRACK_DARK.getBlue(), (int) (235 * fade)));
		g.draw(path);
	}

	//	Một tảng đá: văng lên theo parabol rồi rơi về mặt đất, xoay nhẹ
	private void paintRock(Graphics2D g, Point2D feet, double s, int seed, long t) {
		Random rnd = new Random(seed * 104729L + 3);
		double delay = rnd.nextDouble() * 120;
		double p = (t - delay) / ROCK_MS;
		if (p < 0 || p > 1) {
			return;
		}

		double side = (rnd.nextDouble() - 0.5) * 2 * 46 * s;
		double apex = (34 + rnd.nextDouble() * 40) * s;
		double size = (3 + rnd.nextDouble() * 4) * s;
		double x = feet.getX() + side * (0.4 + 0.6 * p);
		double y = feet.getY() - apex * 4 * p * (1 - p) + (rnd.nextDouble() - 0.5) * 8 * s;

		Path2D.Double rock = new Path2D.Double();
		double spin = p * (3 + rnd.nextDouble() * 4);
		for (int i = 0; i < 5; i++) {
			double a = spin + i * Math.PI * 2 / 5;
			double r = size * (0.7 + 0.5 * ((i * 37 + seed) % 5) / 5.0);
			double px = x + Math.cos(a) * r;
			double py = y + Math.sin(a) * r;
			if (i == 0) {
				rock.moveTo(px, py);
			} else {
				rock.lineTo(px, py);
			}
		}
		rock.closePath();
		g.setColor(ROCK_COLOR);
		g.fill(rock);
		g.setStroke(new BasicStroke(1f));
		g.setColor(ROCK_LIGHT);
		g.draw(rock);
	}

	//	Bụi cuộn: các búng bụi nở ra, bay lên và tan dần
	private void paintDustCloud(Graphics2D g, Point2D feet, double s, int seed, long t) {
		Random rnd = new Random(seed * 6151L + 29);
		double delay = rnd.nextDouble() * 160;
		double p = (t - delay) / DUST_MS;
		if (p < 0 || p > 1) {
			return;
		}

		double angle = rnd.nextDouble() * Math.PI * 2;
		double dist = (10 + rnd.nextDouble() * 40) * s * (0.5 + p);
		double size = (7 + rnd.nextDouble() * 9) * s * (0.6 + 0.8 * p);
		double x = feet.getX() + Math.cos(angle) * dist;
		double y = feet.getY() + Math.sin(angle) * dist * SQUASH - 26 * s * p * (0.5 + rnd.nextDouble());
		fillDust(g, x, y, size, (int) (150 * (1 - p)));
	}

	private void fillDust(Graphics2D g, double x, double y, double size, int alpha) {
		g.setColor(new Color(DUST_COLOR.getRed(), DUST_COLOR.getGreen(), DUST_COLOR.getBlue(), Math.max(0, Math.min(255, alpha))));
		g.fill(new Ellipse2D.Double(x - size, y - size * 0.8, size * 2, size * 1.6));
	}
}