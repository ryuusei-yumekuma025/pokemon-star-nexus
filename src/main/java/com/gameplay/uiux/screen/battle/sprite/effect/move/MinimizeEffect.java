package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #107
public class MinimizeEffect extends ImpactEffect {

	public MinimizeEffect() {
		super(EffectPalette.NORMAL, 200, 800);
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
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.14);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double half = (52 - 44 * Fx.ease(q)) * s;
			g.setStroke(new BasicStroke((float) (2.4 * s * (1 - q) + 0.8), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * (1 - q * 0.6)));
			g.draw(new RoundRectangle2D.Double(ox - half, oy - half * 1.1, half * 2, half * 2.2, 8 * s, 8 * s));
		}
		for (int i = 0; i < 4; i++) {
			double ang = Math.PI / 2 * i + Math.PI / 4;
			double d = (60 - 36 * Fx.ease(Math.min(1, p * 1.5))) * s;
			Fx.diamond(g, ox + Math.cos(ang) * d, oy + Math.sin(ang) * d, 4 * s, ang, palette.core(), palette.bright(), 0.9 * a);
		}
		Fx.glow(g, ox, oy, 24 * s, palette.core(), palette.mid(), 0.35 * a);
	}

}
