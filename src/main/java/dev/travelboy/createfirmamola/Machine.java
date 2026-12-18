package dev.travelboy.createfirmamola;

/** The Create machines that keep food age. Each one can be turned off in the config. */
public enum Machine {
    MILLSTONE("millstone", "Millstone (milling recipes)"),
    CRUSHING_WHEELS("crushing_wheels", "Crushing wheels (crushing and milling recipes)"),
    SAW("saw", "Mechanical saw (cutting, stonecutting and woodcutting recipes)"),
    FAN("fan", "Encased fan processing (washing, haunting, smoking, blasting)"),
    PRESS("press", "Mechanical press on a belt or depot (pressing recipes)"),
    DEPLOYER("deployer", "Deployer on a belt or depot (deploying and item application recipes)"),
    BASIN("basin", "Basin with a mixer or press (mixing, compacting and shapeless crafting)"),
    SPOUT("spout", "Spout (filling recipes)"),
    MECHANICAL_CRAFTER("mechanical_crafter", "Mechanical crafters"),
    HAND_APPLICATION("hand_application", "Item application by hand on a block (also deployers facing a block)"),
    SEQUENCED_ASSEMBLY("sequenced_assembly", "Sequenced assembly: the in-between item remembers the food's age"),
    OTHER("other", "Any other machine or addon that uses Create's processing recipes");

    private final String key;
    private final String description;

    Machine(String key, String description) {
        this.key = key;
        this.description = description;
    }

    public String key() {
        return key;
    }

    public String description() {
        return description;
    }
}
