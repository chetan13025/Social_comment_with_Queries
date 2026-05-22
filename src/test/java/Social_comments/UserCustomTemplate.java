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

public class UserCustomTemplate {
	private Response response;
	private String requestBody;
	public static int UserCustomTemplateId;
	public static int CustomTemplateId;
	public static Integer customTemplateId;
	public static Integer Post_customTemplateId;
	public static String Type;
	public static String userId;
	public static String Post_Type;
	public static String Post_userId;
	private static String baseUrl = ConfigReader.getProperty("baseUrl");
	private static String tenantId = ConfigReader.getProperty("tenantId");
	private static String author = ConfigReader.getProperty("author");
	private static String UserCustomTemplate_endpoint = ConfigReader.getProperty("usercustomtemplate_endpoint");
	private static String UserCustomTemplate_FindByCustomtempIdendpoint = ConfigReader.getProperty("userCustomtemplate_findbycustom");
	private static String UserCustomTemplate_FindByCustomtempIduserIdendpoint = ConfigReader.getProperty("usercustomtempalte_findby");
	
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
						.executeQuery("SELECT * FROM (" + "   SELECT * FROM `social_comments_model_piqa`.`UserCustomTemplate` "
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

	            
	            customTemplateId = Post_customTemplateId;
	            Type = Post_Type;
	            userId = Post_userId;
	            

	            if (current != null) {
	                current.warning("Using POST DB values due to PATCH failure");
	            }

	            return;
	        }

	        int retries = 5;

	        
	        customTemplateId = Post_customTemplateId;
            Type = Post_Type;
            userId = Post_userId;

	        while (retries-- > 0) {

	            String query = "SELECT customTemplate_id, type, userId " +
	                           "FROM UserCustomTemplate " +
	                           "WHERE id = ?  AND customTemplate_id IS NOT NULL";

	            PreparedStatement ps = conn.prepareStatement(query);
	            ps.setInt(1, behaviorId);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {

	                
	                Number customTemplateIdTemp =(Number) rs.getObject("customTemplate_id");
	                String TypeTemp = rs.getString("type");
	                String userIdTemp = rs.getString("userId");

	                if ( customTemplateIdTemp != null &&  TypeTemp != null &&  userIdTemp != null) {
	                  
	                	customTemplateId = customTemplateIdTemp.intValue();
	                	Type = TypeTemp;
	                	userId = userIdTemp;
	                	

	                    // ✅ Save POST values only
	                    if (action.toLowerCase().contains("post")) {
	                        
	                    	Post_customTemplateId = customTemplateId;
	                    	Post_userId = userId;
	                    	Post_Type = Type;
	                    	
	                    }

	                    break;
	                }
	            }

	            Thread.sleep(1000);
	        }

	        if ( customTemplateId == null || userId == null || Type == null) {
	            throw new RuntimeException("❌ DB values not updated for BehaviorId: " + behaviorId);
	        }

	        // ✅ Logging
	        
	        System.out.println("DB customTemplateId: " + customTemplateId);
	        System.out.println("DB userId: " + userId);
	        System.out.println("DB Type: " + Type);

