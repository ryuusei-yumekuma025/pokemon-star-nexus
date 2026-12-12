package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #183
public class MachPunchEffect extends ImpactEffect {

	public MachPunchEffect() {
		super(EffectPalette.FIGHTING, 90, 520);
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
		double e = Fx.ease(Math.min(1, p / 0.15));
		double a = 1 - Fx.clamp((p - 0.35) / 0.65);
		for (int k = 0; k < 5; k++) {
			double ay = y + (k - 2) * 7 * s;
			Fx.streak(g, x - 80 * s * (1 - e) - 60 * s, ay, x - 8 * s, ay, (2.8 - Math.abs(k - 2) * 0.5) * s, palette, 0.7 * (1 - p * 1.6));
		}
		if (p < 0.4) {
			Fx.fist(g, x - 20 * s * (1 - e), y, 1.3 * s, palette, 1 - Math.max(0, (p - 0.25) / 0.15), 0);
		}
		if (p > 0.12) {
			double q = (p - 0.12) / 0.88;
			Fx.star(g, x, y, 24 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 8, palette.bright(), palette.mid(), a);
			Fx.ring(g, x, y, 34 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.8);
		}
	}

}
