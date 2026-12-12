package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #4
public class CometPunchEffect extends ImpactEffect {

	public CometPunchEffect() {
		super(EffectPalette.NORMAL, 100, 620);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double[] angles = {-2.4, -0.8, 2.5, 0.9};
		for (int k = 0; k < 4; k++) {
			double lt = p - k * 0.17;
			if (lt < 0 || lt > 0.3) {
				continue;
			}
			double q = lt / 0.3;
			double e = Fx.ease(Math.min(1, q * 2));
			double dx = Math.cos(angles[k]) * 54 * s * (1 - e);
			double dy = Math.sin(angles[k]) * 54 * s * (1 - e);
			Fx.streak(g, x + dx * 2.0, y + dy * 2.0, x + dx, y + dy, 3 * s, palette, 1 - q);
			Fx.fist(g, x + dx, y + dy, 0.95 * s, palette, 1 - q * 0.7, Math.atan2(-dy, -dx) + Math.PI / 2);
			if (q > 0.4) {
				double w = (q - 0.4) / 0.6;
				Fx.star(g, x + Math.cos(angles[k]) * 8 * s, y + Math.sin(angles[k]) * 8 * s, 18 * s * (0.5 + 0.5 * w), 6, palette.mid(), palette.bright(), 1 - w);
			}
		}
	}

}
