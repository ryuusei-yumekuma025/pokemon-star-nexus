package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #150
public class SplashEffect extends ImpactEffect {

	public SplashEffect() {
		super(EffectPalette.WATER, 200, 1000);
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
		Random rnd = new Random(150);
		for (int i = 0; i < 7; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.3) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double dir = (i % 2 == 0 ? 1 : -1);
			double dx = dir * (8 + rnd.nextDouble() * 34) * s * q;
			double dy = -(40 + rnd.nextDouble() * 22) * s * 4 * q * (1 - q);
			double r = (2.6 + rnd.nextDouble() * 2.4) * s;
			g.setColor(Fx.alpha(palette.bright(), 0.95 * (1 - q * 0.4)));
			g.fill(new Ellipse2D.Double(ox + dx - r, oy + 22 * s + dy - r, r * 2, r * 2.4));
			g.setColor(Fx.alpha(palette.core(), 0.9));
			g.fill(new Ellipse2D.Double(ox + dx - r * 0.4, oy + 22 * s + dy - r * 0.6, r * 0.6, r * 0.6));
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.2);
			Fx.ring(g, ox, oy + 24 * s, 8 * s + 36 * s * Fx.ease(q), 2.6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.32);
		}
		Fx.glow(g, ox, oy + 20 * s, 30 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
