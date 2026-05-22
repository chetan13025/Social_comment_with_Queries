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

import DataCreate.DataCreate;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import reports.ExtentCucumberListener;


import utils.ConfigReader;
import validators.ApiDataValidator;


import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;

public class ResourceRegistries {
	private Response response;
	private String requestBody;
	public static Integer resourceId;
	public static Integer Post_resourceId;
	public static int ResourceRegistryId;
	public static String ResourceRegistryName;
	private static String baseUrl = ConfigReader.getProperty("baseUrl");
	private static String tenantId = ConfigReader.getProperty("tenantId");
	private static String author = ConfigReader.getProperty("author");
	private static String ResourceRegistries_endpoint = ConfigReader.getProperty("resource_registries_endpoint");
	private static String ResourceRegistries_FindByResourceGraphIdendpoint = ConfigReader.getProperty("resourceregis_findByresourcegraphId");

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
						.executeQuery("SELECT * FROM (" + "   SELECT * FROM `social_comments_model_piqa`.`ResourceRegistry` "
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

	            String query = "SELECT resourceGraph_id " +
	                           "FROM ResourceRegistry " +
	                           "WHERE id = ? AND isRemoved = 0  AND resourceGraph_id IS NOT NULL";

	            PreparedStatement ps = conn.prepareStatement(query);
	            ps.setInt(1, behaviorId);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {

	                
	                Number resourceIdTemp =(Number) rs.getObject("resourceGraph_id");

	                if ( resourceIdTemp != null) {
	                  
	                	resourceId = resourceIdTemp.intValue();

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

	@Given("I have a ResourceRegistries")
	public void i_have_a_resourceregistries() {
		resourceId=ResourceGraph.ResourceId;
		requestBody = DataCreate.generateResourceRegistriesJson(resourceId);
//		System.out.println("Resource JSON:\n" + requestBody);
	}

	@When("Create a ResourceRegistry using existing ResourceId")
	public void createResourceRegistryUsingExistingResourceId() {
		// obtain resource id from ResourceGraph (assumes ResourceGraph.getResourceId()
		// returns int)
//		try {
//			resourceId = ResourceGraph.getResourceId();
//		} catch (NoSuchMethodError | Exception e) {
//			throw new IllegalStateException(
//					"Unable to get ResourceId from ResourceGraph. Ensure ResourceGraph has public static int getResourceId()",
//					e);
//		}

//		if (resourceId == 0) {
//			throw new IllegalStateException(
//					"No ResourceId found. Ensure ResourceGraph POST ran successfully and set the id.");
//		}

		requestBody = DataCreate.generateResourceRegistriesJson(resourceId);
		System.out.println(requestBody);

		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).body(requestBody).when().post(baseUrl + ResourceRegistries_endpoint).then()
				.extract().response();

		// log response to console
		System.out.println("POST ResourceRegistries Status: " + response.getStatusCode());
		System.out.println("POST ResourceRegistries Body: " + response.getBody().asString());
		ResourceRegistryId = response.jsonPath().getInt("id");
		ResourceRegistryName = response.jsonPath().get("resourceName");
		System.out.println("Stored ResourceID: " + ResourceRegistryId);
		// log to extent
		logToExtent("Create ResourceRegistry", requestBody, response);
		captureDbSnapshot(ResourceRegistryId,  "Create ResourceRegistry");
		DBConnection(ResourceRegistryId, "After POST");


	}

	@When("Fetch All ResourceRegistriesID Details")
	public void Fetch_All_resourceregistriesid_Details() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).when().get(baseUrl + ResourceRegistries_endpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());

		logToExtent("Fetch All ResourcesRegistires Response", requestBody, response);
	}

