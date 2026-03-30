package uk.ac.rhul.cs2810.team28.controller.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.springframework.test.util.ReflectionTestUtils;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationController authController;

    private User testUser;
    private Authentication mockAuth;

    @BeforeEach
    void setUp() {
        testUser = new User();

        // Use reflection to set the private ID field without needing a setter
        ReflectionTestUtils.setField(testUser, "id", 1L);

        testUser.setUsername("testuser");
        testUser.setName("Test Name");
        testUser.setRole("WAITER");

        mockAuth = mock(Authentication.class);
    }

    // ==========================================
    // SIGNUP TESTS
    // ==========================================

    @Test
    void signup_InvalidPayloads_ReturnsBadRequest() {
        // We systematically test every boolean branch of the massive if() statement

        // 1. null request
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(null).getStatusCode());

        AuthenticationController.SignupRequest req = new AuthenticationController.SignupRequest();

        // 2. null username
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 3. null password
        req.username = "user";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 4. null fullName
        req.password = "pass";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 5. null role
        req.fullName = "name";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 6. empty username
        req.role = "WAITER";
        req.username = "   ";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 7. empty password
        req.username = "user";
        req.password = "   ";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 8. empty fullName
        req.password = "pass";
        req.fullName = "";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());

        // 9. empty role
        req.fullName = "name";
        req.role = "  ";
        assertEquals(HttpStatus.BAD_REQUEST, authController.signup(req).getStatusCode());
    }

    @Test
    void signup_UsernameAlreadyExists_ReturnsConflict() {
        AuthenticationController.SignupRequest req = createValidRequest();

        when(userRepository.findByUsername(req.username)).thenReturn(Optional.of(testUser));

        ResponseEntity<?> response = authController.signup(req);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Username already exists.", response.getBody());
    }

    @Test
    void signup_InvalidRole_ReturnsBadRequest() {
        AuthenticationController.SignupRequest req = createValidRequest();
        req.role = "CUSTOMER"; // Invalid role

        when(userRepository.findByUsername(req.username)).thenReturn(Optional.empty());

        ResponseEntity<?> response = authController.signup(req);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Role must be WAITER, KITCHEN, or MANAGER.", response.getBody());
    }

    @Test
    void signup_ValidPayload_SavesAndReturnsUser() {
        AuthenticationController.SignupRequest req = createValidRequest();

        when(userRepository.findByUsername(req.username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(req.password)).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<?> response = authController.signup(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthenticationController.LoginResponse);

        AuthenticationController.LoginResponse body = (AuthenticationController.LoginResponse) response.getBody();
        assertEquals(1L, body.staffId);
        assertEquals("testuser", body.username);
        assertEquals("WAITER", body.role);
    }

    private AuthenticationController.SignupRequest createValidRequest() {
        AuthenticationController.SignupRequest req = new AuthenticationController.SignupRequest();
        req.username = "newuser";
        req.password = "password123";
        req.fullName = "New User";
        req.role = "WAITER";
        return req;
    }

    // ==========================================
    // LOGIN & ME TESTS
    // ==========================================

    @Test
    void login_UserExistsInDb_ReturnsMappedData() {
        when(mockAuth.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        ResponseEntity<AuthenticationController.LoginResponse> response = authController.login(mockAuth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().staffId);
        assertEquals("testuser", response.getBody().username);
        assertEquals("WAITER", response.getBody().role);
        assertEquals("Test Name", response.getBody().name);
    }

    @Test
    void login_UserNotInDb_ReturnsExtractedData() {
        when(mockAuth.getName()).thenReturn("unknownuser");
        when(userRepository.findByUsername("unknownuser")).thenReturn(Optional.empty());

        // Mock the Authorities to hit the startsWith("ROLE_") branch
        GrantedAuthority roleAuth = () -> "ROLE_MANAGER";
        doReturn(List.of(roleAuth)).when(mockAuth).getAuthorities();

        ResponseEntity<AuthenticationController.LoginResponse> response = authController.login(mockAuth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody().staffId);
        assertEquals("unknownuser", response.getBody().username);
        assertEquals("MANAGER", response.getBody().role);
        assertEquals("Unknown", response.getBody().name);
    }

    @Test
    void me_UserExistsInDb_ReturnsMappedData() {
        when(mockAuth.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        ResponseEntity<AuthenticationController.LoginResponse> response = authController.me(mockAuth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().staffId);
        assertEquals("testuser", response.getBody().username);
    }

    @Test
    void me_UserNotInDb_ReturnsExtractedData() {
        when(mockAuth.getName()).thenReturn("unknownuser");
        when(userRepository.findByUsername("unknownuser")).thenReturn(Optional.empty());

        GrantedAuthority roleAuth = () -> "ROLE_KITCHEN";
        doReturn(List.of(roleAuth)).when(mockAuth).getAuthorities();

        ResponseEntity<AuthenticationController.LoginResponse> response = authController.me(mockAuth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody().staffId);
        assertEquals("unknownuser", response.getBody().username);
        assertEquals("KITCHEN", response.getBody().role);
    }

    @Test
    void logout_ReturnsNoContent() {
        assertEquals(HttpStatus.NO_CONTENT, authController.logout().getStatusCode());
    }

    // ==========================================
    // EXTRACT ROLE HIDDEN BRANCHES (Reflection)
    // ==========================================

    @Test
    void extractRole_HiddenBranches_ViaReflection() throws Exception {
        // Because extractRole is private and its 'null' check is logically unreachable via public methods,
        // we use reflection to force the branches to execute for 100% JaCoCo coverage.
        Method extractRoleMethod = AuthenticationController.class.getDeclaredMethod("extractRole", Authentication.class);
        extractRoleMethod.setAccessible(true);

        // Branch 1: authentication is null
        assertEquals("UNKNOWN", extractRoleMethod.invoke(authController, new Object[]{null}));

        // Branch 2: getAuthorities is null
        when(mockAuth.getAuthorities()).thenReturn(null);
        assertEquals("UNKNOWN", extractRoleMethod.invoke(authController, mockAuth));

        // Branch 3: Authority is null, or doesn't start with "ROLE_"
        GrantedAuthority nullAuth = () -> null;
        GrantedAuthority plainAuth = () -> "USER_NO_PREFIX";

        doReturn(List.of(nullAuth, plainAuth)).when(mockAuth).getAuthorities();
        assertEquals("UNKNOWN", extractRoleMethod.invoke(authController, mockAuth));
    }

    // ==========================================
    // DTO TESTS
    // ==========================================

    @Test
    void testSignupRequestAndLoginResponse() {
        AuthenticationController.SignupRequest request = new AuthenticationController.SignupRequest();
        request.fullName = "John Doe";
        assertEquals("John Doe", request.fullName);

        AuthenticationController.LoginResponse response = new AuthenticationController.LoginResponse(5L, "jdoe", "WAITER", "John");
        assertEquals(5L, response.staffId);
        assertEquals("jdoe", response.username);
        assertEquals("WAITER", response.role);
        assertEquals("John", response.name);
    }
}