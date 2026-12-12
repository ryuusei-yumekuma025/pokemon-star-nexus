package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #97
public class AgilityEffect extends ImpactEffect {

	public AgilityEffect() {
		super(EffectPalette.FLYING, 200, 900);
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
		Random rnd = new Random(97);
		for (int i = 0; i < 14; i++) {
			double yy = oy + (rnd.nextDouble() - 0.5) * 64 * s;
			double q = Fx.clamp((p * 1.5 - rnd.nextDouble() * 0.5));
			if (q <= 0 || q >= 1) {
				continue;
			}
			double len = (30 + rnd.nextDouble() * 50) * s;
			double xx = ox + 56 * s - 130 * s * q;
			Fx.streak(g, xx, yy, xx + len, yy, (1.6 + rnd.nextDouble() * 2) * s, palette, 0.85 * Math.sin(Math.PI * q));
		}
		for (int k = 1; k <= 3; k++) {
			g.setColor(Fx.alpha(palette.bright(), 0.2 * a / k));
			g.fill(new Ellipse2D.Double(ox - 13 * s + k * 14 * s * Math.sin(p * 6), oy - 26 * s, 26 * s, 48 * s));
		}
		Fx.glow(g, ox, oy, 38 * s, palette.core(), palette.mid(), 0.3 * a);
		for (int i = 0; i < 4; i++) {
			double q = Fx.clamp((p * 1.6 - i * 0.15));
			Fx.ring(g, ox, oy + 22 * s, 12 * s + 38 * s * Fx.ease(q), 2.2 * s * (1 - q) + 0.8, palette.bright(), 0.6 * (1 - q), 0.3);
		}
	}

}
