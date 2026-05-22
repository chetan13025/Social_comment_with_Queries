package Social_comments;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


import DataCreate.DataCreate;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import reports.ExtentCucumberListener;

import utils.ConfigReader;
//import validators.ApiValidator;
//import validators.ApiValidators;
//import validators.ValidatorRunner;
import validators.ApiDataValidator;

import java.io.ByteArrayInputStream;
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
import com.github.javafaker.Faker;

public class ResourceGraph {
	public static int ResourceId,ResourceRId;
	public static String ResourceName;
	private Response response;
	public String newJson1;
	public static String  resourceId;
	public static String  Post_resourceId;
	private String requestBody;
	private String requestBodyn;
	Faker faker = new Faker();
	private static String baseUrl = ConfigReader.getProperty("baseUrl");
	private static String tenantId = ConfigReader.getProperty("tenantId");
	private static String author = ConfigReader.getProperty("author");
	private static String Resource_endpoint = ConfigReader.getProperty("resource_endpoint");
	private static String Resource_ExistbyResourceIdendpoint = ConfigReader.getProperty("resourcegraph_existbyresourceId");
	private static String Resource_FindbyResourceIdendpoint = ConfigReader.getProperty("resourcegraph_findbyresourceId");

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
						.executeQuery("SELECT * FROM (" + "   SELECT * FROM `social_comments_model_piqa`.`ResourceGraph` "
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

	            
	            resourceId = Post_resourceId;

	            if (current != null) {
	                current.warning("Using POST DB values due to PATCH failure");
	            }

	            return;
	        }

	        int retries = 5;

	        
	        resourceId = Post_resourceId;

	        while (retries-- > 0) {

	            String query = "SELECT resourceId " +
	                           "FROM ResourceGraph " +
	                           "WHERE id = ?  AND resourceId IS NOT NULL";

	            PreparedStatement ps = conn.prepareStatement(query);
	            ps.setInt(1, behaviorId);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {

	                
	                String resourceIdTemp = rs.getString("resourceId");

	                if ( resourceIdTemp != null) {
	                  
	                	resourceId = resourceIdTemp;

	                    // ✅ Save POST values only
	                    if (action.toLowerCase().contains("post")) {
	                        
	                    	Post_resourceId = resourceId;
	                    }

	                    break;
	                }
	            }

	            Thread.sleep(1000);
	        }

	        if ( resourceId == null) {
	            throw new RuntimeException("❌ DB values not updated for BehaviorId: " + behaviorId);
	        }

	        // ✅ Logging
	        
	        System.out.println("DB resourceId: " + resourceId);

	        if (current != null) {
	            current.info("DB Data after: " + action);
	            
	            current.info("resourceId: " + resourceId);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();

	        if (current != null) {
	            current.fail("DB error: " + e.getMessage());
	        }
	    }
	}

	@Given("I have a ResourceID")
	public void i_have_a_resourceid() {
		requestBody = DataCreate.generateResourceJson();
		System.out.println("Resource JSON:\n" + requestBody);
	}

	@When("Create New ResourceID")
	public void Create_new_resourceid() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).body(requestBody).when().post(baseUrl + Resource_endpoint).then().extract()
				.response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		ResourceId = response.jsonPath().getInt("id");
//		ResourceName = response.jsonPath().getString("resourceId");
		ResourceRId = response.jsonPath().getInt("resourceRegistries[0].id");
		System.out.println("Stored ResourceID: " + ResourceId);
		System.out.println("Stored ResourceRID: " + ResourceRId);
		logToExtent("Create Resource Response", requestBody, response);
		captureDbSnapshot(ResourceId, "Create New ResourceID");
		DBConnection(ResourceId, "After POST");
	}

	public static int getResourceId() {
		return ResourceId; // or ResourceId if int
	}

	public static void setResourceId(int ResourceId) {
		ResourceId = ResourceId;
	}

	public static String getResourceName() {
		return ResourceName; // or ResourceId if int
	}

	public static void setResourceName(String resourcename) {
		ResourceName = resourcename;
	}

//	@Given("I have a ResourceID with ID")
//	public void i_have_a_resourceid_with_id() {
//		newJson1 = DataCreate.generateResourceNJson(ResourceName);
////		updatePayload2 = newJson1.substring(0, newJson1.length()) + ", \"id\": " + ResourceName
////				+ "}";
//
//		System.out.println("Resource JSON:\n" + newJson1);
//	}

