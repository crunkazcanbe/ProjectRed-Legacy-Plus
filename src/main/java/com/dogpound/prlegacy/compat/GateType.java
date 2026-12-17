package com.dogpound.prlegacy.compat;

/** The gate kinds the IC editor can place (subset of modern ProjectRed's GateType, same names). */
public enum GateType {
    OR("or"), NOR("nor"), NOT("not"), AND("and"), NAND("nand"), XOR("xor"), XNOR("xnor"), BUFFER("buffer"),
    MULTIPLEXER("multiplexer"), PULSE("pulse"), REPEATER("repeater"), RANDOMIZER("randomizer"),
    SR_LATCH("sr_latch"), TOGGLE_LATCH("toggle_latch"), TRANSPARENT_LATCH("transparent_latch"),
    TIMER("timer"), SEQUENCER("sequencer"), COUNTER("counter"), STATE_CELL("state_cell"), SYNCHRONIZER("synchronizer");

    public final String name;

    GateType(String name) { this.name = name; }

    public String getUnlocalizedName() { return "prlegacy.gate." + name; }
}
