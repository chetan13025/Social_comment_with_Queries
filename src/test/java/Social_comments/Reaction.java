package Social_comments;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;

import DataCreate.DataCreate;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import reports.ExtentCucumberListener;
import utils.ConfigReader;
import validators.ApiDataValidator;


public class Reaction {
	private Response response;
	private String requestBody;
	public static int ReactionId;
	public static int MessageId,ResourceId;
	public static Integer messageId;
	public static Integer Post_messageId;
	public static String UserId;
	public static String Rolename;
	public static String Post_UserId;
	public static String Post_Rolename;
	private static String baseUrl = ConfigReader.getProperty("baseUrl");
	private static String tenantId = ConfigReader.getProperty("tenantId");
	private static String author = ConfigReader.getProperty("author");
	private static String Reaction_endpoint = ConfigReader.getProperty("reaction_endpoint");
	private static String Reaction_CountByMessageIdendpoint = ConfigReader.getProperty("reaction_countbymessageId");
	private static String Reaction_FindByMessageIdendpoint = ConfigReader.getProperty("reaction_findbymessageid");

	private void logToExtent(String action, String reqBody, Response resp) {
		ExtentTest current = ExtentCucumberListener.getCurrentScenario();
		if (current == null)
			return;

		current.info("Action: " + action);

		if (reqBody != null) {
			current.info("Request Payload:");
			current.info(MarkupHelper.createCodeBlock(reqBody, CodeLanguage.JSON));
		}

		current.info("Response Status Code: " + (resp == null ? "null" : resp.getStatusCode()));
		if (resp != null) {
			current.info("Response Body:");
			current.info(MarkupHelper.createCodeBlock(resp.getBody().asString(), CodeLanguage.JSON));
		}
	}
	private void captureDbSnapshot(int BehaviorId, String action) {
		ExtentTest current = ExtentCucumberListener.getCurrentScenario();
		if (current == null)
			return;

		try (Connection conn = DriverManager.getConnection("jdbc:mysql://10.10.2.45:3306", "root", "dhi123");
				Statement stmt = conn.createStatement();
				// ResultSet rs = stmt.executeQuery("SELECT * FROM `issue_persistence_piqa`.`Behavior` LIMIT 1000"))
				// ResultSet rs = stmt.executeQuery("SELECT * FROM `issue_persistence_piqa`.`Behavior` LIMIT 1000"))

				ResultSet rs = stmt
						.executeQuery("SELECT * FROM (" + "   SELECT * FROM `social_comments_model_piqa`.`Reaction` "
								+ "   ORDER BY id DESC LIMIT 5" + ") AS lastFive " + "ORDER BY id ASC;")) {

			ResultSetMetaData meta = rs.getMetaData();
			int colCount = meta.getColumnCount();

			StringBuilder html = new StringBuilder("<table border='1' style='border-collapse:collapse;'>");

			// Table header
			html.append("<tr style='background-color:#f2f2f2;'>");
			for (int i = 1; i <= colCount; i++) {
				html.append("<th>").append(meta.getColumnName(i)).append("</th>");
			}
			html.append("</tr>");

			// Table rows
			while (rs.next()) {
				int currentId;
				try {
					currentId = rs.getInt("id"); //
				} catch (Exception e) {
					currentId = rs.getInt("id"); // fallback
				}

				if (currentId == BehaviorId) {
					html.append("<tr style='background-color:#90EE90; font-weight:bold;'>"); // highlight
				} else {
					html.append("<tr>");
				}

				for (int i = 1; i <= colCount; i++) {
					html.append("<td>").append(rs.getString(i)).append("</td>");
				}
				html.append("</tr>");
			}

			html.append("</table>");

			// ✅ Attach HTML table into Extent report
			current.info("Database Snapshot after: " + action);
			current.info(html.toString());

		} catch (Exception e) {
			current.warning("⚠️ Failed to capture DB snapshot: " + e.getMessage());
		}
	}
	
