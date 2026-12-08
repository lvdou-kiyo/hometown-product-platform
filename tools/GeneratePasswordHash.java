import org.springframework.security.crypto.bcrypt.BCrypt;

public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = args.length == 0 ? "123456" : args[0];
        System.out.println(BCrypt.hashpw(password, BCrypt.gensalt(10)));
    }
}
