package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #43
public class LeerEffect extends ImpactEffect {

	public LeerEffect() {
		super(EffectPalette.FIGHTING, 100, 900);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double open = Fx.ease(Math.min(1, p / 0.25));
		for (int k = -1; k <= 1; k += 2) {
			double ex = x + k * 16 * s;
			double ey = y - 8 * s;
			Path2D.Double eye = new Path2D.Double();
			eye.moveTo(ex - 14 * s, ey + 2 * s * k);
			eye.quadTo(ex, ey - 12 * s * open - 4 * s, ex + 14 * s, ey - 2 * s * k);
			eye.quadTo(ex, ey + 6 * s * open, ex - 14 * s, ey + 2 * s * k);
			g.setColor(Fx.alpha(palette.core(), 0.95 * a));
			g.fill(eye);
			g.setStroke(new BasicStroke((float) (2 * s)));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.draw(eye);
			g.setColor(Fx.alpha(Color.BLACK, a));
			g.fill(new Ellipse2D.Double(ex - 2 * s, ey - 6 * s * open, 4 * s, 11 * s * open));
			Fx.glow(g, ex, ey, 24 * s, palette.bright(), palette.mid(), 0.45 * a);
		}
		for (int k = 0; k < 8; k++) {
			double ang = Math.PI * 2 * k / 8 + 0.2;
			double r0 = 34 * s;
			double r1 = r0 + 12 * s * Math.sin(Math.PI * Math.min(1, p * 1.4));
			Fx.streak(g, x + Math.cos(ang) * r0, y - 8 * s + Math.sin(ang) * r0 * 0.7, x + Math.cos(ang) * r1, y - 8 * s + Math.sin(ang) * r1 * 0.7, 1.8 * s, palette, a * 0.7);
		}
	}

}
