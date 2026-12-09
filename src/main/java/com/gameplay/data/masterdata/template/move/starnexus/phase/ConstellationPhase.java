package com.gameplay.data.masterdata.template.move.starnexus.phase;

public class ConstellationPhase extends StarNexusPhase {

	public ConstellationPhase(Builder builder) {
		super(builder);
	}

	public static class Builder extends StarNexusPhase.Builder<Builder> {
		@Override
		public ConstellationPhase build() {
			return new ConstellationPhase(this);
		}
	}
}
