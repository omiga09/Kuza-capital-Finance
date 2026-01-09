package Kuza.Capital.Finance.common.auth.config;


import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class AppUtils {

    private final UserRepository userRepo;
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "@#$%^&*()-_=+!";

    private static final String ALL = UPPER + LOWER + DIGITS + SPECIAL;
    private static final int PASSWORD_LENGTH = 14;

    private static final String UPPER_ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String LOWER_ALPHANUM = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final SecureRandom random = new SecureRandom();


    public static String generatePassword(int length) {
        StringBuilder password = new StringBuilder(length);

        // Ensure at least one character from each group
        password.append(UPPER.charAt(random.nextInt(UPPER.length())));
        password.append(LOWER.charAt(random.nextInt(LOWER.length())));
        password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        password.append(SPECIAL.charAt(random.nextInt(SPECIAL.length())));

        // Fill remaining characters
        for (int i = 4; i < PASSWORD_LENGTH; i++) {
            password.append(ALL.charAt(random.nextInt(ALL.length())));
        }

        // Shuffle
        return shuffleString(password.toString());
    }

    public static String generateRandom(String charset, int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(charset.charAt(RANDOM.nextInt(charset.length())));
        }
        return sb.toString();
    }

    private static String shuffleString(String input) {
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int j = random.nextInt(chars.length);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }

    public static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) return phone;
        phone = phone.trim();
        if (phone.startsWith("0")) return "255" + phone.substring(1);
        if (phone.startsWith("+")) return phone.substring(1);
        return phone;
    }

    public User currentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !"anonymousUser".equals(auth.getPrincipal()) && !auth.isAuthenticated()) return null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            return userRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        }
        return null;
    }

}

