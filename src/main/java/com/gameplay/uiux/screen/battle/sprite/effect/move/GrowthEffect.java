package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #74
public class GrowthEffect extends ImpactEffect {

	public GrowthEffect() {
		super(EffectPalette.GRASS, 200, 1200);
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
		double gy = oy + 24 * s;
		Fx.ring(g, ox, gy, 44 * s * Fx.ease(Math.min(1, p * 2)), 3 * s, palette.bright(), 0.7 * a, 0.3);
		for (int i = -3; i <= 3; i++) {
			double q = Fx.clamp((p - 0.06 * Math.abs(i)) / 0.45);
			double h = (30 + (3 - Math.abs(i)) * 9) * s * Fx.ease(q);
			double bx = ox + i * 12 * s;
			Path2D.Double stem = new Path2D.Double();
			stem.moveTo(bx, gy);
			stem.quadTo(bx + Math.sin(p * 6 + i) * 5 * s, gy - h * 0.5, bx + i * 1.5 * s, gy - h);
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.95 * a));
			g.draw(stem);
			for (int side = -1; side <= 1; side += 2) {
				AffineTransform old = g.getTransform();
				g.translate(bx + i * 1.5 * s, gy - h);
				g.rotate(side * 0.9);
				g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
				g.fill(new Ellipse2D.Double(-3 * s * q, -9 * s * q, 6 * s * q, 12 * s * q));
				g.setTransform(old);
			}
		}
		Fx.glow(g, ox, oy, 46 * s, palette.core(), palette.mid(), 0.3 * a);
		Random rnd = new Random(74);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			Fx.star(g, ox + (rnd.nextDouble() - 0.5) * 70 * s, oy - 30 * s * q, 3 * s, 4, Color.WHITE, palette.bright(), Math.sin(Math.PI * Math.min(1, q)));
		}
	}

}
