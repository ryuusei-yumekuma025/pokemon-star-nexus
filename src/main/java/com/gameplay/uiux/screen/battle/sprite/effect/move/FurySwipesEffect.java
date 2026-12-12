package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #154
public class FurySwipesEffect extends ImpactEffect {

	public FurySwipesEffect() {
		super(EffectPalette.NORMAL, 120, 820);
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
		double[][] sw = {{-0.9, -34, -20, 0}, {0.6, 30, -26, 6}, {-0.3, -24, 4, -4}, {1.0, 36, 8, 8}};
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp((p - k * 0.18) / 0.3);
			if (q <= 0 || q >= 1.4) {
				continue;
			}
			double ang = sw[k][0];
			double reach = 44 * s * Fx.ease(Math.min(1, q));
			double fa = 1 - Fx.clamp((q - 0.6) / 0.8);
			for (int c = -1; c <= 1; c++) {
				double ox = x + sw[k][1] * s * 0.3 + c * 6 * s;
				double oy = y + sw[k][2] * s * 0.3 - c * 4 * s;
				double dx = Math.cos(ang) * reach;
				double dy = Math.sin(ang) * reach;
				Fx.streak(g, ox - dx * 0.5, oy - dy * 0.5, ox + dx * 0.5, oy + dy * 0.5, (3.4 - Math.abs(c)) * s, palette, 0.9 * fa);
			}
			Fx.sparks(g, x + sw[k][1] * s * 0.3, y + sw[k][2] * s * 0.3, 4, 154 + k, Fx.clamp(q), 18 * s, 8 * s, 1.6 * s, palette.core());
		}
		Fx.glow(g, x, y, 34 * s, palette.core(), palette.mid(), 0.3 * (1 - p));
	}

}
