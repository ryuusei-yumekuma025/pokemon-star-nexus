package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #11
public class ViseGripEffect extends ImpactEffect {

	public ViseGripEffect() {
		super(EffectPalette.NORMAL, 100, 600);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double close = Fx.ease(Math.min(1, p / 0.3));
		double d = 64 * s - 42 * s * close;
		double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
		Fx.swish(g, x - d, y, 30 * s, -58, 116, 6 * s, palette, a);
		Fx.swish(g, x + d, y, 30 * s, 122, 116, 6 * s, palette, a);
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			for (int k = -1; k <= 1; k += 2) {
				Fx.streak(g, x + k * 10 * s, y - 20 * s, x + k * 4 * s, y - 8 * s, 2 * s, palette, 1 - q);
				Fx.streak(g, x + k * 10 * s, y + 20 * s, x + k * 4 * s, y + 8 * s, 2 * s, palette, 1 - q);
			}
			Fx.star(g, x, y, 22 * s * (0.5 + 0.6 * Fx.ease(q)), 8, palette.mid(), palette.bright(), 1 - q);
		}
	}

}
