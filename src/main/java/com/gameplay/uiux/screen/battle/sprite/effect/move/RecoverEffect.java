package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #105
public class RecoverEffect extends ImpactEffect {

	public RecoverEffect() {
		super(EffectPalette.GRASS, 200, 1000);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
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
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		Fx.glow(g, ox, oy - 4 * s, 50 * s, palette.core(), palette.mid(), 0.4 * a);
		Random rnd = new Random(105);
		for (int i = 0; i < 7; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double px = ox + (rnd.nextDouble() - 0.5) * 50 * s;
			double py = oy + 24 * s - 70 * s * q;
			double arm = (4 + rnd.nextDouble() * 3) * s;
			g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), Math.sin(Math.PI * q)));
			g.draw(new Line2D.Double(px - arm, py, px + arm, py));
			g.draw(new Line2D.Double(px, py - arm, px, py + arm));
		}
		Fx.ring(g, ox, oy + 22 * s, 34 * s * Fx.ease(p) + 6 * s, 3 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.35);
	}

}
