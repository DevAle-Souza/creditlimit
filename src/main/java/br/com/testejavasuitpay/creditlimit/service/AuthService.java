package br.com.testejavasuitpay.creditlimit.service;

import br.com.testejavasuitpay.creditlimit.domain.UserAccount;
import br.com.testejavasuitpay.creditlimit.repository.UserAccountRepository;
import br.com.testejavasuitpay.creditlimit.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final UserAccountRepository users;
	private final PasswordEncoder encoder;
	private final JwtService jwt;

	public AuthService(UserAccountRepository users, PasswordEncoder encoder, JwtService jwt) {
		this.users = users;
		this.encoder = encoder;
		this.jwt = jwt;
	}

	public record Tokens(String accessToken, String refreshToken, java.util.Set<String> roles) {}

	public Tokens login(String username, String password) {
		UserAccount u = users.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));
		if (!u.isEnabled() || !encoder.matches(password, u.getPasswordHash())) {
			throw new IllegalArgumentException("Credenciais inválidas");
		}
		String rolesCsv = String.join(",", u.getRoles());
		String access = jwt.generateAccess(username, rolesCsv);
		String refresh = jwt.generateRefresh(username);
		return new Tokens(access, refresh, u.getRoles());
	}

	public Tokens refresh(String refreshToken) {
		var jws = jwt.parse(refreshToken);
		String username = jws.getBody().getSubject();
		UserAccount u = users.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
		String rolesCsv = String.join(",", u.getRoles());
		String access = jwt.generateAccess(username, rolesCsv);
		String refresh = jwt.generateRefresh(username);
		return new Tokens(access, refresh, u.getRoles());
	}
}


