package business.appointment.service;

import business.appointment.dto.request.BusinessLoginRequest;
import business.appointment.dto.request.BusinessRegisterRequest;
import business.appointment.dto.response.AuthResponse;
import business.appointment.dto.response.BusinessResponse;
import business.appointment.entity.Business;
import business.appointment.exception.BusinessNotFoundException;
import business.appointment.exception.DuplicateResourceException;
import business.appointment.repository.BusinessRepository;
import business.appointment.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private static final SecureRandom random = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private String generateUniqueBusinessCode(String businessName) {
        String baseCode = businessName
                .toUpperCase(Locale.ENGLISH)
                .replaceAll("[^A-Z0-9]", "")
                .substring(0, Math.min(4, businessName.length()));

        String code;
        int attempts = 0;
        do {
            String randomPart = generateRandomString(4);
            code = baseCode + randomPart;
            attempts++;
            if (attempts > 100) {
                baseCode = generateRandomString(4);
            }
        } while (businessRepository.existsByBusinessCode(code));

        return code;
    }

    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    public AuthResponse register(BusinessRegisterRequest request) {
        if (businessRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Bu e-posta adresi zaten kullanımda");
        }

        String businessCode = generateUniqueBusinessCode(request.getName());

        Business business = Business.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .businessCode(businessCode)
                .phone(request.getPhone())
                .address(request.getAddress())
                .description(request.getDescription())
                .build();

        business = businessRepository.save(business);

        String token = tokenProvider.generateToken(
                new UsernamePasswordAuthenticationToken(business.getId().toString(), null)
        );

        return AuthResponse.builder()
                .token(token)
                .id(business.getId())
                .name(business.getName())
                .email(business.getEmail())
                .businessCode(businessCode)
                .build();
    }

    public AuthResponse login(BusinessLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Business business = businessRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessNotFoundException("E-posta adresi veya şifre hatalı"));

        String token = tokenProvider.generateToken(authentication);

        return AuthResponse.builder()
                .token(token)
                .id(business.getId())
                .name(business.getName())
                .email(business.getEmail())
                .businessCode(business.getBusinessCode())
                .build();
    }

    public BusinessResponse getBusinessById(Long id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new BusinessNotFoundException("İşletme bulunamadı"));
        return mapToResponse(business);
    }

    public BusinessResponse getBusinessByCode(String code) {
        Business business = businessRepository.findByBusinessCode(code)
                .orElseThrow(() -> new BusinessNotFoundException(code, true));
        return mapToResponse(business);
    }

    public BusinessResponse updateBusiness(Long id, BusinessRegisterRequest request) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new BusinessNotFoundException("İşletme bulunamadı"));

        if (!business.getEmail().equals(request.getEmail()) &&
                businessRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Bu e-posta adresi zaten kullanımda");
        }

        business.setName(request.getName());
        business.setPhone(request.getPhone());
        business.setAddress(request.getAddress());
        business.setDescription(request.getDescription());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            business.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        business = businessRepository.save(business);
        return mapToResponse(business);
    }

    public void deleteBusiness(Long id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new BusinessNotFoundException("İşletme bulunamadı"));

        business.setDeleted(true);
        business.setDeletedAt(java.time.LocalDateTime.now());
        businessRepository.save(business);
    }

    private BusinessResponse mapToResponse(Business business) {
        return BusinessResponse.builder()
                .id(business.getId())
                .name(business.getName())
                .email(business.getEmail())
                .businessCode(business.getBusinessCode())
                .phone(business.getPhone())
                .address(business.getAddress())
                .description(business.getDescription())
                .createdAt(business.getCreatedAt())
                .updatedAt(business.getUpdatedAt())
                .build();
    }
}