	        if (current != null) {
	            current.info("DB Data after: " + action);
	            
	            current.info("customTemplateId: " + customTemplateId);
	            current.info("userId: " + userId);
	            current.info("Type: " + Type);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();

	        if (current != null) {
	            current.fail("DB error: " + e.getMessage());
	        }
	    }
	}

	@Given("I have a UserCustomTemplate")
	public void i_have_a_usercustomtemplate() {
		requestBody = DataCreate.generateUserCustomTemplateJson(CustomTemplateId);
//		System.out.println("Resource JSON:\n" + requestBody);
	}
	@When("Create a UserCustomTemplate using existing CustomTemplateId")
	public void create_a_usercustomtemplate_using_existing_customtemplateId() {
		try {
			CustomTemplateId = CustomTemplate.getCustomTemplateId();
		} catch (NoSuchMethodError | Exception e) {
			throw new IllegalStateException(
					"Unable to get CustomTemplateId from CustomTemplate. Ensure CustomTemplate has public static int getCustomTemplateId()", e);
		}

		if (CustomTemplateId == 0) {
			throw new IllegalStateException("No CustomTemplateId found. Ensure CustomTemplate POST ran successfully and set the id.");
		}

		requestBody = DataCreate.generateUserCustomTemplateJson(CustomTemplateId);
		System.out.println(requestBody);

		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).body(requestBody).when().post(baseUrl + UserCustomTemplate_endpoint).then().extract()
				.response();

		// log response to console
		System.out.println("POST UserCustomTemplate Status: " + response.getStatusCode());
		System.out.println("POST UserCustomTemplate Body: " + response.getBody().asString());
		UserCustomTemplateId = response.jsonPath().getInt("id");
		System.out.println("Stored UserCustomTemplateID: " + UserCustomTemplateId);
		// log to extent
		logToExtent("Create a UserCustomTemplate", requestBody, response);
		captureDbSnapshot(UserCustomTemplateId,  "Create a UserCustomTemplate");
		DBConnection(UserCustomTemplateId, "After POST");
	}
	@When("Fetch All UserCustomTemplate Details")
	public void Fetch_All_usercustomtemplate_Details() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).when().get(baseUrl + UserCustomTemplate_endpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch All UserCustomTemplate Response", requestBody, response);
//          AllureLogger.logResponse("Fetch All Resources Response", response);
	}

	@When("Fetch UserCustomTemplate Details with ID")
	public void Fetch_usercustomtemplate_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", UserCustomTemplateId).when().get(baseUrl + UserCustomTemplate_endpoint + "/{id}")
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//          AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch CustomTemplate by ID", null, response);
	}

	@When("Update UserCustomTemplate")
	public void Update_usercustomtemplate() {


		String newJson = DataCreate.generateUserCustomTemplateJson(CustomTemplateId);
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", UserCustomTemplateId).body(requestBody).when()
				.put(baseUrl + UserCustomTemplate_endpoint + "/{id}").then().extract().response();

		System.out.println("PUT Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Update UserCustomTemplate (PUT)", requestBody, response);
		captureDbSnapshot(UserCustomTemplateId, "Update UserCustomTemplate (PUT)");
		
	}

	@When("Update Patch UserCustomTemplate")
	public void Update_Patch_usercustomtemplate() {
//		if (MessageId == 0)
//			throw new IllegalStateException("No BookId available. Run POST first.");

		String newJson = DataCreate.generateUserCustomTemplateJson(CustomTemplateId);
//        String title = newJson.split("\"title\"\\s*:\\s*\"")[1].split("\"")[0];
//        String patchPayload = "{ \"title\": \"" + title + "\" }";
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", UserCustomTemplateId).body(requestBody).when()
				.patch(baseUrl + UserCustomTemplate_endpoint + "/{id}").then().extract().response();

		System.out.println("PATCH Request Body:\n" + requestBody);
		System.out.println("PATCH Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Update Patch UserCustomTemplate (PATCH)", requestBody, response);
		captureDbSnapshot(UserCustomTemplateId,  "Update Patch UserCustomTemplate (PATCH)");
		DBConnection(UserCustomTemplateId, "After PATCH");
	}
	@When("FindByCustomTemplateIdAndId For UserCustomTemplate")
	public void findByCustomTemplateIdAndId_usercustomtemplate_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("id",customTemplateId)
				.when().get(baseUrl + UserCustomTemplate_FindByCustomtempIdendpoint)
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//          AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch CustomTemplate by ID", null, response);
	}
	
	@When("FindByCustomTemplateIdInAndTypeAndUserId For UserCustomTemplate")
	public void findByCustomTemplateIdInAndTypeAndUserId_usercustomtemplate_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("id",customTemplateId)
				.queryParam("type",Type)
				.queryParam("userId",userId)
				.when().get(baseUrl + UserCustomTemplate_FindByCustomtempIduserIdendpoint)
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//          AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch CustomTemplate by ID", null, response);
		Map<String, Object> params = new HashMap<>();
//		params.put("id", customTemplateId);
		params.put("type",Type);
		params.put("userId",userId);
		ApiDataValidator.validateQueryParamsInList(response,"_embedded.userCustomTemplates",params);
	}

	@When("Delete UserCustomTemplate with ID")
	public void delete_usercustomtemplate_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", UserCustomTemplateId).when()
				.delete(baseUrl + UserCustomTemplate_endpoint + "/{id}").then().extract().response();

		System.out.println("Delete Response Body:\n" + response.getBody().asString());
		System.out.println("Delete Status Code: " + response.getStatusCode());

		logToExtent("Delete UserCustomTemplate", null, response);
		captureDbSnapshot(UserCustomTemplateId,"Delete UserCustomTemplate");

	}
	
	@Then("The UserCustomTemplate response status code should be {int}")
	public void the_usercustomtemplate_response_status_code_should_be(Integer statusCode) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertEquals(statusCode.intValue(), response.getStatusCode());
	}

	@Then("The UserCustomTemplate response should contain {string}")
	public void the_usercustomtemplate_response_should_contain(String key) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertTrue("Response does not contain key: " + key, response.getBody().asString().contains(key));
	}
	@Then("Validate UserCustomTemplate API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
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
