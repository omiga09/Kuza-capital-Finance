package Kuza.Capital.Finance.common.auth.projections;

import Kuza.Capital.Finance.common.enums.UserType;

public interface UserProfileProjection {
    String getFirstName();
    String getLastName();
    String getEmail();
    String getPhone();
    UserType getUserType();
}

