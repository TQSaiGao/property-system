package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.UserResponse
import me.tq.property_system.service.UserServiceJooq
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@Tag(
        name = "User Management",
        description = "User management related interfaces (requires admin permission)"
)
@RestController
@RequestMapping("/users")
@SecurityRequirement(name = "bearerAuth")
class UserController(private val userService: UserServiceJooq) {

    @Operation(summary = "Get All Users", description = "Get all users in the system")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllUsers(@RequestParam(required = false) keyword: String?): ResponseEntity<List<UserResponse>> {
        return ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) userService.searchUsers(keyword)
            else userService.getAllUsers()
        )
    }

    @Operation(summary = "Get User by ID", description = "Get user details by user ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getUserById(@PathVariable id: Long): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserById(id))
    }

    @Operation(summary = "Get User by Username", description = "Get user details by username")
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getUserByUsername(
            @PathVariable username: String
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserByUsername(username))
    }

    @Operation(
            summary = "Update User Information",
            description = "Update information for a specific user"
    )
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateUser(
            @PathVariable id: Long,
            @RequestBody updates: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        val user =
                userService.updateUser(
                        id = id,
                        email = updates.email,
                        firstName = updates.firstName,
                        lastName = updates.lastName,
                        enabled = updates.enabled,
                        role = updates.role
                )
        return ResponseEntity.ok(user)
    }

    @Operation(summary = "Delete User", description = "Delete a user by ID")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        userService.deleteUser(id)
        return ResponseEntity.noContent().build()
    }
}

/** User update request */
data class UpdateUserRequest(
        val email: String? = null,
        val firstName: String? = null,
        val lastName: String? = null,
        val enabled: Boolean? = null,
        val role: String? = null
)
