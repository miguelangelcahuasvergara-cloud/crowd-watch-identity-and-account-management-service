package com.crowdwatch.iaam.infrastructure.config.validators.constraint_validators;

import java.util.Arrays;

import com.crowdwatch.iaam.infrastructure.config.validators.annotations.StringMatchesEnum;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StringMatchesEnumConstraintValidator
    implements ConstraintValidator<StringMatchesEnum, String> {
    private Enum<?>[] enumValues;
    @Override
    public void initialize(StringMatchesEnum constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        enumValues = constraintAnnotation.enumClass().getEnumConstants();
    }
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return Arrays.stream(enumValues).anyMatch(e -> e.toString().equals(value));
    }
}
