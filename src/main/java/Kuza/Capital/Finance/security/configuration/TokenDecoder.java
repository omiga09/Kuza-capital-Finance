package Kuza.Capital.Finance.security.configuration;


public interface TokenDecoder {
    TokenUser decode(String token);
    record TokenUser(Long userId, String email) {}
}
