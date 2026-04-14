import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;


class UserValidatorTest {
    private final UserValidator validator = new UserValidator();


    @ParameterizedTest
    @CsvSource({
            "false, false, false, NAME_ERROR",
            "false, true,  true,  NAME_ERROR",
            "true,  false, false, EMAIL_ERROR",
            "true,  true,  false, EMAIL_ERROR",
            "true,  true,  true,  SUCCESS"
    })
    void testAddUserRules(boolean x1, boolean x2, boolean x3, String expected) {
        assertEquals(expected, validator.getAddUserResult(x1, x2, x3));
    }
}
