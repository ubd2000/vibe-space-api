package com.vibe.space.user.security

import com.vibe.space.user.internal.repository.UserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Spring Security UserDetailsService 구현
 * 사용자 인증 정보를 로드합니다.
 *
 * Note: User 모듈의 security 패키지에 위치하여 internal repository에 접근 가능
 */
@Service
class CustomUserDetailsService(
    private val userRepository: UserRepository
) : UserDetailsService {

    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: userRepository.findByEmail(username)
            ?: throw UsernameNotFoundException("User not found with username or email: $username")

        val authorities = listOf(SimpleGrantedAuthority("ROLE_${user.role}"))

        return User(
            user.username,
            user.passwordHash,
            user.active,
            true, // accountNonExpired
            true, // credentialsNonExpired
            true, // accountNonLocked
            authorities
        )
    }
}
