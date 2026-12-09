package com.autoadda.apis.garage.apis.garage.test;

import com.autoadda.apis.garage.entity.Garage;
import com.autoadda.apis.garage.entity.GarageRole;
import com.autoadda.apis.garage.entity.GarageTeamMember;
import com.autoadda.apis.garage.exception.ForbiddenException;
import com.autoadda.apis.garage.mapper.GarageMapper;
import com.autoadda.apis.garage.repository.GarageRepository;
import com.autoadda.apis.garage.repository.GarageTeamMemberRepository;
import com.autoadda.apis.garage.response.GarageResponse;
import com.autoadda.apis.garage.response.MyGarageResponse;
import com.autoadda.apis.garage.service.GarageManagementService;
import com.autoadda.apis.garage.util.GaragePermission;
import com.autoadda.apis.garage.util.TeamMemberStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** GET /garages/mine and the owner-only DELETE /garages/{id}. */
@ExtendWith(MockitoExtension.class)
class MyGaragesServiceTest {

    private static final int USER = 101;

    @Mock private GarageRepository garageRepository;
    @Mock private GarageTeamMemberRepository memberRepository;
    @Mock private GarageMapper garageMapper;
    @InjectMocks private GarageManagementService service;

    private static Garage garage(int id, boolean active, Integer owner) {
        Garage g = new Garage();
        g.setId(id);
        g.setActive(active);
        g.setGarageOwner(owner);
        return g;
    }

    private static GarageTeamMember membership(int memberId, Garage garage, String roleName, GaragePermission... permissions) {
        GarageRole role = GarageRole.builder().id(memberId * 10).name(roleName)
                .permissions(new HashSet<>(List.of(permissions))).build();
        return GarageTeamMember.builder().id(memberId).garage(garage).role(role).status(TeamMemberStatus.ACTIVE).build();
    }

    private void mapGarages() {
        when(garageMapper.entityToResponse(any())).thenAnswer(inv -> {
            GarageResponse r = new GarageResponse();
            r.setId(((Garage) inv.getArgument(0)).getId());
            return r;
        });
    }

    @Test
    void listsOwnedGaragesFirstThenMemberships() {
        mapGarages();
        Garage owned = garage(1, true, USER);
        Garage joined = garage(2, true, 999);
        when(garageRepository.findByGarageOwner(USER)).thenReturn(List.of(owned));
        when(memberRepository.findActiveMembershipsByAutoAddaId(USER)).thenReturn(List.of(
                membership(5, owned, "Owner", GaragePermission.values()),   // owner's own membership row: no duplicate
                membership(6, joined, "Admin", GaragePermission.TEAM_VIEW, GaragePermission.INVOICE_VIEW)));

        List<MyGarageResponse> result = service.getMyGarages(USER);

        assertEquals(2, result.size());
        MyGarageResponse first = result.get(0);
        assertEquals(1, first.getGarage().getId());
        assertTrue(first.getIsOwner());
        assertEquals("Owner", first.getRoleName());
        assertEquals(EnumSet.allOf(GaragePermission.class), first.getPermissions());
        assertNull(first.getMemberId());

        MyGarageResponse second = result.get(1);
        assertEquals(2, second.getGarage().getId());
        assertFalse(second.getIsOwner());
        assertEquals("Admin", second.getRoleName());
        assertEquals(6, second.getMemberId());
        assertEquals(60, second.getRoleId());
        assertEquals(EnumSet.of(GaragePermission.TEAM_VIEW, GaragePermission.INVOICE_VIEW), second.getPermissions());
    }

    @Test
    void skipsDeactivatedGarages() {
        when(garageRepository.findByGarageOwner(USER)).thenReturn(List.of(garage(1, false, USER)));
        when(memberRepository.findActiveMembershipsByAutoAddaId(USER))
                .thenReturn(List.of(membership(6, garage(2, false, 999), "Admin")));

        assertTrue(service.getMyGarages(USER).isEmpty());
        verifyNoInteractions(garageMapper);
    }

    @Test
    void memberRoleWithNoPermissionsGivesEmptySet() {
        mapGarages();
        when(garageRepository.findByGarageOwner(USER)).thenReturn(List.of());
        when(memberRepository.findActiveMembershipsByAutoAddaId(USER))
                .thenReturn(List.of(membership(6, garage(2, true, 999), "Viewer")));

        assertTrue(service.getMyGarages(USER).get(0).getPermissions().isEmpty());
    }

    @Test
    void ownerCanDeleteGarage() {
        Garage g = garage(1, true, USER);
        when(garageRepository.findById(1)).thenReturn(Optional.of(g));

        service.deleteGarage(1, USER);

        assertFalse(g.isActive());
        verify(garageRepository).save(g);
    }

    @Test
    void nonOwnerCannotDeleteGarage() {
        Garage g = garage(1, true, 999);
        when(garageRepository.findById(1)).thenReturn(Optional.of(g));

        assertThrows(ForbiddenException.class, () -> service.deleteGarage(1, USER));
        assertTrue(g.isActive());
        verify(garageRepository, never()).save(any());
    }
}
