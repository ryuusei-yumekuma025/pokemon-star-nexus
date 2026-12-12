package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #37
public class ThrashEffect extends ImpactEffect {

	public ThrashEffect() {
		super(EffectPalette.NORMAL, 100, 860);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Random rnd = new Random(370 + index);
		for (int k = 0; k < 6; k++) {
			double lt = p - k * 0.12;
			double ang = rnd.nextDouble() * Math.PI;
			double ox = (rnd.nextDouble() - 0.5) * 24 * s;
			double oy = (rnd.nextDouble() - 0.5) * 24 * s;
			if (lt < 0 || lt > 0.24) {
				continue;
			}
			double q = lt / 0.24;
			double e = Fx.ease(Math.min(1, q * 2));
			double len = 38 * s;
			double dx = Math.cos(ang) * len;
			double dy = Math.sin(ang) * len;
			Fx.streak(g, x + ox - dx, y + oy - dy, x + ox - dx + 2 * dx * e, y + oy - dy + 2 * dy * e, 4 * s * (1 - q) + 1, palette, 1 - q * 0.8);
			if (q > 0.45) {
				double w = (q - 0.45) / 0.55;
				Fx.star(g, x + ox, y + oy, 16 * s * (0.5 + 0.5 * w), 6, palette.mid(), palette.bright(), 1 - w);
			}
		}
		double shake = Math.sin(p * 60) * 3 * s * (1 - p);
		Fx.glow(g, x + shake, y, 32 * s, palette.core(), palette.mid(), 0.3 * (1 - p));
	}

}
