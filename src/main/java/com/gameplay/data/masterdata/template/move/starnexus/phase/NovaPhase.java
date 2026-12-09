package com.gameplay.data.masterdata.template.move.starnexus.phase;

public class NovaPhase extends StarNexusPhase {

	public NovaPhase(Builder builder) {
		super(builder);
	}

	public static class Builder extends StarNexusPhase.Builder<Builder> {
		@Override
		public NovaPhase build() {
			return new NovaPhase(this);
		}
	}
}
