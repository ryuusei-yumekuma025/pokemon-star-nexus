package com.gameplay.data.masterdata.template.move.starnexus.phase;

public class AsterismPhase extends StarNexusPhase {

	public AsterismPhase(Builder builder) {
		super(builder);
	}

	public static class Builder extends StarNexusPhase.Builder<Builder> {
		@Override
		public AsterismPhase build() {
			return new AsterismPhase(this);
		}
	}
}
