package kzg;

import ethereum.ckzg4844.CKZG4844JNI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KZGTest {

    private static byte[] blob1;
    private static byte[] commitment1;
    private static byte[] proof1;
    private static byte[] blob2;
    private static byte[] commitment2;
    private static byte[] proof2;

    @BeforeAll
    public static void setup() throws Exception {
        CKZG4844JNI.loadNativeLibrary();
        CKZG4844JNI.loadTrustedSetup("src/main/resources/trusted_setup.txt", 0);

        ObjectMapper mapper = new ObjectMapper();

        JsonNode node1 = mapper.readTree(new File("src/main/resources/blob1.json"));
        blob1 = KZGDemo.hexStringToByteArray(node1.get("blob").asText());
        commitment1 = KZGDemo.hexStringToByteArray(node1.get("commitment").asText());
        proof1 = KZGDemo.hexStringToByteArray(node1.get("proof").asText());

        JsonNode node2 = mapper.readTree(new File("src/main/resources/blob2.json"));
        blob2 = KZGDemo.hexStringToByteArray(node2.get("blob").asText());
        commitment2 = KZGDemo.hexStringToByteArray(node2.get("commitment").asText());
        proof2 = KZGDemo.hexStringToByteArray(node2.get("proof").asText());
    }

    @AfterAll
    public static void teardown() {
        CKZG4844JNI.freeTrustedSetup();
    }

    @Test
    public void testValidVerification() {
        assertTrue(CKZG4844JNI.verifyBlobKzgProof(blob1, commitment1, proof1), "Blob 1 verification should pass");
        assertTrue(CKZG4844JNI.verifyBlobKzgProof(blob2, commitment2, proof2), "Blob 2 verification should pass");
    }

    @Test
    public void testInvalidCommitment() {
        byte[] invalidCommitment = Arrays.copyOf(commitment1, commitment1.length);
        invalidCommitment[0] ^= 1;
        try {
            boolean result = CKZG4844JNI.verifyBlobKzgProof(blob1, invalidCommitment, proof1);
            assertFalse(result, "Verification with invalid commitment should fail");
        } catch (ethereum.ckzg4844.CKZGException e) {
            System.out.println("Caught expected CKZGException for malformed commitment");
        }
    }

    @Test
    public void testInvalidProof() {
        byte[] invalidProof = Arrays.copyOf(proof1, proof1.length);
        invalidProof[0] ^= 1;
        try {
            boolean result = CKZG4844JNI.verifyBlobKzgProof(blob1, commitment1, invalidProof);
            assertFalse(result, "Verification with invalid proof should fail");
        } catch (ethereum.ckzg4844.CKZGException e) {
            System.out.println("Caught expected CKZGException for malformed proof");
        }
    }

    @Test
    public void testInvalidBlob() {
        byte[] invalidBlob = Arrays.copyOf(blob1, blob1.length);
        invalidBlob[0] ^= 1;
        assertFalse(CKZG4844JNI.verifyBlobKzgProof(invalidBlob, commitment1, proof1),
                "Verification with invalid blob data should fail");
    }
}
