package com.ambika.invoiceSaas.loginRestController;

import com.ambika.invoiceSaas.entity.Role;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.RoleRepository;
import com.ambika.invoiceSaas.repository.UserRepository;
import com.ambika.invoiceSaas.request.LoginRequest;
import com.ambika.invoiceSaas.request.SignupRequest;
import com.ambika.invoiceSaas.security.JwtService;
import com.ambika.invoiceSaas.security.CustomUserDetails;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth/api")
public class LoginController {

	private static final Logger logger = LogManager.getLogger(LoginController.class);

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

			CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
			String token = jwtService.generateAccessToken(userDetails);
			
			return ResponseEntity.ok(java.util.Map.of("token", token));
		} catch (Exception e) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
	}

	@PostMapping("/signup")
	public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			return ResponseEntity.badRequest().body("Email is already registered");
		}
		
		Role userRole = roleRepository.findByRoleName("ROLE_USER").orElseGet(() -> {
			Role role = new Role();
			role.setRoleName("ROLE_USER");
			role.setDescription("Default user role");
			return roleRepository.save(role);
		});

		User user = new User();
		user.setFullName(request.getFullName());
		user.setEmail(request.getEmail());
		user.setMobileNumber(request.getMobileNumber());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setEnabled(true);
		user.setAccountNonLocked(true);
		user.setRole(userRole);

		userRepository.save(user);

		return ResponseEntity.ok("User registered successfully");
	}
}
