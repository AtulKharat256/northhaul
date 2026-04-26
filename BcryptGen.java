public class BcryptGen { public static void main(String[] args) throws Exception { System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("root123")); } }
