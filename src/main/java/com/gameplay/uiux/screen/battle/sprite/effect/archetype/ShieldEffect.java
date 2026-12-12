package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Giáp / khiên quanh chính người dùng (Harden, Barrier, Protect, Detect...): vòm kính, các mảnh giáp khép lại, hoặc các vòng quay quanh người
public class ShieldEffect extends ArchetypeEffect {

	public enum Style {DOME, PLATES, RINGS}

	private static final long FLIGHT_MS = 200;
	private static final long IMPACT_MS = 900;
	private static final int PLATE_COUNT = 6;

	private final Style style;
	private final double size;

	public ShieldEffect(EffectPalette palette, Style style, double size) {
		super(palette);
		this.style = style;
		this.size = size;
	}

	@Override
	protected long flightMs() {
		return FLIGHT_MS;
	}

	@Override
	protected long impactMs() {
		return IMPACT_MS;
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	//	Vẽ quanh người dùng, bỏ qua mục tiêu
	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		long t = elapsedMs - launch;
		double s = scene.scale() * size;
		double p = Fx.clamp(t / (double) (FLIGHT_MS + IMPACT_MS));
		double build = Fx.ease(Math.min(1, t / 320.0));
		double fade = p < 0.72 ? 1 : 1 - (p - 0.72) / 0.28;
		double x = scene.origin().getX();
		double y = scene.origin().getY() - 8 * scene.scale();

		Fx.glow(g, x, y + 24 * s, 46 * s, palette.core(), palette.mid(), 0.3 * build * fade);			//	Quầng dưới chân
		switch (style) {
			case DOME -> paintDome(g, x, y, s, t, build, fade);
			case PLATES -> paintPlates(g, x, y, s, t, build, fade);
			case RINGS -> paintRings(g, x, y, s, t, build, fade);
		}
		paintTwinkles(g, x, y, s, t, build * fade);
	}

	//	Vòm kính: thân trong suốt sáng dần ra rìa, viền bóng và vệt phản chiếu cong
	private void paintDome(Graphics2D g, double x, double y, double s, long t, double build, double fade) {
		double rx = 46 * s * build;
		double ry = 54 * s * build;
		if (rx < 2) {
			return;
		}

		Ellipse2D dome = new Ellipse2D.Double(x - rx, y - ry, rx * 2, ry * 2);
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x - rx * 0.25, y - ry * 0.3), (float) Math.max(rx, ry) * 1.3f,
				new float[]{0f, 0.65f, 1f},
				new Color[]{Fx.alpha(palette.core(), 0.10 * fade), Fx.alpha(palette.bright(), 0.18 * fade), Fx.alpha(palette.mid(), 0.50 * fade)}));
		g.fill(dome);

		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.85 * fade));
		g.draw(dome);
		g.setStroke(new BasicStroke((float) (1.2 * s)));
		g.setColor(Fx.alpha(palette.core(), fade));
		g.draw(dome);

		g.setStroke(new BasicStroke((float) (3.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.8 * fade));
		g.draw(new Arc2D.Double(x - rx * 0.78, y - ry * 0.78, rx * 1.56, ry * 1.56, 110, 55, Arc2D.OPEN));		//	Vệt sáng trên trái
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Arc2D.Double(x - rx * 0.78, y - ry * 0.78, rx * 1.56, ry * 1.56, 82, 14, Arc2D.OPEN));
	}

	//	Mảnh giáp: sáu cung từ ngoài khép dần vào quanh người rồi loé một vòng khi khoá lại
	private void paintPlates(Graphics2D g, double x, double y, double s, long t, double build, double fade) {
		double r = (92 - 52 * build) * s;
		double slice = 360.0 / PLATE_COUNT;
		double spin = (1 - build) * 40;
		for (int i = 0; i < PLATE_COUNT; i++) {
			double start = i * slice + spin + 4;
			Arc2D.Double plate = new Arc2D.Double(x - r, y - r * 1.12, r * 2, r * 2.24, start, slice - 8, Arc2D.OPEN);
			g.setStroke(new BasicStroke((float) (8 * s), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * fade * (0.3 + 0.7 * build)));
			g.draw(plate);
			g.setStroke(new BasicStroke((float) (3.4 * s), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * fade * (0.3 + 0.7 * build)));
			g.draw(plate);
		}

		double lock = Fx.clamp((t - 320) / 380.0);
		if (lock > 0 && lock < 1) {
			Fx.ring(g, x, y, 52 * s + 22 * s * lock, 3 * s * (1 - lock) + 0.8, palette.core(), 0.9 * (1 - lock) * fade, 1.12);
		}
	}

	//	Ba vòng nghiêng khác nhau quay quanh người như quỹ đạo bảo vệ
	private void paintRings(Graphics2D g, double x, double y, double s, long t, double build, double fade) {
		AffineTransform old = g.getTransform();
		for (int i = 0; i < 3; i++) {
			double tilt = Math.PI / 3 * i + t * 0.0022 * (i % 2 == 0 ? 1 : -1);
			g.setTransform(old);
			g.translate(x, y);
			g.rotate(tilt);
			double rx = 50 * s * build;
			double ry = 15 * s * build;
			g.setStroke(new BasicStroke((float) (4.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.55 * fade));
			g.draw(new Ellipse2D.Double(-rx, -ry, rx * 2, ry * 2));
			g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * fade));
			g.draw(new Ellipse2D.Double(-rx, -ry, rx * 2, ry * 2));
			double a = t * 0.006 * (i % 2 == 0 ? 1 : -1) + i * 2;							//	Hạt sáng chạy trên vòng
			Fx.glow(g, Math.cos(a) * rx, Math.sin(a) * ry, 7 * s, palette.core(), palette.bright(), 0.9 * fade * build);
		}
		g.setTransform(old);
	}

	private void paintTwinkles(Graphics2D g, double x, double y, double s, long t, double a) {
		Random rnd = new Random(37);
		for (int i = 0; i < 6; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double dist = (28 + rnd.nextDouble() * 24) * s;
			double tw = 0.5 + 0.5 * Math.sin(t * 0.008 + i * 1.9);
			Fx.star(g, x + Math.cos(ang) * dist, y + Math.sin(ang) * dist * 1.1, 4 * s * tw, 4, palette.core(), palette.bright(), 0.9 * a);
		}
	}
}
