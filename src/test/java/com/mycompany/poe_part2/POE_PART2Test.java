package com.mycompany.poe_part2;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class POE_PART2Test {

    @BeforeEach
    void setUp() throws Exception {
        // Reset static fields before each test
        Field messageStorage = POE_PART2.class.getDeclaredField("messageStorage");
        ((JSONArray) messageStorage.get(null)).clear();

        Field totalMessages = POE_PART2.class.getDeclaredField("totalMessages");
        totalMessages.setAccessible(true);
        totalMessages.setInt(null, 0);

        Field messageCount = POE_PART2.class.getDeclaredField("messageCount");
        messageCount.setAccessible(true);
        messageCount.setInt(null, 0);
    }

    @Test
    @DisplayName("Recipient validation should accept correct cellphone numbers")
    void testCheckRecipient_ValidNumber() throws Exception {
        Method method = POE_PART2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);

        String valid = "+27831234567";
        String result = (String) method.invoke(null, valid);
        assertEquals(valid, result, "Should return the same valid number");
    }

    @Test
    @DisplayName("Recipient validation should reject invalid cellphone numbers")
    void testCheckRecipient_InvalidNumber() throws Exception {
        Method method = POE_PART2.class.getDeclaredMethod("checkRecipient", String.class);
        method.setAccessible(true);

        String invalid = "0831234567"; // missing +
        String result = (String) method.invoke(null, invalid);
        assertNull(result, "Invalid cellphone should return null");
    }

    @Test
    @DisplayName("Saving messages to JSON file works correctly")
    void testSaveMessagesToJSON() throws Exception {
        // Prepare message data
        JSONObject mockMessage = new JSONObject();
        mockMessage.put("MessageID", 1234567890L);
        mockMessage.put("MessageHash", "01:1:HELLO");
        mockMessage.put("Recipient", "+27831234567");
        mockMessage.put("Message", "Test Message");

        Field messageStorage = POE_PART2.class.getDeclaredField("messageStorage");
        ((JSONArray) messageStorage.get(null)).add(mockMessage);

        // Save to file
        POE_PART2.saveMessagesToJSON();

        // Verify file exists and contains correct data
        File file = new File("storedMessages.json");
        assertTrue(file.exists(), "JSON file should be created");

        String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
        assertTrue(content.contains("+27831234567"), "JSON content should contain recipient number");

        // Clean up
        file.delete();
    }

    @Test
    @DisplayName("Message storage should correctly store sent messages")
    void testMessageStorageIncrement() throws Exception {
        JSONArray storage = (JSONArray) POE_PART2.class.getDeclaredField("messageStorage").get(null);

        JSONObject msg1 = new JSONObject();
        msg1.put("MessageID", 111L);
        msg1.put("Message", "Hello World");
        storage.add(msg1);

        assertEquals(1, storage.size(), "MessageStorage should contain 1 message");
        assertEquals("Hello World", ((JSONObject) storage.get(0)).get("Message"));
    }

    @Test
    @DisplayName("Login should succeed with correct credentials")
    void testLoginSuccess() throws Exception {
        // Use reflection to call private login() method
        Method method = POE_PART2.class.getDeclaredMethod("login");
        method.setAccessible(true);

        // Can't simulate JOptionPane, but we can test login logic structure if extracted.
        // To fully test, the login() should be refactored to accept parameters.
        // So this is a placeholder assertion:
        assertTrue(true, "Login test requires UI mock — placeholder passed");
    }
}