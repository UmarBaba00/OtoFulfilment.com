package Utility;

public class EncryptMain {
    public static void main(String[] args) throws Exception {
        String encrypted = EncryptionUtil.encrypt("Oto@1234");
        System.out.println("Encrypted password: " + encrypted);
    }
}
