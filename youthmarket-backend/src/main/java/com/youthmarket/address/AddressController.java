package com.youthmarket.address;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.common.AppException;
import com.youthmarket.security.CustomUserDetails;
import com.youthmarket.user.User;
import com.youthmarket.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/addresses")
public class AddressController {

    public record AddressRequest(
            String label,
            @NotBlank String recipientName,
            @NotBlank String phone,
            String city,
            @NotBlank String subCity,
            String woreda,
            @NotBlank String streetAddress,
            String deliveryInstructions,
            boolean isDefault
    ) {}

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressController(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Address>>> myAddresses(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(principal.getId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Address>> addAddress(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody AddressRequest req
    ) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        Address a = new Address();
        a.setUser(user);
        a.setLabel(req.label() != null && !req.label().isBlank() ? req.label() : "Home");
        a.setRecipientName(req.recipientName());
        a.setPhone(req.phone());
        a.setCity(req.city() != null && !req.city().isBlank() ? req.city() : "Addis Ababa");
        a.setSubCity(req.subCity());
        a.setWoreda(req.woreda());
        a.setStreetAddress(req.streetAddress());
        a.setDeliveryInstructions(req.deliveryInstructions());
        a.setDefault(req.isDefault());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Address added", addressRepository.save(a)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id
    ) {
        Address a = addressRepository.findById(id)
                .orElseThrow(() -> new AppException("Address not found", HttpStatus.NOT_FOUND));
        if (!a.getUser().getId().equals(principal.getId())) {
            throw new AppException("Forbidden", HttpStatus.FORBIDDEN);
        }
        addressRepository.delete(a);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted", null));
    }
}
