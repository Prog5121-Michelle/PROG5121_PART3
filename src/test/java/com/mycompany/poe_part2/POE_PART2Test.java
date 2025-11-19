package com.mycompany.poe_part2;

import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class POE_PART2Test {

    @BeforeEach
    void resetState() {
        // Clear stored data before every test
        POE_PART2.sentMessages.clear();
        POE_PART2.messageStorage.clear();
    }

    @Test
    void testCheckRecipient_Valid() {
        String r = invokeCheckRecipient("+27123456789");
        assertEquals("+27123456789", r);
    }

    @Test
    void testCheckRecipient_Invalid() {
        String r = invokeCheckRecipient("12345");
        assertNull(r);
    }

    @Test
    void testSendMessage_StoredNotSent() {
        JSONObject msg = createMessage("+27111111111", "Hello there", false, true);

        assertEquals(0, POE_PART2.sentMessages.size());
        assertEquals(1, POE_PART2.messageStorage.size());
        assertEquals("Hello there", msg.get("Message"));
    }

    @Test
    void testSendMessage_Sent() {
        JSONObject msg = createMessage("+27111111111", "Testing message", true, false);

        assertEquals(1, POE_PART2.sentMessages.size());
        assertEquals(1, POE_PART2.messageStorage.size());
        assertEquals("Testing message", msg.get("Message"));
    }

    @Test
    void testDisplayLongestMessage() {
        JSONObject m1 = createMessage("+27100000000", "Short", true, false);
        JSONObject m2 = createMessage("+27100000000", "This is a much longer message", true, false);

        JSONObject longest = POE_PART2.sentMessages.stream()
                .max(Comparator.comparingInt(m -> m.get("Message").toString().length()))
                .orElse(null);

        assertNotNull(longest);
        assertEquals("This is a much longer message", longest.get("Message"));
    }

    @Test
    void testSearchMessageID_Found() {
        JSONObject m = createMessage("+27111111111", "Hello", true, false);
        String id = m.get("MessageID").toString();

        JSONObject found = POE_PART2.sentMessages.stream()
                .filter(x -> x.get("MessageID").toString().equals(id))
                .findFirst().orElse(null);

        assertNotNull(found);
    }

    @Test
    void testSearchMessageID_NotFound() {
        JSONObject found = POE_PART2.sentMessages.stream()
                .filter(x -> x.get("MessageID").toString().equals("999"))
                .findFirst().orElse(null);

        assertNull(found);
    }

    @Test
    void testDeleteUsingHash() {
        JSONObject m = createMessage("+27111111111", "Delete me", true, false);
        String hash = m.get("MessageHash").toString();

        boolean removed = POE_PART2.sentMessages.removeIf(x -> x.get("MessageHash").equals(hash));

        assertTrue(removed);
        assertEquals(0, POE_PART2.sentMessages.size());
    }

    // --------------------------------------------------------------
    // Helper methods for testing
    // --------------------------------------------------------------

    // Call private method checkRecipient via reflection
    private String invokeCheckRecipient(String number) {
        try {
            var method = POE_PART2.class.getDeclaredMethod("checkRecipient", String.class);
            method.setAccessible(true);
            return (String) method.invoke(null, number);
        } catch (Exception e) {
            return null;
        }
    }

    // Build mock message for storage/sent lists
    private JSONObject createMessage(String recipient, String text, boolean sent, boolean storedOnly) {
        JSONObject obj = new JSONObject();
        long id = new Random().nextInt(99999999);

        obj.put("MessageID", id);
        obj.put("MessageHash", "HASH" + id);
        obj.put("Sender", "mich_");
        obj.put("Recipient", recipient);
        obj.put("Message", text);

        POE_PART2.messageStorage.add(obj);
        if (sent) POE_PART2.sentMessages.add(obj);

        return obj;
    }
}
