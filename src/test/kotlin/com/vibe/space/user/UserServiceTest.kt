package com.vibe.space.user

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import com.vibe.space.user.internal.repository.UserRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var userRepository: UserRepository

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
    }

    @Test
    fun `사용자를 생성할 수 있다`() {
        // given
        val email = "test@example.com"
        val username = "testuser"
        val passwordHash = "hashedPassword"

        // when
        val user = userService.createUser(
            email = email,
            username = username,
            passwordHash = passwordHash,
            nickname = "Test User"
        )

        // then
        assertThat(user.id).isNotNull
        assertThat(user.email).isEqualTo(email)
        assertThat(user.username).isEqualTo(username)
        assertThat(user.nickname).isEqualTo("Test User")
        assertThat(user.active).isTrue
        assertThat(user.role).isEqualTo(UserRole.CUSTOMER)
    }

    @Test
    fun `중복된 이메일로 사용자를 생성할 수 없다`() {
        // given
        val email = "duplicate@example.com"
        userService.createUser(
            email = email,
            username = "user1",
            passwordHash = "hash1"
        )

        // when & then
        assertThatThrownBy {
            userService.createUser(
                email = email,
                username = "user2",
                passwordHash = "hash2"
            )
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Email already exists")
    }

    @Test
    fun `중복된 사용자명으로 사용자를 생성할 수 없다`() {
        // given
        val username = "duplicateuser"
        userService.createUser(
            email = "user1@example.com",
            username = username,
            passwordHash = "hash1"
        )

        // when & then
        assertThatThrownBy {
            userService.createUser(
                email = "user2@example.com",
                username = username,
                passwordHash = "hash2"
            )
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username already exists")
    }

    @Test
    fun `이메일로 사용자를 조회할 수 있다`() {
        // given
        val email = "find@example.com"
        userService.createUser(
            email = email,
            username = "finduser",
            passwordHash = "hash"
        )

        // when
        val foundUser = userService.getUserByEmail(email)

        // then
        assertThat(foundUser).isNotNull
        assertThat(foundUser?.email).isEqualTo(email)
    }

    @Test
    fun `사용자명으로 사용자를 조회할 수 있다`() {
        // given
        val username = "searchuser"
        userService.createUser(
            email = "search@example.com",
            username = username,
            passwordHash = "hash"
        )

        // when
        val foundUser = userService.getUserByUsername(username)

        // then
        assertThat(foundUser).isNotNull
        assertThat(foundUser?.username).isEqualTo(username)
    }

    @Test
    fun `사용자 정보를 업데이트할 수 있다`() {
        // given
        val user = userService.createUser(
            email = "update@example.com",
            username = "updateuser",
            passwordHash = "hash"
        )

        // when
        val updatedUser = userService.updateUser(
            id = user.id!!,
            nickname = "Updated Name",
            introduction = "Updated bio",
            profileImageUrl = "https://example.com/avatar.jpg"
        )

        // then
        assertThat(updatedUser).isNotNull
        assertThat(updatedUser?.nickname).isEqualTo("Updated Name")
        assertThat(updatedUser?.introduction).isEqualTo("Updated bio")
        assertThat(updatedUser?.profileImageUrl).isEqualTo("https://example.com/avatar.jpg")
    }

    @Test
    fun `사용자 역할을 변경할 수 있다`() {
        // given
        val user = userService.createUser(
            email = "role@example.com",
            username = "roleuser",
            passwordHash = "hash"
        )

        // when
        val updatedUser = userService.changeUserRole(user.id!!, UserRole.CREATOR)

        // then
        assertThat(updatedUser).isNotNull
        assertThat(updatedUser?.role).isEqualTo(UserRole.CREATOR)
    }

    @Test
    fun `사용자를 비활성화할 수 있다`() {
        // given
        val user = userService.createUser(
            email = "deactivate@example.com",
            username = "deactivateuser",
            passwordHash = "hash"
        )

        // when
        val result = userService.deactivateUser(user.id!!)

        // then
        assertThat(result).isTrue
        val deactivatedUser = userService.getUserById(user.id!!)
        assertThat(deactivatedUser?.active).isFalse
    }

    @Test
    fun `사용자를 소프트 삭제할 수 있다`() {
        // given
        val user = userService.createUser(
            email = "delete@example.com",
            username = "deleteuser",
            passwordHash = "hash"
        )

        // when
        val result = userService.softDeleteUser(user.id!!)

        // then
        assertThat(result).isTrue
        // Soft-deleted users are not returned by getUserById (filtered in service layer)
        val deletedUser = userService.getUserById(user.id!!)
        assertThat(deletedUser).isNull()
    }

    @Test
    fun `활성 사용자만 조회할 수 있다`() {
        // given
        val activeUser = userService.createUser(
            email = "active@example.com",
            username = "activeuser",
            passwordHash = "hash"
        )
        val inactiveUser = userService.createUser(
            email = "inactive@example.com",
            username = "inactiveuser",
            passwordHash = "hash"
        )
        userService.deactivateUser(inactiveUser.id!!)

        // when
        val activeUsers = userService.getActiveUsers()

        // then
        assertThat(activeUsers).hasSize(1)
        assertThat(activeUsers[0].id).isEqualTo(activeUser.id)
    }
}
