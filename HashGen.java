import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class HashGen {
  public static void main(String[] args) {
    BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
    for (String arg : args) {
      System.out.println(arg + "=" + enc.encode(arg));
    }
  }
}