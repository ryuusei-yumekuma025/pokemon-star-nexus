package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Tia liên tục từ miệng tới mục tiêu: dài ra rồi giữ và mờ dần; có thể lượn sóng (SINE) hoặc răng cưa kiểu sét (JAGGED)
public class BeamEffect extends ArchetypeEffect {

	public enum Wiggle {NONE, SINE, JAGGED}

	private static final long FLIGHT_MS = 260;
	private static final long IMPACT_MS = 520;
	private static final int SEGMENTS = 26;

	private final double width;
	private final Wiggle wiggle;

	public BeamEffect(EffectPalette palette, double width, Wiggle wiggle) {
		super(palette);
		this.width = width;
		this.wiggle = wiggle;
	}

	@Override
	protected long flightMs() {
		return FLIGHT_MS;
	}

	@Override
	protected long impactMs() {
		return IMPACT_MS;
	}

	private void drawBeam(Graphics2D g, EffectScene scene, Point2D target, double extent, double fade, long clock) {
		double s = scene.scale();
		Point2D o = scene.origin();
		double dx = target.getX() - o.getX();
		double dy = target.getY() - o.getY();
		double len = Math.hypot(dx, dy);
		if (len < 1 || extent <= 0) {
			return;
		}
		double nx = -dy / len;
		double ny = dx / len;
		Random rnd = new Random(clock / 45);									//	Răng cưa nhấp nháy theo nhịp

		Path2D.Double path = new Path2D.Double();
		for (int i = 0; i <= SEGMENTS; i++) {
			double f = extent * i / SEGMENTS;
			double env = Math.sin(Math.PI * i / SEGMENTS);					//	Hai đầu đứng yên
			double off = switch (wiggle) {
				case NONE -> 0;
				case SINE -> Math.sin(i * 0.9 - clock * 0.018) * 7 * s * width * env;
				case JAGGED -> (rnd.nextDouble() - 0.5) * 22 * s * width * env;
			};
			double px = o.getX() + dx * f + nx * off;
			double py = o.getY() + dy * f + ny * off;
			if (i == 0) {
				path.moveTo(px, py);
			} else {
				path.lineTo(px, py);
			}
		}

		g.setStroke(new BasicStroke((float) (13 * s * width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.30 * fade));
		g.draw(path);
		g.setStroke(new BasicStroke((float) (7 * s * width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.75 * fade));
		g.draw(path);
		g.setStroke(new BasicStroke((float) (3 * s * width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), fade));
		g.draw(path);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		drawBeam(g, scene, target, Fx.ease(t / (double) FLIGHT_MS), 1, t);
		Point2D tip = Fx.lerp(scene.origin(), target, Fx.ease(t / (double) FLIGHT_MS));
		Fx.glow(g, tip.getX(), tip.getY(), 14 * scene.scale() * width, palette.core(), palette.bright(), 0.9);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = Fx.clamp(t / (double) IMPACT_MS);
		double fade = p < 0.55 ? 1 : 1 - (p - 0.55) / 0.45;
		drawBeam(g, scene, target, 1, fade, FLIGHT_MS + t);
		double x = target.getX();
		double y = target.getY();
		Fx.glow(g, x, y, 30 * s * width * (0.8 + 0.4 * Math.sin(t * 0.03)), palette.core(), palette.bright(), 0.9 * fade);
		Fx.ring(g, x, y, 36 * s * width * Fx.ease(p), 3 * s, palette.bright(), 0.8 * (1 - p), 0.45);
		Fx.sparks(g, x, y, 8, 31 + index, p, 28 * s, 10 * s, 2 * s, palette.core());
	}
}
