import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

/** Standalone verifier for distribution artifacts. Run with a trusted JDK 21. */
final class ReleaseIntegrity {
    private static final String MANIFEST_SUFFIX = ".integrity";
    private static final String SIGNATURE_SUFFIX = ".integrity.sig";
    private static final String CHECKSUM_SUFFIX = ".sha256";

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("self-test")) {
            selfTest();
            return;
        }
        if (args.length == 3 && args[0].equals("verify")) {
            Path jar = Path.of(args[1]);
            PublicKey publicKey = readPublicKey(Path.of(args[2]));
            verify(jar, readBounded(sidecar(jar, MANIFEST_SUFFIX), 1024),
                    readBounded(sidecar(jar, SIGNATURE_SUFFIX), 64), publicKey);
            System.out.println("Card2K release verified: " + jar.getFileName());
            return;
        }
        if (args.length == 5 && args[0].equals("package")) {
            packageRelease(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]), Path.of(args[4]));
            return;
        }
        throw new IllegalArgumentException("Usage: verify <jar> <trusted-public-key.pem> | "
                + "package <candidate> <release-jar> <private-key.pem> <trusted-public-key.pem> | self-test");
    }

    private static void packageRelease(Path source, Path target, Path privateKeyPath, Path publicKeyPath)
            throws IOException, GeneralSecurityException {
        PublicKey publicKey = readPublicKey(publicKeyPath);
        PrivateKey privateKey = readPrivateKey(privateKeyPath);
        Path parent = target.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path stage = Files.createTempDirectory(parent, ".card2k-release-");
        Path jar = stage.resolve(target.getFileName());
        Path manifestFile = sidecar(jar, MANIFEST_SUFFIX);
        Path signatureFile = sidecar(jar, SIGNATURE_SUFFIX);
        Path checksumFile = sidecar(jar, CHECKSUM_SUFFIX);
        try {
            Files.copy(source, jar);
            String hash = sha256(jar);
            byte[] manifest = manifest(jar, hash);
            byte[] signature = sign(manifest, privateKey);
            verify(jar, manifest, signature, publicKey);
            Files.write(manifestFile, manifest);
            Files.write(signatureFile, signature);
            Files.writeString(checksumFile, hash + "  " + jar.getFileName() + "\n", StandardCharsets.US_ASCII);
            replace(manifestFile, sidecar(target, MANIFEST_SUFFIX));
            replace(signatureFile, sidecar(target, SIGNATURE_SUFFIX));
            replace(checksumFile, sidecar(target, CHECKSUM_SUFFIX));
            replace(jar, target);
            System.out.println("Card2K release packaged: " + target);
        } finally {
            Files.deleteIfExists(checksumFile);
            Files.deleteIfExists(signatureFile);
            Files.deleteIfExists(manifestFile);
            Files.deleteIfExists(jar);
            Files.deleteIfExists(stage);
        }
    }

    private static byte[] manifest(Path jar, String hash) throws IOException {
        String name = jar.getFileName().toString();
        if (!name.matches("Card2K-[0-9][A-Za-z0-9.+-]*\\.jar")) {
            throw new IOException("Invalid Card2K release filename");
        }
        String text = "CARD2K-RELEASE-V1\nartifact=" + name + "\nsize=" + Files.size(jar) + "\nsha256=" + hash + "\n";
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static String sha256(Path jar) throws IOException, GeneralSecurityException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (DigestInputStream input = new DigestInputStream(Files.newInputStream(jar), digest)) {
            input.transferTo(OutputStream.nullOutputStream());
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static byte[] sign(byte[] manifest, PrivateKey key) throws GeneralSecurityException {
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(key);
        signer.update(manifest);
        return signer.sign();
    }

    private static void verify(Path jar, byte[] manifest, byte[] signed, PublicKey key)
            throws IOException, GeneralSecurityException {
        Signature verifier = Signature.getInstance("Ed25519");
        verifier.initVerify(key);
        verifier.update(manifest);
        if (signed.length != 64 || !verifier.verify(signed)) {
            throw new SignatureException("Card2K integrity manifest signature is invalid");
        }
        if (!MessageDigest.isEqual(manifest, manifest(jar, sha256(jar)))) {
            throw new SignatureException("Card2K JAR name, size or SHA-256 differs from the signed manifest");
        }
    }

    private static PublicKey readPublicKey(Path path) throws IOException, GeneralSecurityException {
        return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(readPem(path, "PUBLIC KEY")));
    }

    private static PrivateKey readPrivateKey(Path path) throws IOException, GeneralSecurityException {
        byte[] der = readPem(path, "PRIVATE KEY");
        try {
            return KeyFactory.getInstance("Ed25519").generatePrivate(new PKCS8EncodedKeySpec(der));
        } finally {
            Arrays.fill(der, (byte) 0);
        }
    }

    private static byte[] readPem(Path path, String label) throws IOException {
        String start = "-----BEGIN " + label + "-----";
        String end = "-----END " + label + "-----";
        String text = new String(readBounded(path, 2048), StandardCharsets.US_ASCII).strip();
        if (!text.startsWith(start) || !text.endsWith(end)) {
            throw new IOException("Expected PEM " + label);
        }
        try {
            return Base64.getDecoder().decode(text.substring(start.length(), text.length() - end.length())
                    .replaceAll("\\s", ""));
        } catch (IllegalArgumentException malformed) {
            throw new IOException("Invalid PEM " + label, malformed);
        }
    }

    private static byte[] readBounded(Path path, int maximum) throws IOException {
        try (var input = Files.newInputStream(path)) {
            byte[] content = input.readNBytes(maximum + 1);
            if (content.length > maximum) throw new IOException("File exceeds the supported size: " + path.getFileName());
            return content;
        }
    }

    private static Path sidecar(Path jar, String suffix) {
        return jar.resolveSibling(jar.getFileName() + suffix);
    }

    private static void replace(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException unavailable) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void selfTest() throws Exception {
        var generator = KeyPairGenerator.getInstance("Ed25519");
        var signing = generator.generateKeyPair();
        var other = generator.generateKeyPair();
        Path folder = Files.createTempDirectory("card2k-integrity-test-");
        Path jar = folder.resolve("Card2K-0.0.0.jar");
        try {
            byte[] original = {1, 2, 3};
            Files.write(jar, original);
            byte[] manifest = manifest(jar, sha256(jar));
            byte[] signature = sign(manifest, signing.getPrivate());
            verify(jar, manifest, signature, signing.getPublic());
            reject(jar, manifest, signature, other.getPublic());
            byte[] forged = signature.clone();
            forged[0] ^= 1;
            reject(jar, manifest, forged, signing.getPublic());
            reject(jar, manifest, Arrays.copyOf(signature, 63), signing.getPublic());
            byte[] modified = manifest.clone();
            modified[modified.length - 2] ^= 1;
            reject(jar, modified, signature, signing.getPublic());
            Files.write(jar, new byte[]{1, 2, 4});
            reject(jar, manifest, signature, signing.getPublic());
            reject(jar, manifest(jar, sha256(jar)), signature, signing.getPublic());
            Files.write(jar, new byte[]{1, 2, 3, 4});
            reject(jar, manifest, signature, signing.getPublic());
        } finally {
            Files.deleteIfExists(jar);
            Files.deleteIfExists(folder);
        }
        System.out.println("Card2K integrity tests passed (valid release and six invalid cases)");
    }

    private static void reject(Path jar, byte[] manifest, byte[] signature, PublicKey key)
            throws IOException, GeneralSecurityException {
        try {
            verify(jar, manifest, signature, key);
        } catch (SignatureException rejected) {
            return;
        }
        throw new AssertionError("Invalid Card2K release was accepted");
    }
}
