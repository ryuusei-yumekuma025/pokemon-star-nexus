package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #135
public class SoftBoiledEffect extends ImpactEffect {

	public SoftBoiledEffect() {
		super(EffectPalette.PINK, 200, 1100);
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
		double wob = Math.sin(p * 16) * 0.12;
		AffineTransform old = g.getTransform();
		g.translate(ox, oy - 8 * s);
		g.rotate(wob);
		double sc = Fx.ease(Math.min(1, p * 3));
		g.setColor(Fx.alpha(palette.core(), 0.9 * a));
		g.fill(new Ellipse2D.Double(-16 * s * sc, -22 * s * sc, 32 * s * sc, 44 * s * sc));
		g.setStroke(new BasicStroke((float) (2.4 * s)));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.draw(new Ellipse2D.Double(-16 * s * sc, -22 * s * sc, 32 * s * sc, 44 * s * sc));
		g.setColor(Fx.alpha(palette.mid(), 0.75 * a));
		g.fill(new Ellipse2D.Double(-7 * s * sc, -6 * s * sc, 14 * s * sc, 14 * s * sc));
		g.setTransform(old);
		Fx.glow(g, ox, oy - 8 * s, 46 * s, palette.core(), palette.mid(), 0.4 * a);
		Random rnd = new Random(135);
		for (int i = 0; i < 5; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.heart(g, ox + (rnd.nextDouble() - 0.5) * 56 * s, oy - 20 * s - 50 * s * q, (4 + rnd.nextDouble() * 3) * s, palette.bright(), palette.mid(), Math.sin(Math.PI * q));
		}
	}

}
