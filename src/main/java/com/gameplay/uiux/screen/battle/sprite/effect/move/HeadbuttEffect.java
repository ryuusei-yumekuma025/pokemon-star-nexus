package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #29
public class HeadbuttEffect extends ImpactEffect {

	public HeadbuttEffect() {
		super(EffectPalette.NORMAL, 110, 620);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = 0; k < 3; k++) {
			double w = Fx.clamp(p * 1.5 - k * 0.15);
			Fx.swish(g, x, y + 14 * s, (14 + 40 * Fx.ease(w)) * s, 0, 180, 5 * s * (1 - w) + 1, palette, 0.9 * (1 - w));
		}
		Fx.star(g, x, y, 30 * s * (0.5 + 0.6 * Fx.ease(Math.min(1, p * 2))), 8, palette.mid(), palette.bright(), a);
		for (int k = 0; k < 3; k++) {
			double ang = p * 9 + k * Math.PI * 2 / 3;
			Fx.star(g, x + Math.cos(ang) * 22 * s, y - 34 * s + Math.sin(ang) * 7 * s, 7 * s, 5, palette.bright(), palette.core(), Math.min(1, p * 4) * a);
		}
	}

}
