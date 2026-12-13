package com.vaultx.model;

/**
 * Configuration options for generating secure passwords.
 */
public class GeneratorOptions {
    private int length;
    private boolean includeUppercase;
    private boolean includeLowercase;
    private boolean includeNumbers;
    private boolean includeSymbols;
    private boolean excludeAmbiguous;

    public GeneratorOptions() {
        this.length = 20;
        this.includeUppercase = true;
        this.includeLowercase = true;
        this.includeNumbers = true;
        this.includeSymbols = true;
        this.excludeAmbiguous = true;
    }

    public GeneratorOptions(int length, boolean uppercase, boolean lowercase, boolean numbers, boolean symbols, boolean excludeAmbiguous) {
        this.length = length;
        this.includeUppercase = uppercase;
        this.includeLowercase = lowercase;
        this.includeNumbers = numbers;
        this.includeSymbols = symbols;
        this.excludeAmbiguous = excludeAmbiguous;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public boolean isIncludeUppercase() {
        return includeUppercase;
    }

    public void setIncludeUppercase(boolean includeUppercase) {
        this.includeUppercase = includeUppercase;
    }

    public boolean isIncludeLowercase() {
        return includeLowercase;
    }

    public void setIncludeLowercase(boolean includeLowercase) {
        this.includeLowercase = includeLowercase;
    }

    public boolean isIncludeNumbers() {
        return includeNumbers;
    }

    public void setIncludeNumbers(boolean includeNumbers) {
        this.includeNumbers = includeNumbers;
    }

    public boolean isIncludeSymbols() {
        return includeSymbols;
    }

    public void setIncludeSymbols(boolean includeSymbols) {
        this.includeSymbols = includeSymbols;
    }

    public boolean isExcludeAmbiguous() {
        return excludeAmbiguous;
    }

    public void setExcludeAmbiguous(boolean excludeAmbiguous) {
        this.excludeAmbiguous = excludeAmbiguous;
    }
}
