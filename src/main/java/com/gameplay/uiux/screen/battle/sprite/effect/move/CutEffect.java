package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #15
public class CutEffect extends ImpactEffect {

	public CutEffect() {
		super(EffectPalette.NORMAL, 90, 520);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 2; k++) {
			double prog = Fx.clamp(p * 2.8 - k * 0.5);
			if (prog <= 0) {
				continue;
			}
			double e = Fx.ease(prog);
			double sx = (k == 0) ? x - 38 * s : x + 38 * s;
			double sy = y - 38 * s;
			double ex = (k == 0) ? x + 38 * s : x - 38 * s;
			double ey = y + 38 * s;
			double a = (1 - p) + (prog < 1 ? 0.3 : 0);
			Fx.streak(g, sx, sy, sx + (ex - sx) * e, sy + (ey - sy) * e, 5 * s, palette, a);
		}
		if (p > 0.55) {
			double q = (p - 0.55) / 0.45;
			Fx.glow(g, x, y, 30 * s, palette.core(), palette.bright(), 0.7 * (1 - q));
			Fx.sparks(g, x, y, 10, 15, q, 28 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
