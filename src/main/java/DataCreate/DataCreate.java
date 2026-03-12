package DataCreate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import com.github.javafaker.Faker;

public class DataCreate {
	
	static Faker faker = new Faker();
	static String createdDate;
	static String updatedDate;
	private static final Random RANDOM = new Random();
	public static String generateResourceJson() {
		int resourceGraphId = faker.number().numberBetween(1000, 9999);
	    String resourceName = faker.app().name();
	    String label = faker.lorem().word();
	    String resourceValue = faker.lorem().sentence();
	    String resourceId = "RES-" + faker.number().digits(5);

	    return "{\n" +
	            "  \"resourceRegistries\": [\n" +
	            "    {\n" +
	            "      \"resourceGraphId\": " + resourceGraphId + ",\n" +
	            "      \"isRemoved\": false,\n" +
	            "      \"resourceName\": \"" + resourceName + "\",\n" +
	            "      \"label\": \"" + label + "\",\n" +
	            "      \"resourceValue\": \"" + resourceValue + "\"\n" +
	            "    }\n" +
	            "  ],\n" +
	            "  \"resourceId\": \"" + resourceId + "\"\n" +
	            "}";
	}
	
	public static String generateResourceRegistriesJson(int resourceId) {

//        int resourceGraphId = faker.number().numberBetween(1, 500);
        String createdDate = java.time.Instant.now().toString();
        String resourceName = faker.name().fullName();
        String label = faker.lorem().word();
        String resourceValue = faker.lorem().sentence();

        return "{\n" +
                "  \"resourceGraphId\": " + resourceId + ",\n" +
//                "  \"createdDate\": \"" + createdDate + "\",\n" +
                "  \"isRemoved\": false,\n" +
                "  \"resourceName\": \"" + resourceName + "\",\n" +
                "  \"label\": \"" + resourceName + "\",\n" +
                "  \"resourceValue\": \"" + resourceName + "\"\n" +
                "}";
    }
	
	
	public static String generateTenantJson() {
		String name = faker.name().firstName();
//        createdDate = randomDate();

        // Construct JSON
        String json = "{\n" +
                "  \"name\": \"" + name + "\"\n" +
                "}";

        return json;
    }
	
	private static final String[] PRIVACY_OPTIONS = { "PUBLIC", "USER", "ROLE", "ONLY_ME" };
	private static final String[] MESSAGE_TYPES = { "ACTION_TICKLER", "DEFAULT", "DOODLE_TICKLER", "EDIT_TICKLER",
			"REPLY_TICKLER", "SOURCE_CODE", "TOODLE_LABELS", "TOODLE_NOFIES", "TOODLE_THEMES" };
	private static final String[] DECORATOR_LAYERS = { "INFO", "WARNING", "SUCCESS", "ERROR" };
	private static final String[] FLAG_STATUS = { "LOW", "MEDIUM", "HIGH" };
	

	public static String getRandomElement(String[] arr) {
		return arr[RANDOM.nextInt(arr.length)];
	}

	public static boolean randomBoolean() {
		return RANDOM.nextBoolean();
	}

	public static String randomDate() {
		// Create random date near today (within ±15 days)
		int offset = RANDOM.nextInt(30) - 15;
		LocalDate date = LocalDate.now().plusDays(offset);
		return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
	}

	public static String generateRandomUserId() {
		return "USR-" + (10000 + RANDOM.nextInt(90000));
	}

	public static String generateCaseId() {
		return "CASE-" + (2000 + RANDOM.nextInt(8000)) + "-Q" + (1 + RANDOM.nextInt(4));
	}

	public static String generateExternalId() {
		return "EXT-" + (1000 + RANDOM.nextInt(9999));
	}

	private static int generateRandomId() {
		return 1000 + RANDOM.nextInt(200000);
	}

