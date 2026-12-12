package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #35
public class WrapEffect extends ImpactEffect {

	public WrapEffect() {
		super(EffectPalette.NORMAL, 140, 800);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double grow = Fx.clamp(p / 0.45);
		double a = p < 0.75 ? 1 : 1 - (p - 0.75) / 0.25;
		double squeeze = 1 - 0.35 * Fx.ease(Math.max(0, (p - 0.4) / 0.4));
		Path2D.Double ribbon = new Path2D.Double();
		int n = (int) (80 * grow);
		for (int i = 0; i <= n; i++) {
			double u = i / 80.0;
			double ang = u * Math.PI * 5;
			double px = x + Math.cos(ang) * 30 * s * squeeze;
			double py = y - 34 * s + u * 68 * s + Math.sin(ang) * 8 * s;
			if (i == 0) {
				ribbon.moveTo(px, py);
			} else {
				ribbon.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.75 * a));
		g.draw(ribbon);
		g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(ribbon);
		if (p > 0.6) {
			Fx.glow(g, x, y, 28 * s, palette.core(), palette.bright(), 0.5 * (1 - (p - 0.6) / 0.4));
		}
	}

}
