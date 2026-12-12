package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #12
public class GuillotineEffect extends ImpactEffect {

	public GuillotineEffect() {
		super(EffectPalette.NORMAL, 120, 640);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.22));
		double by = (y - 96 * s) + 100 * s * e;
		double fade = p < 0.55 ? 1 : 1 - (p - 0.55) / 0.45;
		Path2D.Double blade = new Path2D.Double();
		blade.moveTo(x - 30 * s, by - 44 * s);
		blade.lineTo(x + 30 * s, by - 44 * s);
		blade.lineTo(x + 38 * s, by);
		blade.lineTo(x - 38 * s, by + 8 * s);
		blade.closePath();
		g.setColor(Fx.alpha(palette.bright(), 0.9 * fade));
		g.fill(blade);
		g.setColor(Fx.alpha(palette.core(), fade));
		g.fill(new Rectangle2D.Double(x - 30 * s, by - 44 * s, 10 * s, 44 * s));
		g.setStroke(new BasicStroke((float) (2 * s)));
		g.setColor(Fx.alpha(palette.mid(), fade));
		g.draw(blade);
		if (p > 0.2) {
			double q = (p - 0.2) / 0.8;
			Fx.streak(g, x - 60 * s * Fx.ease(q * 2), y + 2 * s, x + 60 * s * Fx.ease(q * 2), y + 2 * s, 4 * s, palette, 1 - q);
			Fx.glow(g, x, y, 40 * s, palette.core(), palette.bright(), 0.7 * (1 - q));
			Fx.sparks(g, x, y, 10, 12, q, 30 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
