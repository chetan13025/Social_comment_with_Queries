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


public class CustomElement {
	private Response response;
	private String requestBody;
	public static int CustomElementId;
	public static int MessageId;
	public static Integer messageId;
	public static Integer Post_messageId;
	private static String baseUrl = ConfigReader.getProperty("baseUrl");
	private static String tenantId = ConfigReader.getProperty("tenantId");
	private static String author = ConfigReader.getProperty("author");
	private static String CustomElement_endpoint = ConfigReader.getProperty("customelement_endpoint");
	private static String CustomElement_FindByMessageIdendpoint = ConfigReader.getProperty("customelement_messageid");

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
						.executeQuery("SELECT * FROM (" + "   SELECT * FROM `social_comments_model_piqa`.`CustomElement` "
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

	            if (current != null) {
	                current.warning("Using POST DB values due to PATCH failure");
	            }

	            return;
	        }

	        int retries = 5;

	        
	        messageId = Post_messageId;

	        while (retries-- > 0) {

	            String query = "SELECT message_id " +
	                           "FROM CustomElement " +
	                           "WHERE id = ?  AND message_id IS NOT NULL";

	            PreparedStatement ps = conn.prepareStatement(query);
	            ps.setInt(1, behaviorId);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {

	                
	                Number resourceIdTemp = (Number)rs.getObject("message_id");

	                if ( resourceIdTemp != null) {
	                  
	                	messageId = resourceIdTemp.intValue();

	                    // ✅ Save POST values only
	                    if (action.toLowerCase().contains("post")) {
	                        
	                    	Post_messageId = messageId;
	                    }

	                    break;
	                }
	            }

	            Thread.sleep(1000);
	        }

	        if ( messageId == null) {
	            throw new RuntimeException("❌ DB values not updated for BehaviorId: " + behaviorId);
	        }

	        // ✅ Logging
	        
	        System.out.println("DB messageId: " + messageId);

	        if (current != null) {
	            current.info("DB Data after: " + action);
	            
	            current.info("messageId: " + messageId);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();

	        if (current != null) {
	            current.fail("DB error: " + e.getMessage());
	        }
	    }
	}

	@Given("I have a CustomElement")
	public void i_have_a_customelement() {
		requestBody = DataCreate.generateCustomElementJson(MessageId);
//		System.out.println("Resource JSON:\n" + requestBody);
	}

	@When("Create a CustomElement using existing MessageId")
	public void create_a_customelement_using_existing_MessageId() {
		// obtain resource id from ResourceGraph (assumes ResourceGraph.getResourceId()
		// returns int)
		try {
			MessageId = Message.getMessageId();
		} catch (NoSuchMethodError | Exception e) {
			throw new IllegalStateException(
					"Unable to get MessageId from Message. Ensure Message has public static int getMessageId()", e);
		}

		if (MessageId == 0) {
			throw new IllegalStateException("No MessageId found. Ensure Message POST ran successfully and set the id.");
		}

		requestBody = DataCreate.generateCustomElementJson(MessageId);
		System.out.println(requestBody);

		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).body(requestBody).when().post(baseUrl + CustomElement_endpoint).then()
				.extract().response();

		// log response to console
		System.out.println("POST CustomElement Status: " + response.getStatusCode());
		System.out.println("POST CustomElement Body: " + response.getBody().asString());
		CustomElementId = response.jsonPath().getInt("id");
		System.out.println("Stored CustomElementID: " + CustomElementId);
		// log to extent     CustomElement
		logToExtent("Create a CustomElement", requestBody, response);
		captureDbSnapshot(CustomElementId, "Create a CustomElement");
		DBConnection(CustomElementId, "After POST");
        
	}

	@When("Fetch All CustomElement Details")
	public void Fetch_All_customelement_Details() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).when().get(baseUrl + CustomElement_endpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch All CustomElement Response", requestBody, response);

	}

	@When("Fetch CustomElement Details with ID")
	public void Fetch_customelement_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", CustomElementId).when()
				.get(baseUrl + CustomElement_endpoint + "/{id}").then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch CustomElement by ID", null, response);
	}

	@When("Update CustomElement")
	public void Update_attchment() {
//		if (MessageId == 0)
//			throw new IllegalStateException("No ResourceID available. Run POST first.");

		String newJson = DataCreate.generateCustomElementJson(MessageId);
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", CustomElementId).body(requestBody).when()
				.put(baseUrl + CustomElement_endpoint + "/{id}").then().extract().response();

		System.out.println("PUT Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Update CustomElement (PUT)", requestBody, response);
		captureDbSnapshot(CustomElementId,  "Update CustomElement (PUT)");
        
        

	}
	 @When("Update Patch CustomElement")
		public void Update_Patch_customelement() {
//			if (MessageId == 0)
//				throw new IllegalStateException("No BookId available. Run POST first.");

			String newJson = DataCreate.generateCustomElementJson(MessageId);
//	        String title = newJson.split("\"title\"\\s*:\\s*\"")[1].split("\"")[0];
//	        String patchPayload = "{ \"title\": \"" + title + "\" }";
			requestBody=newJson;
			response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
					.header("Author", author).pathParam("id", CustomElementId).body(requestBody).when()
					.patch(baseUrl + CustomElement_endpoint + "/{id}").then().extract().response();

			System.out.println("PATCH Request Body:\n" + requestBody);
			System.out.println("PATCH Response Body:\n" + response.getBody().asString());
			System.out.println("Status Code: " + response.getStatusCode());
//	        AllureLogger.logResponse("Create Resource Response", response);
			logToExtent("Update Patch CustomElement (PATCH)", requestBody, response);
			captureDbSnapshot(CustomElementId, "Update Patch CustomElement (PATCH)");
			DBConnection(CustomElementId, "After PATCH");
		}
	 
	 @When("FindByMessageIdAndIsRemovedFalse CustomElement")
		public void findByMessageIdAndIsRemovedFalse_customelement_Details_with_ID() {
			response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
					.header("Author", author).queryParam("id", messageId).when()
					.get(baseUrl + CustomElement_FindByMessageIdendpoint).then().extract().response();

			System.out.println("Response Body:\n" + response.getBody().asString());
			System.out.println("Status Code: " + response.getStatusCode());

			logToExtent("Fetch CustomElement by ID", null, response);
		}
	 
	 
	 @When("Delete CustomElement with ID")
	  	public void delete_CustomElement_with_ID() {
	  		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
	  				.header("Author", author).pathParam("id", CustomElementId).when()
	  				.delete(baseUrl + CustomElement_endpoint + "/{id}").then().extract().response();

	  		System.out.println("Delete Response Body:\n" + response.getBody().asString());
	  		System.out.println("Delete Status Code: " + response.getStatusCode());

	  		logToExtent("Delete CustomElement", null, response);
	  		captureDbSnapshot(CustomElementId,  "Delete CustomElement");

	  	}
	

	@Then("The CustomElement response status code should be {int}")
	public void the_customelement_response_status_code_should_be(Integer statusCode) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertEquals(statusCode.intValue(), response.getStatusCode());
	}

	@Then("The CustomElement response should contain {string}")
	public void the_resource_registries_response_should_contain(String key) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertTrue("Response does not contain key: " + key, response.getBody().asString().contains(key));
	}

	@Then("Validate CustomElement API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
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
