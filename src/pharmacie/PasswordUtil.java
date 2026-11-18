package pharmacie;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;
/** PBKDF2 : salt aléatoire, comparaison constante; format pbkdf2$iterations$salt$hash. */
public final class PasswordUtil {
    private PasswordUtil(){}
    public static String hash(char[] password){
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return "pbkdf2$210000$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(derive(password,salt,210000));
    }
    private static byte[] derive(char[] pass,byte[] salt,int rounds){
        PBEKeySpec spec=new PBEKeySpec(pass,salt,rounds,256);
        try {return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
        catch(Exception ex){throw new IllegalStateException("PBKDF2 indisponible",ex);}
        finally {spec.clearPassword();}
    }
    public static boolean verify(char[] password,String stored){
        try{
            String[] parts=stored.split("\\$");
            if(parts.length!=4 || !parts[0].equals("pbkdf2"))return false;
            int iterations=Integer.parseInt(parts[1]);
            if(iterations<100000||iterations>1000000)return false;
            byte[] salt=Base64.getDecoder().decode(parts[2]);
            byte[] expected=Base64.getDecoder().decode(parts[3]);
            return java.security.MessageDigest.isEqual(expected,derive(password,salt,iterations));
        }catch(IllegalArgumentException ex){return false;}
    }
}
