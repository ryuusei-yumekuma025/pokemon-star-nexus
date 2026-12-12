package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #13
public class RazorWindEffect extends ImpactEffect {

	public RazorWindEffect() {
		super(EffectPalette.NORMAL, 380, 520);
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
		for (int k = 0; k < 2; k++) {
			double pk = f - k * 0.12;
			if (pk <= 0) {
				continue;
			}
			Point2D pos = Fx.arcPoint(o, target, Math.min(1, pk), 20 * s);
			AffineTransform old = g.getTransform();
			g.translate(pos.getX(), pos.getY());
			g.rotate(ang);
			Fx.swish(g, 0, 0, 16 * s, -65, 130, 4.5 * s, palette, 1 - k * 0.3);
			for (int j = 1; j <= 3; j++) {
				Fx.streak(g, -j * 9 * s, -4 * s * j, -j * 9 * s - 8 * s, -4 * s * j, 1.6 * s, palette, 0.6 / j);
				Fx.streak(g, -j * 9 * s, 4 * s * j, -j * 9 * s - 8 * s, 4 * s * j, 1.6 * s, palette, 0.6 / j);
			}
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = -1; k <= 1; k += 2) {
			Fx.swish(g, x, y, 34 * s * (0.6 + 0.6 * Fx.ease(p)), k < 0 ? 40 : 140, 70 * Fx.ease(Math.min(1, p * 2)), 5 * s, palette, a);
		}
		Fx.streak(g, x - 40 * s * Fx.ease(p), y - 30 * s * Fx.ease(p), x + 40 * s * Fx.ease(p), y + 30 * s * Fx.ease(p), 3 * s, palette, a);
		Fx.streak(g, x - 40 * s * Fx.ease(p), y + 30 * s * Fx.ease(p), x + 40 * s * Fx.ease(p), y - 30 * s * Fx.ease(p), 3 * s, palette, a);
		Fx.sparks(g, x, y, 8, 13, p, 26 * s, 10 * s, 2 * s, palette.core());
	}

}
