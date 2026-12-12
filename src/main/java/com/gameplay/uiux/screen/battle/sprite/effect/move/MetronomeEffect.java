package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #118
public class MetronomeEffect extends ImpactEffect {

	public MetronomeEffect() {
		super(EffectPalette.GOLD, 200, 1100);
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
		double swing = Math.sin(p * 18) * 0.7;
		double bx = ox;
		double by = oy + 26 * s;
		double tx = bx + Math.sin(swing) * 56 * s;
		double ty = by - Math.cos(swing) * 56 * s;
		g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		g.draw(new Line2D.Double(bx, by, tx, ty));
		g.setStroke(new BasicStroke((float) (1.6 * s)));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(new Line2D.Double(bx, by, tx, ty));
		double wx = bx + Math.sin(swing) * 36 * s;
		double wy = by - Math.cos(swing) * 36 * s;
		Fx.diamond(g, wx, wy, 7 * s, swing, palette.bright(), palette.core(), a);
		Fx.glow(g, tx, ty, 10 * s, palette.core(), palette.mid(), 0.8 * a);
		Fx.ring(g, bx, by, 14 * s, 2 * s, palette.bright(), 0.8 * a, 0.4);
		for (int i = 0; i < 3; i++) {
			double q = Fx.clamp((p * 2 + i * 0.33) % 1);
			Fx.note(g, bx + (i - 1) * 26 * s, by - 62 * s - 20 * s * q, 2 * s, palette.bright(), Math.sin(Math.PI * q) * a);
		}
	}

}
