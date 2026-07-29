package com.psychological.pmpinformationmanagement.strategy;

import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpinformationmanagement.domain.req.BasePersonalUpdateRequest;
import com.psychological.pmpinformationmanagement.strategy.impl.CounselorPersonalInfoStrategy;
import com.psychological.pmpinformationmanagement.strategy.impl.SchoolAdminPersonalInfoStrategy;
import com.psychological.pmpinformationmanagement.strategy.impl.StudentPersonalInfoStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PersonalInfoStrategyFactory {

    private final StudentPersonalInfoStrategy studentStrategy;
    private final CounselorPersonalInfoStrategy counselorStrategy;
    private final SchoolAdminPersonalInfoStrategy schoolAdminStrategy;

    public PersonalInfoStrategy<?, ?> getStrategy(RoleEnum role) {
        if (role == null) {
            return null;
        }
        return switch (role) {
            case STUDENT -> studentStrategy;
            case COUNSELOR -> counselorStrategy;
            case SCHOOL_ADMIN -> schoolAdminStrategy;
        };
    }
}