	private void DBConnection(int behaviorId, String action) {

	    ExtentTest current = ExtentCucumberListener.getCurrentScenario();

	    try (Connection conn = DriverManager.getConnection(
	            "jdbc:mysql://10.10.2.45:3306/social_comments_model_piqa", "root", "dhi123")) {

	        // 🔥 If PATCH failed → use POST values
	        if (action.toLowerCase().contains("patch") && response.getStatusCode() != 200) {

	            System.out.println("⚠️ PATCH failed → using POST DB values");

	            
	            messageId = Post_messageId;
	            UserId=Post_UserId;
	            Rolename=Post_Rolename;

	            if (current != null) {
	                current.warning("Using POST DB values due to PATCH failure");
	            }

	            return;
	        }

	        int retries = 5;

	        
	        messageId = Post_messageId;
            UserId=Post_UserId;
            Rolename=Post_Rolename;

	        while (retries-- > 0) {

	            String query = "SELECT message_id, userId, roleName " +
	                           "FROM Reaction " +
	                           "WHERE id = ?  AND message_id IS NOT NULL";

	            PreparedStatement ps = conn.prepareStatement(query);
	            ps.setInt(1, behaviorId);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {

	            	Number messageIdTemp = (Number) rs.getObject("message_id");
	                String UserIdTemp = rs.getString("userId");
	                String RolenameTemp = rs.getString("roleName");

	                if ( messageIdTemp != null || UserIdTemp != null || RolenameTemp != null) {
	                  
	                	messageId = messageIdTemp.intValue();
	                	UserId = UserIdTemp;
	                	Rolename = RolenameTemp;

	                    // ✅ Save POST values only
	                    if (action.toLowerCase().contains("post")) {
	                        
	                    	Post_messageId = messageId;
	                    	Post_UserId = UserId;
	                    	Post_Rolename = Rolename;
	                    }

	                    break;
	                }
	            }

	            Thread.sleep(1000);
	        }

	        if ( messageId == null && UserId == null && Rolename == null) {
	            throw new RuntimeException("❌ DB values not updated for BehaviorId: " + behaviorId);
	        }

	        // ✅ Logging
	        
	        System.out.println("DB messageId: " + messageId);
	        System.out.println("DB UserId: " + UserId);
	        System.out.println("DB Rolename: " + Rolename);

	        if (current != null) {
	            current.info("DB Data after: " + action);
	            
	            current.info("messageId: " + messageId);
	            current.info("UserId: " + UserId);
	            current.info("Rolename: " + Rolename);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();

	        if (current != null) {
	            current.fail("DB error: " + e.getMessage());
	        }
	    }
	}

	@Given("I have a Reaction")
	public void i_have_a_reaction() {
		requestBody = DataCreate.generateReactionJson(MessageId,ResourceId);
//		System.out.println("Resource JSON:\n" + requestBody);
	}

	@When("Create a Reaction using existing MessageId")
	public void create_a_reaction_using_existing_MessageId() {
		// obtain resource id from ResourceGraph (assumes ResourceGraph.getResourceId()
		// returns int)
		try {
			MessageId = Message.getMessageId();
			ResourceId=ResourceGraph.ResourceId;
		} catch (NoSuchMethodError | Exception e) {
			throw new IllegalStateException(
					"Unable to get MessageId from Message. Ensure Message has public static int getMessageId()", e);
		}

		if (MessageId == 0) {
			throw new IllegalStateException("No MessageId found. Ensure Message POST ran successfully and set the id.");
		}

		requestBody = DataCreate.generateReactionJson(MessageId,ResourceId);
		System.out.println(requestBody);

		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).body(requestBody).when().post(baseUrl + Reaction_endpoint).then().extract()
				.response();

		// log response to console
		System.out.println("POST Reaction Status: " + response.getStatusCode());
		System.out.println("POST Reaction Body: " + response.getBody().asString());
		ReactionId = response.jsonPath().getInt("id");
		System.out.println("Stored ReactionID: " + ReactionId);
		// log to extent
		logToExtent("Create a Reaction", requestBody, response);
		captureDbSnapshot(ReactionId,  "Create a Reaction");
		DBConnection(ReactionId, "After POST");
		
	}

