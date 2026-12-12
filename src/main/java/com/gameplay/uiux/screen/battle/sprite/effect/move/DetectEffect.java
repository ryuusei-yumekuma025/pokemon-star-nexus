package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #197
public class DetectEffect extends ImpactEffect {

	public DetectEffect() {
		super(EffectPalette.FIGHTING, 200, 1000);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		double lock = Fx.ease(Math.min(1, p * 2));
		double r = (58 - 14 * lock) * s;
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(new Ellipse2D.Double(ox - r, oy - r, r * 2, r * 2));
		g.draw(new Ellipse2D.Double(ox - r * 0.55, oy - r * 0.55, r * 1.1, r * 1.1));
		for (int i = 0; i < 4; i++) {
			double ang = Math.PI / 2 * i + Math.PI / 4;
			double bx = ox + Math.cos(ang) * (r + 4 * s);
			double by = oy + Math.sin(ang) * (r + 4 * s);
			AffineTransform old = g.getTransform();
			g.translate(bx, by);
			g.rotate(ang);
			g.setColor(Fx.alpha(palette.core(), a));
			g.draw(new Line2D.Double(0, -6 * s, 0, 6 * s));
			g.draw(new Line2D.Double(0, -6 * s, 8 * s * lock, -6 * s));
			g.draw(new Line2D.Double(0, 6 * s, 8 * s * lock, 6 * s));
			g.setTransform(old);
		}
		double sweep = p * 6;
		g.setPaint(new GradientPaint((float) ox, (float) oy, Fx.alpha(palette.core(), 0.0), (float) (ox + Math.cos(sweep) * r), (float) (oy + Math.sin(sweep) * r), Fx.alpha(palette.core(), 0.8 * a)));
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(ox, oy, ox + Math.cos(sweep) * r * 0.95, oy + Math.sin(sweep) * r * 0.95));
		double ping = Fx.clamp((p - 0.5) / 0.4);
		if (ping > 0 && ping < 1) {
			Fx.ring(g, ox, oy, 10 * s + 50 * s * ping, 3 * s * (1 - ping) + 1, palette.core(), 0.9 * (1 - ping), 1);
		}
		Fx.glow(g, ox, oy, 8 * s, Color.WHITE, palette.core(), 0.9 * a);
	}

}
