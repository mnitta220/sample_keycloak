package com.example.backend.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/housing")
public class SampleController {
    private static final String ROLE_STAFF = "ROLE_staff_access";
    private static final Map<Long, Housing> houses = createHouses();

    private static Map<Long, Housing> createHouses() {
        Map<Long, Housing> houses = new HashMap<>();
        houses.put(1L, new Housing(1L, "Basic Housing", "123 Main St", false));
        houses.put(2L, new Housing(2L, "Staff Housing", "456 Main St", true));
        return Collections.unmodifiableMap(houses);
    }

    @GetMapping("/basic")
    @PreAuthorize("hasAnyRole('basic_access', 'staff_access')")
    public String getBasicHousing() {
        return "{\"housing\": \"Basic Housing\"}";
    }

    @GetMapping("/staff")
    @PreAuthorize("hasRole('staff_access')")
    public String getStaffHousing() {
        return "{\"housing\": \"Staff Housing\"}";
    }

    @GetMapping("/all/{id}")
    @PreAuthorize("hasAnyRole('basic_access', 'staff_access')")
    public ResponseEntity<?> getHousingById(@PathVariable Long id, Authentication authentication) {
        if (!houses.containsKey(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Housing not found");
        }

        Housing housing = houses.get(id);
        if (housing.isStaff()) {
            boolean isStaffUser = authentication.getAuthorities().contains(new SimpleGrantedAuthority(ROLE_STAFF));
            if (isStaffUser) {
                return ResponseEntity.ok(housing);
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This housing is only available for staff members.");
            }
        } else {
            return ResponseEntity.ok(housing);
        }
    }
}
