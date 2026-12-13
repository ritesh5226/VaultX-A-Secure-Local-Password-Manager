package com.vaultx.service;

import com.vaultx.model.GeneratorOptions;
import com.vaultx.model.PasswordStrength;

/**
 * Service contract for generating random passwords and auditing strength/entropy.
 */
public interface PasswordGeneratorService {

    String generate(GeneratorOptions options);

    PasswordStrength calculateStrength(String password);

    int calculateEntropyBits(String password);
}
