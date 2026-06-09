package mth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mth.models.JwtTokens;

@Repository
public interface JwtTokensRepository extends JpaRepository<JwtTokens, Long> {
	public JwtTokens findByToken(String token);
}