	@When("Fetch All Reaction Details")
	public void Fetch_All_reaction_Details() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).when().get(baseUrl + Reaction_endpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch All Reaction Response", requestBody, response);
//          AllureLogger.logResponse("Fetch All Resources Response", response);
	}

	@When("Fetch Reaction Details with ID")
	public void Fetch_reaction_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ReactionId).when().get(baseUrl + Reaction_endpoint + "/{id}")
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//          AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch Reaction by ID", null, response);
	}

	@When("Update Reaction")
	public void Update_reaction() {
//		if (MessageId == 0)
//			throw new IllegalStateException("No ResourceID available. Run POST first.");

		String newJson = DataCreate.generateReactionJson(MessageId,ResourceId);
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ReactionId).body(requestBody).when()
				.put(baseUrl + Reaction_endpoint + "/{id}").then().extract().response();

		System.out.println("PUT Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Update Reaction (PUT)", requestBody, response);
		captureDbSnapshot(ReactionId, "Update Reaction (PUT)");
		
	}

	@When("Update Patch Reaction")
	public void Update_Patch_Reaction() {
//		if (MessageId == 0)
//			throw new IllegalStateException("No BookId available. Run POST first.");

		String newJson = DataCreate.generateReactionJson(MessageId,ResourceId);
//        String title = newJson.split("\"title\"\\s*:\\s*\"")[1].split("\"")[0];
//        String patchPayload = "{ \"title\": \"" + title + "\" }";
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ReactionId).body(requestBody).when()
				.patch(baseUrl + Reaction_endpoint + "/{id}").then().extract().response();

		System.out.println("PATCH Request Body:\n" + requestBody);
		System.out.println("PATCH Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Update Patch Reaction (PATCH)", requestBody, response);
		captureDbSnapshot(ReactionId,"Update Patch Reaction (PATCH)");
		DBConnection(ReactionId, "After PATCH");
	}

	@When("CountByMessageIdAndMessageIsRemovedFalse For Reaction")
	public void countByMessageIdAndMessageIsRemovedFalse_for_reaction() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("id", messageId).when().get(baseUrl + Reaction_CountByMessageIdendpoint)
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		logToExtent("Fetch Reaction by ID", null, response);
	}
	
	@When("FindByMessageIdAndUserIdAndRoleNameAndMessageIsRemovedFalse For Reaction")
	public void FindByMessageIdAndUserIdAndRoleNameAndMessageIsRemovedFalse_for_reaction() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("id", messageId).queryParam("userId", UserId).queryParam("roleName", Rolename).when().get(baseUrl + Reaction_FindByMessageIdendpoint)
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		logToExtent("Fetch Reaction by ID", null, response);
		Map<String, Object> params = new HashMap<>();
		params.put("message_id", messageId);   // ✅ no parseInt
		params.put("userId", UserId);
		params.put("roleName", Rolename);
		ApiDataValidator.validateQueryParamsInList(response,"_embedded.reactions",params);
	}
	@When("Delete Reaction with ID")
	public void delete_reaction_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ReactionId).when()
				.delete(baseUrl + Reaction_endpoint + "/{id}").then().extract().response();

		System.out.println("Delete Response Body:\n" + response.getBody().asString());
		System.out.println("Delete Status Code: " + response.getStatusCode());

		logToExtent("Delete Reaction", null, response);
		captureDbSnapshot(ReactionId, "Delete Reaction");

	}
	
	@Then("I validate Reaction response is {string}")
	public void validate_response_is(String expectedValue) {

	    String actualResponse = response.getBody().asString().trim();

	    Assert.assertEquals(
	            expectedValue,
	            actualResponse,
	            "Response mismatch"
	    );
	}

	@Then("The Reaction response status code should be {int}")
	public void the_reaction_response_status_code_should_be(Integer statusCode) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertEquals(statusCode.intValue(), response.getStatusCode());
	}

	@Then("The Reaction response should contain {string}")
	public void the_reaction_response_should_contain(String key) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertTrue("Response does not contain key: " + key, response.getBody().asString().contains(key));
	}
	
	@Then("Validate Reaction API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
    public void validate_api_db_with_excludes_and_fail(String dbName, String collectionName,
                                                       String excludingEverywhereCsv, String excludeFromRequestCsv) throws Exception {

        ExtentTest current = ExtentCucumberListener.getCurrentScenario();
        if (current != null) {
            current.info("DB=" + dbName + " Collection=" + collectionName);
        }

        boolean ok = ApiDataValidator.validate(
                requestBody,
                response.getBody().asString(),
                dbName,
                collectionName,
                parseCsv(excludeFromRequestCsv),
                parseCsv(excludingEverywhereCsv));

        if (!ok) throw new AssertionError("API ↔ DB validation failed.");
    }
	private String[] parseCsv(String csv) {
        if (csv == null || csv.trim().isEmpty() || csv.equals("-")) return new String[0];
        return Arrays.stream(csv.split(",")).map(String::trim).toArray(String[]::new);
        
        
    }
	

}
