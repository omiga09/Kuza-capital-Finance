package Kuza.Capital.Finance.common.auth.projections;


import Kuza.Capital.Finance.common.enums.EntityType;

public interface RoleProjection {
    String getName();
    EntityType getEntityType();
}
