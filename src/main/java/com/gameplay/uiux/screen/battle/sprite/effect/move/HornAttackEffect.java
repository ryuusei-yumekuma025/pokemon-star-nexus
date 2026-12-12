package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #30
public class HornAttackEffect extends ImpactEffect {

	public HornAttackEffect() {
		super(EffectPalette.NORMAL, 110, 580);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.25));
		double a = p < 0.55 ? 1 : 1 - (p - 0.55) / 0.45;
		double tx = x - 30 * s + 30 * s * e;
		double ty = y + 30 * s - 30 * s * e;
		AffineTransform old = g.getTransform();
		g.translate(tx, ty);
		g.rotate(-Math.PI / 4);
		int[] xs = {(int) (-30 * s), (int) (-30 * s), (int) (6 * s)};
		int[] ys = {(int) (-7 * s), (int) (7 * s), 0};
		g.setColor(Fx.alpha(palette.bright(), a));
		g.fillPolygon(xs, ys, 3);
		g.setStroke(new BasicStroke((float) (1.8 * s)));
		g.setColor(Fx.alpha(palette.mid(), a));
		g.drawPolygon(xs, ys, 3);
		g.setTransform(old);
		if (p > 0.22) {
			double q = (p - 0.22) / 0.78;
			Fx.ring(g, x, y, 28 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
			Fx.sparks(g, x, y, 10, 30, q, 24 * s, 14 * s, 2 * s, palette.core());
			Fx.glow(g, x, y, 24 * s, palette.core(), palette.bright(), 0.6 * (1 - q));
		}
	}

}
