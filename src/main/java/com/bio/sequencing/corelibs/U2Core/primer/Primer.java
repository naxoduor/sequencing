package com.bio.sequencing.corelibs.U2Core.primer;

import com.bio.sequencing.corelibs.U2Core.models.U2Region;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class Primer {

    private final String id;

    private String name;
    private String sequence;
    private PrimerType type;

    private U2Region bindingRegion;

    private double meltingTemperature;
    private double gcContent;
    private double molecularWeight;

    private boolean selected;
    private boolean enabled = true;

    private String description;

    public Primer(String name, String sequence) {
        this(UUID.randomUUID().toString(),
                name, sequence, PrimerType.UNKNOWN);
    }

    public Primer(
            String id,
            String name,
            String sequence,
            PrimerType type) {

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);

        setSequence(sequence);
    }

    // Identity

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    // Sequence

    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {

        Objects.requireNonNull(sequence);

        String normalized =
                sequence.toUpperCase(Locale.ROOT);

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                    "Primer sequence cannot be empty");
        }

        for (char base : normalized.toCharArray()) {
            if ("ACGT".indexOf(base) < 0) {
                throw new IllegalArgumentException(
                        "Invalid primer nucleotide: " + base);
            }
        }

        this.sequence = normalized;

        calculateProperties();
    }

    public int getLength() {
        return sequence.length();
    }

    public char getFirstBase() {
        return sequence.charAt(0);
    }

    public char getLastBase() {
        return sequence.charAt(sequence.length() - 1);
    }

    // Primer type

    public PrimerType getType() {
        return type;
    }

    public void setType(PrimerType type) {
        this.type = Objects.requireNonNull(type);
    }

    // Binding region

    public U2Region getBindingRegion() {
        return bindingRegion;
    }

    public void setBindingRegion(U2Region bindingRegion) {
        this.bindingRegion = bindingRegion;
    }

    // Thermodynamic properties

    public double getMeltingTemperature() {
        return meltingTemperature;
    }

    public double getGcContent() {
        return gcContent;
    }

    public double getMolecularWeight() {
        return molecularWeight;
    }

    private void calculateProperties() {

        int gc = 0;

        for (char base : sequence.toCharArray()) {
            if (base == 'G' || base == 'C') {
                gc++;
            }
        }

        gcContent = gc * 100.0 / sequence.length();

        // Wallace rule: approximate Tm.
        int at = sequence.length() - gc;

        meltingTemperature = 2.0 * at + 4.0 * gc;

        molecularWeight =
                calculateMolecularWeight(sequence);
    }

    private double calculateMolecularWeight(String dna) {

        double weight = 0;

        for (char base : dna.toCharArray()) {
            weight += switch (base) {
                case 'A' -> 313.21;
                case 'T' -> 304.20;
                case 'G' -> 329.21;
                case 'C' -> 289.18;
                default -> 0;
            };
        }

        // Approximate correction for phosphodiester bonds.
        weight -= (dna.length() - 1) * 61.96;

        return weight;
    }

    // UI state

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReverseComplement() {
        return PrimerUtils.reverseComplement(sequence);
    }

    public Primer copy() {
        Primer copy = new Primer(
                UUID.randomUUID().toString(),
                name,
                sequence,
                type);

        copy.bindingRegion = bindingRegion;
        copy.description = description;
        copy.selected = selected;
        copy.enabled = enabled;

        return copy;
    }

    @Override
    public String toString() {
        return "Primer{" +
                "name='" + name + '\'' +
                ", sequence='" + sequence + '\'' +
                ", type=" + type +
                ", length=" + getLength() +
                ", gcContent=" + gcContent +
                ", meltingTemperature=" + meltingTemperature +
                '}';
    }


}