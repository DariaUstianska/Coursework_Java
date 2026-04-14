public class UserValidator {
    public String getAddUserResult(boolean x1, boolean x2, boolean x3) {
        if (!x1) return "NAME_ERROR";
        if (!x2 || !x3) return "EMAIL_ERROR";
        return "SUCCESS";
    }
}