//	@When("Create New ResourceID with ID")
//	public void Create_new_resourceid_with_id() {
//		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
//				.header("Author", author).body(newJson1).when().post(baseUrl + Resource_endpoint).then().extract()
//				.response();
//
//		System.out.println("Response Body:\n" + response.getBody().asString());
//		System.out.println("Status Code: " + response.getStatusCode());
//		ResourceId = response.jsonPath().getInt("id");
//		ResourceRId = response.jsonPath().getInt("resourceRegistries[0].id");
//		System.out.println("Stored ResourceID: " + ResourceId);
//		System.out.println("Stored ResourceRID: " + ResourceRId);
//		logToExtent("Create Resource Response", newJson1, response);
////		captureDbSnapshot(ResourceId, "Create New ResourceID");
////		ApiValidator.validateRequestResponseDbWithScreenshotsNoES(response, requestBody, ResourceId, "", ResourceId, false);
//	}

	@When("Fetch All ResourceID Details")
	public void Fetch_All_resourceid_Details() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).when().get(baseUrl + Resource_endpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch All Resources Response", requestBody, response);
	}

	@When("Fetch resourceID Details with ID")
	public void Fetch_resourceID_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceId).when().get(baseUrl + Resource_endpoint + "/{id}")
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		logToExtent("Fetch Resource by ID", null, response);


	}

	@When("Update ResourceID")
	public void Update_ResourceID() {
		if (ResourceId == 0)
			throw new IllegalStateException("No ResourceID available. Run POST first.");

//		String newJson = DataCreate.generateResourceJson();
//		int registryId = ResourceRegistries.ResourceRegistryId;
//		String updatePayload = newJson.substring(0, newJson.length() - 1) + ", \"id\": " + ResourceId
//				+ ", \"resourceRegistries\": [ ] }";
//		String updatePayload1 = newJson.substring(0, newJson.length() - 1) + ", \"resourceRegistries\": [ { \"id\": "
//				+ registryId + " } ] }";
		String newJson = DataCreate.generateResourceJson();

//		int registryId = ResourceRegistries.ResourceRegistryId;
		

		// Payload when updating resource with registry
		String updatePayload = newJson.substring(0, newJson.length() - 1)
		        + ", \"resourceRegistries\": [ { "
		        + "\"id\": " + ResourceRId + ", "
		        + "\"resourceGraphId\": " + ResourceId + ", "
		        + "\"isRemoved\": false, "
		        + "\"resourceName\": \""+faker.app().name()+"\", "
		        + "\"label\": \""+faker.app().name()+"\", "
		        + "\"resourceValue\": \""+faker.app().name()+"\" "
		        + "} ] }";

		requestBody=updatePayload;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceId).body(requestBody).when()
				.put(baseUrl + Resource_endpoint + "/{id}").then().extract().response();
		System.out.println("PUT Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		ResourceName = response.jsonPath().getString("resourceId");
		logToExtent("Update ResourceID (PUT)", requestBody, response);
	}

	@When("Update Patch ResourceID")
	public void Update_Patch_ResourceID() {
		if (ResourceId == 0)
			throw new IllegalStateException("No BookId available. Run POST first.");

		String newJson = DataCreate.generateResourceJson();
////        String title = newJson.split("\"title\"\\s*:\\s*\"")[1].split("\"")[0];
////        String patchPayload = "{ \"title\": \"" + title + "\" }";
///String newJson = DataCreate.generateResourceJson();

//		int registryId = ResourceRegistries.ResourceRegistryId;
		

		// Payload when updating resource with registry
		String updatePayload = newJson.substring(0, newJson.length() - 1)
		        + ", \"resourceRegistries\": [ { "
		        + "\"id\": " + ResourceRId + ", "
		        + "\"resourceGraphId\": " + ResourceId + ", "
		        + "\"isRemoved\": false, "
		        + "\"resourceName\": \""+faker.app().name()+"\", "
		        + "\"label\": \""+faker.app().name()+"\", "
		        + "\"resourceValue\": \""+faker.app().name()+"\" "
		        + "} ] }";
		requestBody=updatePayload;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceId).body(requestBody).when()
				.patch(baseUrl + Resource_endpoint + "/{id}").then().extract().response();

		System.out.println("PATCH Request Body:\n" + requestBody);
		System.out.println("PATCH Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		ResourceName = response.jsonPath().getString("resourceId");
		logToExtent("Update ResourceID (PATCH)", requestBody, response);
		captureDbSnapshot(ResourceId, "Update ResourceID (PATCH)");
		DBConnection(ResourceId, "After PATCH");
	}
	
	
	@When("ExistsByResourceId For resourceID")
	public void ExistsByResourceId_resourceID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("resourceId", resourceId).when().get(baseUrl + Resource_ExistbyResourceIdendpoint )
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		logToExtent("Fetch Resource by ID", null, response);


	}
	
	@When("FindByResourceId For resourceID")
	public void findByResourceId_resourceID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("resourceId", resourceId).when().get(baseUrl + Resource_FindbyResourceIdendpoint )
				.then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		logToExtent("Fetch Resource by ID", null, response);
		Map<String, Object> params = new HashMap<>();
		params.put("resourceId", resourceId);   
		ApiDataValidator.validateQueryParamsInList(response,"_embedded.behaviors",params);


	}
	

	@When("Delete ResourceID with ID")
	public void delete_ResourceID_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceId).when()
				.delete(baseUrl + Resource_endpoint + "/{id}").then().extract().response();

		System.out.println("Delete Response Body:\n" + response.getBody().asString());
		System.out.println("Delete Status Code: " + response.getStatusCode());

		logToExtent("Delete ResourceID", null, response);
	captureDbSnapshot(ResourceId,"Delete ResourceID");

	}
	
	@Then("Validate API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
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

	@Then("The Resource response status code should be {int}")
	public void the_resource_response_status_code_should_be(Integer statusCode) {
		assertEquals(statusCode.intValue(), response.getStatusCode());

	}
	 @Then("I validate response is {string}")
		public void validate_response_is(String expectedValue) {

		    String actualResponse = response.getBody().asString().trim();

		    Assert.assertEquals(
		            "Boolean response mismatch",
		            expectedValue,
		            actualResponse
		    );
		}

	@Then("The Resource response should contain {string}")
	public void the_resource_response_should_contain(String key) {
		assertTrue("Response does not contain key: " + key, response.getBody().asString().contains(key));

	}
	 private String[] parseCsv(String csv) {
	        if (csv == null || csv.trim().isEmpty() || csv.equals("-")) return new String[0];
	        return Arrays.stream(csv.split(",")).map(String::trim).toArray(String[]::new);
	        
	        
	    }
}