	public static String generateMessageJson(int resourceId) {
		createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		updatedDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();

		String messagePrivacy = getRandomElement(PRIVACY_OPTIONS);
		String messageType = getRandomElement(MESSAGE_TYPES);
		String decoratorLayer = getRandomElement(DECORATOR_LAYERS);
		String flag = getRandomElement(FLAG_STATUS);
		String role = faker.job().position();
		 String content = faker.lorem().sentence(8);
		String userId = generateRandomUserId();
		String caseId = generateCaseId();
		String externalId = generateExternalId();
		int rootMessageId = generateRandomId();
		int parentId = generateRandomId();

		return "{\n" + "  \"createdDate\": \"" + createdDate + "\",\n" + "  \"messagePrivacy\": \"" + messagePrivacy
				+ "\",\n" + "  \"messageType\": \"" + messageType + "\",\n" + "  \"userId\": \"" + userId + "\",\n"
				+ "  \"hasCustomTemplate\": " + randomBoolean() + ",\n" + "  \"decoratorLayer\": \"" + decoratorLayer
				+ "\",\n" + "  \"hasUserRecipient\": " + randomBoolean() + ",\n" + "  \"hasChildren\": "
				+ randomBoolean() + ",\n" + "  \"isEdited\": " + randomBoolean() + ",\n" + "  \"content\": \"" + content + "\",\n" + "  \"hasAttachment\": "
				+ randomBoolean() + ",\n" + "  \"isRemoved\": " + randomBoolean() + ",\n" + "  \"caseId\": \"" + caseId
				+ "\",\n" + "  \"rootMessageId\":  \""+ rootMessageId+  "\",\n" + "  \"parentId\": " + parentId + ",\n"
				+ "  \"externalIdentifiers\": \"" + externalId + "\",\n" + "  \"resourceGraph\": {\n" + "    \"id\": \""
				+ resourceId + "\",\n" +"    \"resourceId\": \""+ faker.name().firstName() + "\"\n"+"  },\n" + "  \"flagStatus\": \"" + flag + "\",\n" + "  \"roleName\": \"" + role
				+ "\",\n" + "  \"hasCustomElement\": " + randomBoolean() + ",\n" + "  \"hasReaction\": "
				+ randomBoolean() + ",\n" + "  \"hasCustomTag\": " + randomBoolean() + "\n" + "}";
	}
	
	public static String generateAttachmentJson(int messageId) {
		// Random numbers for IDs
		int documentId = RANDOM.nextInt(100) + 1; // 1–100
		int versionId = 700000 + RANDOM.nextInt(99999); // 700000–799999
//     int messageId = RANDOM.nextInt(50) + 1; // 1–50
		createdDate =faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		// Random file paths
		String[] fileNames = { "report.pdf", "invoice.png", "document.docx", "image.jpg", "notes.txt", "diagram.svg" };
		String randomFile = fileNames[RANDOM.nextInt(fileNames.length)];
		String filePath = "C:\\\\Users\\\\cpatil\\\\Downloads\\\\" + randomFile;
		String json = "{\n" + "  \"documentId\": " + documentId + ",\n" + "  \"versionId\": " + versionId + ",\n"
				 + "  \"attachments\": [\n" + "    {\n"
				+ "      \"value\": \"" + filePath + "\"\n" + "    }\n" + "  ],\n" + "  \"message\": {\n"
				+ "    \"id\": " + messageId + "\n" + "  }\n" + "}";

		return json;
	}
	
	public static String generateBaseUserMessageJson(int messageId) {
		// Random role names
		String roleName = faker.job().title();
		createdDate =faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		updatedDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		// Random user IDs
		int userIdNum = 10000 + RANDOM.nextInt(90000);
		String userId = String.valueOf(userIdNum);
		String json = "{\n"  + "  \"roleName\": \"" + roleName
				+ "\",\n"  + "  \"message\": {\n" + "    \"id\": \""
				+ messageId + "\"\n" + "  },\n" +  "  \"messageId\": \"" + messageId+"\",\n    \"userId\": \"" + userId + "\",\n" + "  \"isRemoved\": false\n"+
				"}";

		return json;
	}

	
	public static String generateCustomElementJson(int messageId) {
		// Generate random fields
		String[] names = { "invoice_doc", "payment_doc", "credit_note", "order_summary", "tax_report" };
		String name = names[RANDOM.nextInt(names.length)];
		createdDate = randomDate();
		String[] types = { "SUGGESTION", "DOCUMENTS_INFO", "CONFIRMATION", "THUMBNAIL_INFO", "PERSONALITY" };
		String type = types[RANDOM.nextInt(types.length)];
		int invoiceNum = 2000 + RANDOM.nextInt(999);
		String payload = "Invoice#" + invoiceNum + "-PDF";
		String json = "{\n" + "  \"name\": \"" + name + "\",\n" + "  \"type\": \"" + type + "\",\n"
				  + "  \"payload\": \"" + payload + "\",\n" + "  \"messageId\": \"" + messageId + "\",\n" + "  \"isRemoved\": false,\n"
				+ "  \"message\": {\n" + "    \"id\": \"" + messageId + "\"\n" + "  }\n" + "}";

		return json;
	}
	
