package com.autoadda.apis.garage.response;

import com.autoadda.apis.garage.util.GaragePermission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/** A garage the caller can work in, with the access they hold there (GET /garages/mine). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyGarageResponse {
    private GarageResponse garage;
    /** True for garages the caller owns. */
    private Boolean isOwner;
    /** The caller's team membership id (null for owned garages). */
    private Integer memberId;
    /** The caller's role id (null for owned garages). */
    private Integer roleId;
    /** "Owner" for owned garages, otherwise the role's name, e.g. "Admin". */
    private String roleName;
    private Set<GaragePermission> permissions;
}
