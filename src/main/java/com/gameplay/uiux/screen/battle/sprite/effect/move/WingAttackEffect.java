package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #17
public class WingAttackEffect extends ImpactEffect {

	public WingAttackEffect() {
		super(EffectPalette.FLYING, 110, 620);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.35));
		double a = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.5;
		for (int k = -1; k <= 1; k += 2) {
			double start = (k < 0) ? 200 : -20;
			double ext = (k < 0) ? -110 * e : 110 * e;
			Fx.swish(g, x, y + 10 * s, 38 * s, start, ext, 9 * s, palette, a);
			Fx.swish(g, x, y + 10 * s, 28 * s, start, ext * 0.85, 4 * s, palette, a * 0.8);
		}
		Random rnd = new Random(170 + index);
		for (int k = 0; k < 8; k++) {
			double px = x + (rnd.nextDouble() - 0.5) * 70 * s;
			double py = y - 20 * s + p * (30 + rnd.nextDouble() * 40) * s;
			AffineTransform old = g.getTransform();
			g.translate(px, py);
			g.rotate(p * 4 + k);
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - p)));
			g.fill(new Ellipse2D.Double(-6 * s, -2 * s, 12 * s, 4 * s));
			g.setTransform(old);
		}
	}

}
