import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Scanner;

public class CryptoUtilityApp {

    private static final Scanner scanner = new Scanner(System.in); // Declaring scanner object
    private static KeyPair keyPair; // Stores the public and private keys.

    public static void main(String[] args) {
        generateKeyPair();

        while (true) {

            // main menu
            System.out.println("");
            System.out.println("===== Secure Hashing and Encryption App =====");
            System.out.println("1. SHA-256 Hash");
            System.out.println("2. Caesar Cipher");
            System.out.println("3. Digital Signature");
            System.out.println("4. Exit");

            System.out.print("Choose using the numbers >>> ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) { // in the case that 'choice' equals...
                case 1: 
                    hashMenu();
                    break;
                case 2:
                    cesarMenu();
                    break;
                case 3:
                    signatureMenu();
                    break;
                case 4:
                    System.out.println("Operation 'Aight Imma Head Out' in progress...");
                    scanner.close();
                    return;
                default: // if anything else,
                    System.out.println("Wrong answer.");
            }
        }
    }

    // Hashing Menu
    public static void hashMenu() {
        System.out.print("Enter text to hash >>> ");
        String input = scanner.nextLine(); // reading user input to be hashed

        try { // this try statement is so the code stops screaming at me ;-;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8)); // create the hashing engine

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }

            System.out.println("SHA-256 Hash:");
            System.out.println(hexString.toString());

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Hashing error: " + e.getMessage());
        }
    }

    // Cesar Cipher Menu
    public static void cesarMenu() {
        System.out.print("Shift value >>> ");
        int shift = scanner.nextInt(); // user input how many characters over the text should be shifted
        scanner.nextLine();

        System.out.print("Enter text >>> ");
        String text = scanner.nextLine(); // detecting user text to be encrypted

        String result = caesarCipher(text, shift);
        System.out.println("Result: " + result);
    }

    public static String caesarCipher(String text, int shift) {
        StringBuilder result = new StringBuilder();

        for (char ch : text.toCharArray()) {
            if (Character.isLetter(ch)) {
                char base = Character.isUpperCase(ch) ? 'A' : 'a';
                ch = (char) ((ch - base + shift + 26) % 26 + base);
            }
            result.append(ch);
        }

        return result.toString();
    }

    // Signature menu
    public static void signatureMenu() {
        try {
            System.out.print("Enter message to sign >>> ");
            String message = scanner.nextLine();

            byte[] signature = signMessage(message);

            System.out.println("Digital Signature:");
            System.out.println(bytesToHex(signature));

            boolean verified = verifySignature(message, signature);

            System.out.println("Verification Result: " + verified);

        } catch (Exception e) {
            System.out.println("Signature error: " + e.getMessage());
        }
    }

    // Generates until an exception is thrown.
    public static void generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            keyPair = keyGen.generateKeyPair();
        } catch (Exception e) {
            System.out.println("Key generation failed.");
        }
    }

    public static byte[] signMessage(String message) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA"); // private key
        signature.initSign(keyPair.getPrivate());// Initialize signature
        signature.update(message.getBytes(StandardCharsets.UTF_8));
        return signature.sign();
    }

    // Verifies the signature
    public static boolean verifySignature(String message, byte[] sigBytes) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(keyPair.getPublic()); 
        signature.update(message.getBytes(StandardCharsets.UTF_8));
        return signature.verify(sigBytes); // if the message changes then return false
    }

    // Converts bytes to Hexadecimal
    public static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}