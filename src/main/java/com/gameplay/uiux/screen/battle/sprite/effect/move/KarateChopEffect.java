package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #2
public class KarateChopEffect extends ImpactEffect {

	public KarateChopEffect() {
		super(EffectPalette.FIGHTING, 100, 460);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.25));
		double top = y - 72 * s;
		double by = top + (y - top) * e;
		double fade = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		Fx.streak(g, x, top, x, by, 6 * s, palette, fade);
		if (p > 0.22) {
			double q = (p - 0.22) / 0.78;
			Fx.streak(g, x - 30 * s * Fx.ease(q * 2), y, x + 30 * s * Fx.ease(q * 2), y, 3 * s, palette, 1 - q);
			Fx.ring(g, x, y + 6 * s, 36 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.35);
			Fx.sparks(g, x, y, 9, 5, q, 24 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