	public static String generateCustomTagJson(int messageId) {
		// Random content messages
//		String[] contents = { "Comment added on post", "Great job on the project!", "Please review the latest update",
//				"Nice work!", "Follow up required" };
//		String content = contents[RANDOM.nextInt(contents.length)];
		  String content = faker.lorem().sentence(6);
		// Random type
		String[] types = { "ACTION", "HASH", "REFERENCE", "USER" };
		String type = types[RANDOM.nextInt(types.length)];

		// Random payload
//		String[] payloads = { "Great job on the project!", "Needs revision", "Approved", "Please check",
//				"Urgent attention" };
//		String payload = payloads[RANDOM.nextInt(payloads.length)];
		String payload = faker.lorem().sentence(3);
		createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		// Random referenceId
		int refNum = 100 + RANDOM.nextInt(900);
		String referenceId = "COMM-REF-" + refNum;
		String json = "{\n" + "  \"content\": \"" + content + "\",\n" + "  \"type\": \"" + type + "\",\n"
				 + "  \"payload\": \"" + payload + "\",\n"+ "  \"messageId\": \"" + messageId + "\",\n" + "  \"isRemoved\": false,\n"
				+ "  \"message\": {\n" + "    \"id\": \"" + messageId + "\"\n" + "  },\n" + "  \"referenceId\": \""
				+ referenceId + "\"\n" + "}";

		return json;
	}
	
