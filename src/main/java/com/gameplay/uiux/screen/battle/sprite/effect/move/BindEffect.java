package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #20
public class BindEffect extends ImpactEffect {

	public BindEffect() {
		super(EffectPalette.NORMAL, 150, 760);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double tight = Fx.ease(Math.min(1, p / 0.5));
		double a = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
		for (int j = 0; j < 3; j++) {
			AffineTransform old = g.getTransform();
			g.translate(x, y);
			g.rotate(Math.toRadians(j * 60 + p * 80));
			double rx = (46 - 22 * tight) * s;
			double ry = rx * 0.38;
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.draw(new Ellipse2D.Double(-rx, -ry, 2 * rx, 2 * ry));
			g.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), a));
			g.draw(new Ellipse2D.Double(-rx, -ry, 2 * rx, 2 * ry));
			g.setTransform(old);
		}
		if (p > 0.45) {
			double q = (p - 0.45) / 0.55;
			Fx.glow(g, x, y, 26 * s, palette.core(), palette.bright(), 0.6 * (1 - q));
		}
	}

}
