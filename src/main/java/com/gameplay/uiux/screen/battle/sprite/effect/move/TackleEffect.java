package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #33
public class TackleEffect extends ImpactEffect {

	public TackleEffect() {
		super(EffectPalette.NORMAL, 120, 520);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Random rnd = new Random(330 + index);
		for (int k = 0; k < 7; k++) {
			double oy = (rnd.nextDouble() - 0.5) * 44 * s;
			double len = (30 + rnd.nextDouble() * 24) * s;
			double e = Fx.ease(Math.min(1, p * 2));
			Fx.streak(g, x + 70 * s - 60 * s * e + len, y + oy - 20 * s * (1 - e), x + 70 * s - 60 * s * e, y + oy - 20 * s * (1 - e), 2 * s, palette, a);
		}
		if (p > 0.25) {
			double q = (p - 0.25) / 0.75;
			for (int k = 0; k < 5; k++) {
				double ang = Math.PI * 2 * k / 5;
				Fx.glow(g, x + Math.cos(ang) * 20 * s * Fx.ease(q), y + Math.sin(ang) * 14 * s * Fx.ease(q), 13 * s, palette.core(), palette.mid(), 0.6 * (1 - q));
			}
			Fx.star(g, x, y, 22 * s * (0.5 + 0.6 * Fx.ease(q)), 7, palette.mid(), palette.bright(), 1 - q);
		}
	}

}
