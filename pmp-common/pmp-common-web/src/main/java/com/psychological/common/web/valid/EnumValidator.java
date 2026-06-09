package com.psychological.common.web.valid;

import com.psychological.common.web.enums.BaseEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

@Slf4j
public class EnumValidator implements ConstraintValidator<EnumValid, BaseEnum<?>> {
    private int[] enums;

    @Override
    public void initialize(EnumValid enumValid) {
        this.enums = enumValid.enumeration();
        log.debug("EnumValidator initialized with enums: {}", Arrays.toString(enums));
    }

    @Override
    public boolean isValid(BaseEnum<?> em, ConstraintValidatorContext context) {
        if (em == null) {
            return true;
        }
        if (ArrayUtils.isEmpty(enums)) {
            return true;
        }
        for (int e : enums) {
            if (e == ((Number) em.getValue()).intValue()) {
                return true;
            }
        }
        return false;
    }
}
