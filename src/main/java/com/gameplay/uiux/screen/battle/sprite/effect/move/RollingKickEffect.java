package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #27
public class RollingKickEffect extends ImpactEffect {

	public RollingKickEffect() {
		super(EffectPalette.FIGHTING, 100, 680);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
		double spin = p * 700;
		for (int k = 0; k < 2; k++) {
			Fx.swish(g, x, y, 36 * s, spin + k * 180, 120, 8 * s, palette, a);
			Fx.swish(g, x, y, 26 * s, spin + k * 180 + 20, 80, 3.5 * s, palette, a);
		}
		Fx.glow(g, x, y, 30 * s, palette.core(), palette.mid(), 0.45 * a);
		if (p > 0.55) {
			double q = (p - 0.55) / 0.45;
			Fx.star(g, x, y, 26 * s * (0.5 + 0.6 * Fx.ease(q)), 7, palette.mid(), palette.bright(), 1 - q);
		}
	}

}
