package business.appointment.service;

import business.appointment.dto.request.UserLoginRequest;
import business.appointment.dto.response.AuthResponse;
import business.appointment.dto.response.UserResponse;
import business.appointment.entity.User;
import business.appointment.exception.BusinessNotFoundException;
import business.appointment.exception.UserNotFoundException;
import business.appointment.repository.UserRepository;
import business.appointment.repository.BusinessRepository;
import business.appointment.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponse login(UserLoginRequest request) {
        // Validate business code exists
        var business = businessRepository.findByBusinessCode(request.getBusinessCode())
                .orElseThrow(() -> new BusinessNotFoundException(request.getBusinessCode(), true));

        // Find or create user by phone number
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseGet(() -> createNewUser(request.getPhoneNumber()));

        // Generate JWT token for user
        String token = jwtTokenProvider.generateTokenForUserId(user.getId());

        // Set business info for response
        user.setBusinessCode(request.getBusinessCode());
        user.setBusinessName(business.getName());

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .businessCode(user.getBusinessCode())
                .businessName(user.getBusinessName())
                .build();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı"));
        return mapToResponse(user);
    }

    private User createNewUser(String phoneNumber) {
        User user = User.builder()
                .phoneNumber(phoneNumber)
                .build();

        return userRepository.save(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .businessCode(user.getBusinessCode())
                .businessName(user.getBusinessName())
                .build();
    }

    public UserResponse updateUserProfile(Long userId, String name, String email, LocalDate birthday, String preferredContactMethod) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı"));

        if (name != null && !name.trim().isEmpty()) {
            user.setName(name);
        }
        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email);
        }
        if (birthday != null) {
            user.setBirthday(birthday);
        }
        if (preferredContactMethod != null && !preferredContactMethod.trim().isEmpty()) {
            user.setPreferredContactMethod(preferredContactMethod);
        }

        user = userRepository.save(user);
        return mapToResponse(user);
    }
}
