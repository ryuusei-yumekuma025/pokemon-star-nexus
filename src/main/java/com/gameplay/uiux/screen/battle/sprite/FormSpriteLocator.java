package com.gameplay.uiux.screen.battle.sprite;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.pokemon.form.PokemonForm;

import java.util.ArrayList;
import java.util.List;

public class FormSpriteLocator implements SpriteLocator {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final String ROOT = "pokemon/sprite/";
	private static final String NORMAL = "normal/";
	private static final String SHINY = "shiny/";
	private static final String NAME_FORMAT = "sprite%06d_f%04d_s%d";

	/*------------------------------------------------------------------------------------------------------------------
	.	Locate																											*/

	@Override
	public List<String> foldersOf(BattleUnit unit) {
		PokemonForm form = unit.getPartnerPokemon().getCurrentForm();
		if (form == null) {
			return List.of();
		}

		int dex = form.getPokedexNumber();
		int formId = form.getPokemonFormId();
		int gender = genderOf(unit);

		List<String> genders = new ArrayList<>();
		genders.add(String.format(NAME_FORMAT, dex, formId, gender));
		if (gender != 0) {
			genders.add(String.format(NAME_FORMAT, dex, formId, 0));
		}

		List<String> folders = new ArrayList<>();
		if (isShiny(unit)) {
			genders.forEach(name -> folders.add(ROOT + SHINY + name));
		}
		genders.forEach(name -> folders.add(ROOT + NORMAL + name));
		return folders;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Variants																										*/

	//	0 = đực / không phân giới, 1 = cái. CHƯA NỐI: cần getter giới tính của pokemon trong trận
	protected int genderOf(BattleUnit unit) {
		return 0;
	}

	//	CHƯA NỐI: cần getter shiny của pokemon trong trận
	protected boolean isShiny(BattleUnit unit) {
		return false;
	}
}
