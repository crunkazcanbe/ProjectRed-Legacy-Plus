package com.dogpound.prlegacy.fabrication;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Holder for the fabrication module logger (name kept from modern ProjectRed so ported code reads the same). */
public final class ProjectRedFabrication {
    public static final String MOD_ID = "prlegacy";
    public static final Logger LOGGER = LogManager.getLogger("PRLegacy/Fabrication");
    private ProjectRedFabrication() {}
}
