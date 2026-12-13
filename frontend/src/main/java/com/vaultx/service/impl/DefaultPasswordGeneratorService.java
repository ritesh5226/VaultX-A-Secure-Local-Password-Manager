package com.vaultx.service.impl;

import com.vaultx.model.GeneratorOptions;
import com.vaultx.model.PasswordStrength;
import com.vaultx.service.PasswordGeneratorService;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Production-grade password generator using SecureRandom and entropy analysis.
 */
public class DefaultPasswordGeneratorService implements PasswordGeneratorService {

    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"; // without ambiguous I, O by default
    private static final String UPPER_FULL = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghjkmnpqrstuvwxyz"; // without ambiguous l
    private static final String LOWER_FULL = "abcdefghijklmnopqrstuvwxyz";
    private static final String NUMBERS = "23456789"; // without 0, 1
    private static final String NUMBERS_FULL = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();

    @Override
    public String generate(GeneratorOptions options) {
        if (options == null) options = new GeneratorOptions();

        int length = Math.max(6, Math.min(128, options.getLength()));
        boolean excludeAmbiguous = options.isExcludeAmbiguous();

        String upperPool = excludeAmbiguous ? UPPER : UPPER_FULL;
        String lowerPool = excludeAmbiguous ? LOWER : LOWER_FULL;
        String numberPool = excludeAmbiguous ? NUMBERS : NUMBERS_FULL;
        String symbolPool = SYMBOLS;

        StringBuilder pool = new StringBuilder();
        List<Character> mandatoryChars = new ArrayList<>();

        if (options.isIncludeUppercase()) {
            pool.append(upperPool);
            mandatoryChars.add(upperPool.charAt(random.nextInt(upperPool.length())));
        }
        if (options.isIncludeLowercase()) {
            pool.append(lowerPool);
            mandatoryChars.add(lowerPool.charAt(random.nextInt(lowerPool.length())));
        }
        if (options.isIncludeNumbers()) {
            pool.append(numberPool);
            mandatoryChars.add(numberPool.charAt(random.nextInt(numberPool.length())));
        }
        if (options.isIncludeSymbols()) {
            pool.append(symbolPool);
            mandatoryChars.add(symbolPool.charAt(random.nextInt(symbolPool.length())));
        }

        if (pool.length() == 0) {
            pool.append(lowerPool);
            mandatoryChars.add(lowerPool.charAt(random.nextInt(lowerPool.length())));
        }

        List<Character> passwordChars = new ArrayList<>();
        passwordChars.addAll(mandatoryChars);

        String combinedPool = pool.toString();
        while (passwordChars.size() < length) {
            passwordChars.add(combinedPool.charAt(random.nextInt(combinedPool.length())));
        }

        Collections.shuffle(passwordChars, random);

        StringBuilder result = new StringBuilder();
        for (char c : passwordChars) {
            result.append(c);
        }
        return result.toString();
    }

    @Override
    public PasswordStrength calculateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return PasswordStrength.VERY_WEAK;
        }

        int score = 0;
        int len = password.length();

        if (len >= 8) score += 1;
        if (len >= 12) score += 2;
        if (len >= 16) score += 1;
        if (len >= 20) score += 1;

        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean hasSpecial = password.matches(".*[^a-zA-Z0-9].*");

        int variety = 0;
        if (hasLower) variety++;
        if (hasUpper) variety++;
        if (hasDigit) variety++;
        if (hasSpecial) variety++;

        score += (variety * 1.5);

        // Deductions for repeating or trivial patterns
        if (password.toLowerCase().contains("password") || password.toLowerCase().contains("123456") || password.toLowerCase().contains("admin")) {
            return PasswordStrength.VERY_WEAK;
        }

        if (score <= 3 || len < 8) return PasswordStrength.VERY_WEAK;
        if (score <= 5 || len < 10) return PasswordStrength.WEAK;
        if (score <= 7) return PasswordStrength.MODERATE;
        if (score <= 9) return PasswordStrength.STRONG;
        return PasswordStrength.VERY_STRONG;
    }

    @Override
    public int calculateEntropyBits(String password) {
        if (password == null || password.isEmpty()) return 0;

        int poolSize = 0;
        if (password.matches(".*[a-z].*")) poolSize += 26;
        if (password.matches(".*[A-Z].*")) poolSize += 26;
        if (password.matches(".*[0-9].*")) poolSize += 10;
        if (password.matches(".*[^a-zA-Z0-9].*")) poolSize += 32;

        if (poolSize == 0) return 0;
        double entropy = password.length() * (Math.log(poolSize) / Math.log(2));
        return (int) Math.round(entropy);
    }
}
