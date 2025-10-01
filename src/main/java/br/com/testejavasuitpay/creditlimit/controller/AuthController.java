package br.com.testejavasuitpay.creditlimit.controller;

import br.com.testejavasuitpay.creditlimit.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

record LoginRequest(@NotBlank String username, @NotBlank String password) {}
record RefreshRequest(@NotBlank String refreshToken) {}

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) { this.authService = authService; }

	@PostMapping("/login")
	public ResponseEntity<AuthService.Tokens> login(@RequestBody LoginRequest req) {
		return ResponseEntity.ok(authService.login(req.username(), req.password()));
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthService.Tokens> refresh(@RequestBody RefreshRequest req) {
		return ResponseEntity.ok(authService.refresh(req.refreshToken()));
	}
}


