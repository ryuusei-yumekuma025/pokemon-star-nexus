package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #185
public class FeintAttackEffect extends ImpactEffect {

	public FeintAttackEffect() {
		super(EffectPalette.DARK, 150, 900);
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
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		double first = Fx.clamp(p / 0.2);
		double fa1 = Fx.clamp(1 - (p - 0.2) / 0.2);
		if (first > 0 && fa1 > 0) {
			Fx.streak(g, x - 40 * s, y - 40 * s, x - 40 * s + 70 * s * Fx.ease(first), y - 40 * s + 70 * s * Fx.ease(first), 3 * s, palette, 0.5 * fa1);
		}
		double sec = Fx.clamp((p - 0.3) / 0.2);
		if (sec > 0) {
			double fa2 = 1 - Fx.clamp((p - 0.5) / 0.4);
			double e = Fx.ease(sec);
			Fx.glow(g, x - 30 * s * (1 - e) + 26 * s, y + 6 * s, 26 * s, Color.BLACK, palette.mid(), 0.6 * fa2);
			for (int c = -1; c <= 1; c++) {
				Fx.streak(g, x + 50 * s - 100 * s * e + c * 3 * s, y - 36 * s + c * 6 * s, x + 50 * s - 4 * s + c * 3 * s - 60 * s * e, y + 40 * s + c * 6 * s, (3 - Math.abs(c) * 0.8) * s, palette, 0.9 * fa2);
			}
		}
		if (p > 0.4) {
			double q = (p - 0.4) / 0.6;
			Fx.star(g, x, y, 30 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 7, palette.bright(), palette.mid(), a);
			Fx.ring(g, x, y, 42 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.bright(), 0.8 * (1 - q), 0.55);
			Fx.sparks(g, x, y, 8, 185, q, 30 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
