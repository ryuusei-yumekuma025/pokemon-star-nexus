package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #110
public class WithdrawEffect extends ImpactEffect {

	public WithdrawEffect() {
		super(EffectPalette.WATER, 200, 900);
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
		double close = Fx.ease(Math.min(1, p * 2.2));
		double gap = (30 * (1 - close) + 1) * s;
		for (int side = -1; side <= 1; side += 2) {
			double cy = oy + side * gap;
			Arc2D.Double shell = new Arc2D.Double(ox - 38 * s, cy - 38 * s, 76 * s, 76 * s, side < 0 ? 0 : 180, 180, Arc2D.CHORD);
			g.setColor(Fx.alpha(palette.mid(), 0.35 * a));
			g.fill(shell);
			g.setStroke(new BasicStroke((float) (3.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(shell);
		}
		Random rnd = new Random(110);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.3) / 0.7);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = ox + (rnd.nextDouble() - 0.5) * 70 * s;
			double by = oy + 20 * s - 60 * s * q;
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(bx - 3 * s, by - 3 * s, 6 * s, 6 * s));
		}
	}

}
