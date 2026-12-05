package ma.evalsmart.identity;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.JwtException;
import ma.evalsmart.identity.security.JwtService;
import ma.evalsmart.identity.user.Role;
import ma.evalsmart.identity.user.User;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static final String SECRET = "test-secret-test-secret-test-secret-1234";

    @Test
    void generatedTokenContainsSubjectAndRole() {
        JwtService jwt = new JwtService(SECRET, 5);
        User u = new User("a@b.ma", "hash", "Alice", Role.TEACHER);
        var claims = jwt.parse(jwt.generate(u));
        assertEquals(u.getId().toString(), claims.getSubject());
        assertEquals("TEACHER", claims.get("role", String.class));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, -1);
        String token = jwt.generate(new User("a@b.ma", "hash", "Alice", Role.STUDENT));
        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = new JwtService("other-secret-other-secret-other-1234", 5)
                .generate(new User("a@b.ma", "hash", "Alice", Role.STUDENT));
        assertThrows(JwtException.class, () -> new JwtService(SECRET, 5).parse(token));
    }
}