	@When("Fetch ResourceRegistriesID Details with ID")
	public void Fetch_resourceID_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceRegistryId).when()
				.get(baseUrl + ResourceRegistries_endpoint + "/{id}").then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch Resource by ID", null, response);
	}

	@When("Update ResourceRegistryID")
	public void Update_ResourceRegistryID() {
		if (ResourceRegistryId == 0)
			throw new IllegalStateException("No ResourceID available. Run POST first.");

		String newJson = DataCreate.generateResourceRegistriesJson(resourceId);
//		String updatePayload = newJson.substring(0, newJson.length() - 1)
//	            + ", \"id\": " + ResourceId
//	            + ", \"resourceRegistries\": [ ] }";
		requestBody=newJson;

		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceRegistryId).body(requestBody).when()
				.put(baseUrl + ResourceRegistries_endpoint + "/{id}").then().extract().response();

		System.out.println("PUT Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		ResourceRegistryName = response.jsonPath().get("resourceName");
		logToExtent("Update ResourceRegistryID (PUT)", requestBody, response);
		captureDbSnapshot(ResourceRegistryId,  "Update ResourceRegistryID (PUT)");

	}

	@When("Update Patch ResourceRegistriesID")
	public void Update_Patch_ResourceRegistriesID() {
		if (ResourceRegistryId == 0)
			throw new IllegalStateException("No ResourceRegistryId available. Run POST first.");

		String newJson = DataCreate.generateResourceRegistriesJson(resourceId);
//        String title = newJson.split("\"title\"\\s*:\\s*\"")[1].split("\"")[0];
//        String patchPayload = "{ \"title\": \"" + title + "\" }";
		requestBody=newJson;
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceRegistryId).body(requestBody).when()
				.patch(baseUrl + ResourceRegistries_endpoint + "/{id}").then().extract().response();

		System.out.println("PATCH Request Body:\n" + requestBody);
		System.out.println("PATCH Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
		ResourceRegistryName = response.jsonPath().get("resourceName");
		logToExtent("Update ResourceRegistriesID (PATCH)", requestBody, response);
		captureDbSnapshot(ResourceRegistryId, "Update ResourceRegistriesID (PATCH)");
		DBConnection(ResourceRegistryId, "After PATCh");
	}
	
	@When("FindByResourceGraphIdAndIsRemovedFalse For ResourceRegistriesID")
	public void FindByResourceGraphIdAndIsRemovedFalse_resourceID_Details_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).queryParam("id", resourceId).when()
				.get(baseUrl + ResourceRegistries_FindByResourceGraphIdendpoint).then().extract().response();

		System.out.println("Response Body:\n" + response.getBody().asString());
		System.out.println("Status Code: " + response.getStatusCode());
//        AllureLogger.logResponse("Create Resource Response", response);
		logToExtent("Fetch Resource by ID", null, response);
//		Map<String, Object> params = new HashMap<>();
//		params.put("resource", resourceId);   
//		ApiDataValidator.validateQueryParamsInList(response,"_embedded.resourceRegistries",params);
	}

	@When("Delete ResourceRegistriesID with ID")
	public void delete_ResourceRegistriesID_with_ID() {
		response = given().header("Content-Type", "application/json").header("X-TENANT-ID", tenantId)
				.header("Author", author).pathParam("id", ResourceRegistryId).when()
				.delete(baseUrl + ResourceRegistries_endpoint + "/{id}").then().extract().response();

		System.out.println("Delete Response Body:\n" + response.getBody().asString());
		System.out.println("Delete Status Code: " + response.getStatusCode());

		logToExtent("Delete ResourceRegistriesID", null, response);
		captureDbSnapshot(ResourceRegistryId, "Delete ResourceRegistriesID");

	}

	@Then("The ResourceRegistries response status code should be {int}")
	public void the_resource_registries_response_status_code_should_be(Integer statusCode) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertEquals(statusCode.intValue(), response.getStatusCode());
	}

	@Then("The ResourceRegistries response should contain {string}")
	public void the_resource_registries_response_should_contain(String key) {
		if (response == null) {
			throw new AssertionError("No response available to assert against. Make sure the POST ran.");
		}
		assertTrue("Response does not contain key: " + key, response.getBody().asString().contains(key));
	}
	
	@Then("Validate  ResourceRegistries API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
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
