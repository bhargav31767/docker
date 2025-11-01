package com.example.artgallery.controller;

import com.example.artgallery.dto.ChangePasswordRequestDTO;
import com.example.artgallery.dto.JwtResponse;
import com.example.artgallery.dto.MessageResponse;
import com.example.artgallery.dto.UserDetailsUpdateDTO;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.UserRepository;
import com.example.artgallery.security.jwt.JwtUtils;
import com.example.artgallery.service.FileStorageService;
import com.example.artgallery.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// The "Collectors" import has been removed from this list
// import java.util.stream.Collectors; 

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    @Autowired
    public UserController(UserService userService, FileStorageService fileStorageService, UserRepository userRepository, JwtUtils jwtUtils) {
        this.userService = userService;
        this.fileStorageService = fileStorageService;
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    @PutMapping("/details")
    public ResponseEntity<?> updateUserDetails(@Valid @RequestBody UserDetailsUpdateDTO dto) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            User updatedUser = userService.updateUserDetails(currentUserEmail, dto);
            
            if (!currentUserEmail.equals(updatedUser.getEmail())) {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String jwt = jwtUtils.generateJwtToken(authentication);
                
                String role = authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .findFirst().orElse(null);

                return ResponseEntity.ok(new JwtResponse(jwt, updatedUser.getId(), updatedUser.getName(), updatedUser.getEmail(), role));
            }

            return ResponseEntity.ok(new MessageResponse("Details updated successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequestDTO request) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            userService.changePassword(userEmail, request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok(new MessageResponse("Password updated successfully!"));
        } catch (BadCredentialsException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Incorrect current password!"));
        }
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<?> uploadProfilePicture(@RequestParam("image") MultipartFile image) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
        
        String filename = fileStorageService.save(image);
        String imageUrl = "/uploads/" + filename;
        user.setProfilePictureUrl(imageUrl);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Profile picture updated."));
    }

    @PostMapping("/banner-image")
    public ResponseEntity<?> uploadBannerImage(@RequestParam("image") MultipartFile image) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

        String filename = fileStorageService.save(image);
        String imageUrl = "/uploads/" + filename;
        user.setBannerImageUrl(imageUrl);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Banner image updated."));
    }
}