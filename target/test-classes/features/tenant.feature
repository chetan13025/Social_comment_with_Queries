Feature: Tenant API testing

  @Tenant
  Scenario: To verify that after POST data should get create
    Given I have a Tenant
    When Create a Tenant
    Then The Tenant response status code should be 201
    Then Validate  Tenant API DB for db "social_comments_model_piqa" collection "Tenant" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Tenant
  Scenario: To verify that GET request fetched all data
    When Fetch All Tenant Details
    Then The Tenant response status code should be 200

  @Tenant
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch Tenant Details with ID
    Then The Tenant response status code should be 200

  @Tenant
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update Tenant
    Then The Tenant response status code should be 200
    Then Validate  Tenant API DB for db "social_comments_model_piqa" collection "Tenant" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Tenant
  Scenario: To verify that after PATCH data should get update in DataBase
    When Update Patch Tenant
    Then The Tenant response status code should be 200
    Then Validate  Tenant API DB for db "social_comments_model_piqa" collection "Tenant" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Custom_Queries_For_Tenant
  Scenario: To verify that after GET request ExistsByName
    When ExistsByName For Tenant
    Then I validate Tenant response is "true"
    Then The Tenant response status code should be 200

  @Tenant
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete Tenant with ID
    Then The Tenant response status code should be 204

  @Negative_scenarioes_for_Tenant
  Scenario: To verify that after GET with ID fetched correct data (Which is already deleted)
    When Fetch Tenant Details with ID
    Then The Tenant response status code should be 200

  @Negative_scenarioes_for_Tenant
  Scenario: To verify that after PUT request data should get update in DataBase (which is already deleted)
    When Update Tenant
    Then The Tenant response status code should be 200