	public static String generateCustomTemplateJson(int messageId) {
		String largeValue = faker.company().buzzword();
        String smallValue = faker.commerce().material();
        String mediumValue = faker.lorem().sentence(6);
		createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		updatedDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		int customTemplateId = faker.number().numberBetween(1000, 9000);
		String[] templateTypes = { "MACRO", "MICRO", "NANO" };
		String name = faker.name().firstName();
		String templateType = templateTypes[RANDOM.nextInt(templateTypes.length)];
		String payload = faker.lorem().sentence();
        String userId = faker.name().username();
		boolean isCurrent = RANDOM.nextBoolean();
		int position = RANDOM.nextInt(10) + 1;
		return "{\n" +
        "  \"userCustomTemplates\": [\n" +
        "    {\n" +
        "      \"customTemplateId\": " + customTemplateId + ",\n" +
        "      \"createdDate\": \"" + createdDate + "\",\n" +
        "      \"payload\": \"" + payload + "\",\n" +
        "      \"type\": \"PINNED\",\n" +
        "      \"userId\": \"" + userId + "\"\n" +
        "    }\n" +
        "  ],\n" +
        "  \"messageId\": " + messageId + ",\n" +
        "  \"templateType\": \""+templateType+"\",\n" +
        "  \"largeValue\": \"" + faker.lorem().word() + "\",\n" +
        "  \"isCurrent\": false,\n" +
        "  \"smallValue\": \"" + faker.lorem().word() + "\",\n" +
        "  \"isRemoved\": false,\n" +
        "  \"createdDate\": \"" + createdDate + "\",\n" +
        "  \"name\": \"" + name + "\",\n" +
        "  \"position\": " + position + ",\n" +
        "  \"updatedDate\": \"" + updatedDate + "\",\n" +
        "  \"mediumValue\": \"" + faker.lorem().word() + "\"\n" +
        "}";
}
	public static String generateUserCustomTemplateJson(int customtemplateId) {
        // Random payload text
		String payload = faker.lorem().sentence(3);                // random short sentence
	    String userId  = "user_" + faker.number().digits(4);
        // Random userId
        String type = "PINNED";

        // Random date
        createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();

        // Construct JSON
        String json = "{\n" +
                "  \"payload\": \"" + payload + "\",\n" +
                "  \"type\": \"" + type + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"customTemplateId\":  " + customtemplateId + "\n" +
                "}";

        return json;
    }
	public static String generateReactionJson(int messageId, int resourceGraphId) {
		// Random reaction types
		String[] reactionTypes = { "LIKE", "LOVE", "CLAP", "APPROVE", "DISLIKE" };
		String reactionType = reactionTypes[RANDOM.nextInt(reactionTypes.length)];
		createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		updatedDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		
		// Random role names (emojis or actions)
		String[] roleNames = { "MODERATOR", "USER", "ADMIN", "SYSTEM" };
		String roleName = roleNames[RANDOM.nextInt(roleNames.length)];
		String messageType = getRandomElement(MESSAGE_TYPES);
		
		String messagePrivacy = getRandomElement(PRIVACY_OPTIONS);
		// Random user IDs
		int userNum = 1000 + RANDOM.nextInt(9000);
		String userId = "user_" + userNum;
		boolean hasCustomTemplate = RANDOM.nextBoolean();
	    boolean hasUserRecipient = RANDOM.nextBoolean();
	    boolean hasChildren = RANDOM.nextBoolean();
	    boolean isEdited = RANDOM.nextBoolean();
	    boolean hasAttachment = RANDOM.nextBoolean();
	    boolean isRemoved = RANDOM.nextBoolean();
	    boolean hasCustomElement = RANDOM.nextBoolean();
	    boolean hasReaction = RANDOM.nextBoolean();
	    boolean hasCustomTag = RANDOM.nextBoolean();
	    int rootMessageId = 1000 + RANDOM.nextInt(9000);
	    int parentId = 1000 + RANDOM.nextInt(9000);
	    String caseId = generateCaseId();
	    String externalId = generateExternalId();
	    String flag = getRandomElement(FLAG_STATUS);
		String json =
	            "{\n" +
	            "  \"message\": {\n" +
	            "    \"id\": " + messageId + ",\n" +
	            "    \"resourceGraph_id\": " + resourceGraphId + ",\n" +
	            "    \"hasCustomTemplate\": " + hasCustomTemplate + ",\n" +
	            "    \"decoratorLayer\": \"" + faker.lorem().word() + "\",\n" +
	            "    \"hasUserRecipient\": " + hasUserRecipient + ",\n" +
	            "    \"hasChildren\": " + hasChildren + ",\n" +
	            "    \"isEdited\": " + isEdited + ",\n" +
	            "    \"updatedDate\": \"" + updatedDate + "\",\n" +
	            "    \"content\": \"" + faker.lorem().sentence() + "\",\n" +
	            "    \"hasAttachment\": " + hasAttachment + ",\n" +
	            "    \"isRemoved\": " + isRemoved + ",\n" +
	            "    \"messageType\": \"" + messageType + "\",\n" +
	            "    \"messagePrivacy\": \"" + messagePrivacy + "\",\n" +
	            "    \"caseId\": \"" +caseId + "\",\n" +
	            "    \"userId\": \"" + userId + "\",\n" +
	            "    \"rootMessageId\": " + rootMessageId + ",\n" +
	            "    \"parentId\": " + parentId + ",\n" +
	            "    \"externalIdentifiers\": \"" + externalId + "\",\n" +
	            "    \"createdDate\": \"" + createdDate + "\",\n" +
	            "    \"flagStatus\": \"" + flag + "\",\n" +
	            "    \"roleName\": \"" + roleName + "\",\n" +
	            "    \"hasCustomElement\": " + hasCustomElement + ",\n" +
	            "    \"hasReaction\": " + hasReaction + ",\n" +
	            "    \"hasCustomTag\": " + hasCustomTag + "\n" +
	            "  },\n" +
	            "  \"message_id\": " + messageId + ",\n" +
	            "  \"createdDate\": \"" + createdDate + "\",\n" +
	            "  \"reactionType\": \"" + reactionType + "\",\n" +
	            "  \"roleName\": \"" + roleName + "\",\n" +
	            "  \"updatedDate\": \"" + updatedDate + "\",\n" +
	            "  \"userId\": \"" + userId + "\"\n" +
	            "}";

	    return json;
	}
	
	
	public static String generateUserRecipientJson(int messageId) {
        // Random read states
        String[] readStates = {"READ", "UNREAD"};
        String readState = readStates[RANDOM.nextInt(readStates.length)];

        // Random role names
        String[] roleNames = {"Admin", "User", "Moderator", "Reviewer"};
        String roleName = roleNames[RANDOM.nextInt(roleNames.length)];

        // Random user ID
        int userNum = 1000 + RANDOM.nextInt(9000);
        String userId = "user_" + userNum;
        String messageType = getRandomElement(MESSAGE_TYPES);
        createdDate = faker.date().past(15000, java.util.concurrent.TimeUnit.DAYS).toInstant().toString();
		String messagePrivacy = getRandomElement(PRIVACY_OPTIONS);
        // Construct JSON
        String json = "{\n" +
                "  \"readState\": \"" + readState + "\",\n" +
                "  \"roleName\": \"" + roleName + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"messageId\": " + messageId
				+ "\n"  + "}";

        return json;
    }
	public static void main(String[] args) {
		
//		System.out.println(generateResourceJson());
		System.out.println(generateUserRecipientJson(1));
		
		
	}

}
