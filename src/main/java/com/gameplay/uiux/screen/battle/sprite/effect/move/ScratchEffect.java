package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #10
public class ScratchEffect extends ImpactEffect {

	public ScratchEffect() {
		super(EffectPalette.NORMAL, 90, 500);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 3; k++) {
			double prog = Fx.clamp(p * 2.6 - k * 0.25);
			if (prog <= 0) {
				continue;
			}
			double x0 = x - 30 * s + k * 17 * s;
			double y0 = y - 34 * s;
			double e = Fx.ease(prog);
			double a = (1 - p) + (prog < 1 ? 0.25 : 0);
			Fx.streak(g, x0, y0, x0 + 38 * s * e, y0 + 68 * s * e, 4 * s * (1 - 0.5 * e) + 1, palette, a);
		}
		Fx.glow(g, x, y, 28 * s, palette.core(), palette.mid(), 0.4 * (1 - p));
		if (p > 0.45) {
			Fx.sparks(g, x, y, 8, 10, (p - 0.45) / 0.55, 26 * s, 10 * s, 2 * s, palette.core());
		}
	}

}
