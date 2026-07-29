package com.psychological.pmpinformationmanagement.strategy;

import com.psychological.common.api.dto.UserInfoDTO;
import com.psychological.pmpinformationmanagement.domain.req.BasePersonalUpdateRequest;

public interface PersonalInfoStrategy<T, R extends BasePersonalUpdateRequest> {

    T buildPersonalInfo(UserInfoDTO userInfoDTO);

    void updatePersonalInfo(UserInfoDTO userInfoDTO, R request);
}