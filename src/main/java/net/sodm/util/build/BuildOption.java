package net.sodm.util.build;

public class BuildOption {
    private final String option;
    private final String value;

    public BuildOption(String option, String value) {
        this.option = option;
        this.value = value;
    }

    public String getOption() {
        return option;
    }

    public String getValue() {
        return value;
    }
}
