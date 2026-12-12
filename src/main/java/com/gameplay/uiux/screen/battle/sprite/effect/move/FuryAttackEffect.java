package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #31
public class FuryAttackEffect extends ImpactEffect {

	public FuryAttackEffect() {
		super(EffectPalette.NORMAL, 100, 720);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Random rnd = new Random(310 + index);
		for (int k = 0; k < 6; k++) {
			double lt = p - k * 0.1;
			double ang = rnd.nextDouble() * Math.PI * 2;
			double ox = (rnd.nextDouble() - 0.5) * 30 * s;
			double oy = (rnd.nextDouble() - 0.5) * 30 * s;
			if (lt < 0 || lt > 0.22) {
				continue;
			}
			double q = lt / 0.22;
			double e = Fx.ease(Math.min(1, q * 2));
			double sx = x + ox + Math.cos(ang) * 30 * s * (1 - e);
			double sy = y + oy + Math.sin(ang) * 30 * s * (1 - e);
			Fx.streak(g, sx + Math.cos(ang) * 14 * s, sy + Math.sin(ang) * 14 * s, sx, sy, 2.6 * s, palette, 1 - q);
			if (q > 0.4) {
				double w = (q - 0.4) / 0.6;
				Fx.star(g, x + ox, y + oy, 14 * s * (0.5 + 0.5 * w), 6, palette.mid(), palette.bright(), 1 - w);
			}
		}
	}

}
