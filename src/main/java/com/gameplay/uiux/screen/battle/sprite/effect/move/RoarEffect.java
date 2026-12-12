package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #46
public class RoarEffect extends ImpactEffect {

	public RoarEffect() {
		super(EffectPalette.NORMAL, 360, 900);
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
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		AffineTransform old = g.getTransform();
		g.translate(o.getX(), o.getY());
		g.rotate(ang);
		double len = Point2D.distance(o.getX(), o.getY(), x, y);
		for (int k = 0; k < 5; k++) {
			double pk = f - k * 0.1;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			double r = (14 + 40 * pk) * s;
			Fx.swish(g, len * pk, 0, r, -50, 100, 6 * s * (1 - pk * 0.5), palette, Math.sin(Math.PI * pk));
		}
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		double shake = Math.sin(p * 70) * 4 * s * (1 - p);
		for (int k = 0; k < 4; k++) {
			double u = Fx.clamp(p * 1.6 - k * 0.2);
			Fx.ring(g, x + shake, y, (20 + 60 * Fx.ease(u)) * s, 6 * s * (1 - u) + 1, palette.bright(), 0.8 * (1 - u), 0.55);
		}
		Fx.glow(g, x + shake, y, 50 * s, palette.core(), palette.mid(), 0.35 * a);
		for (int k = 0; k < 10; k++) {
			double ang = Math.PI * 2 * k / 10;
			Fx.streak(g, x + Math.cos(ang) * 26 * s, y + Math.sin(ang) * 20 * s, x + Math.cos(ang) * (26 + 30 * Fx.ease(p)) * s, y + Math.sin(ang) * (20 + 22 * Fx.ease(p)) * s, 2 * s, palette, a * 0.7);
		}
	}

}
