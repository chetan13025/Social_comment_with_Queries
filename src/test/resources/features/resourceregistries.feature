Feature: ResourceRegistries API testing

  @ResourceRegistries
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @ResourceRegistries
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceRegistries
    When Create a ResourceRegistry using existing ResourceId
    Then The ResourceRegistries response status code should be 201
    Then Validate  ResourceRegistries API DB for db "social_comments_model_piqa" collection "ResourceRegistry" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @ResourceRegistries
  Scenario: To verify that after GET request all data should get fetched
    When Fetch All ResourceRegistriesID Details
    Then The ResourceRegistries response status code should be 200

  @ResourceRegistries
  Scenario: To verify that GET with ID fetched correct data
    When Fetch ResourceRegistriesID Details with ID
    Then The ResourceRegistries response status code should be 200

  @ResourceRegistries
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update ResourceRegistryID
    Then The ResourceRegistries response status code should be 200
    Then Validate  ResourceRegistries API DB for db "social_comments_model_piqa" collection "ResourceRegistry" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @ResourceRegistries
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch ResourceRegistriesID
    Then The ResourceRegistries response status code should be 200
    Then Validate  ResourceRegistries API DB for db "social_comments_model_piqa" collection "ResourceRegistry" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Custom_Queries_For_ResourceRegistries
  Scenario: To verify that after GET request FindByResourceGraphIdAndIsRemovedFalse
    When FindByResourceGraphIdAndIsRemovedFalse For ResourceRegistriesID
    Then The ResourceRegistries response status code should be 200

  @ResourceRegistries
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete ResourceRegistriesID with ID
    Then The ResourceRegistries response status code should be 204

  @Negative_scenarioes_for_ResourceRegistries
  Scenario: To verify that GET with ID fetched correct data (Which is already deleted)
    When Fetch ResourceRegistriesID Details with ID
    Then The ResourceRegistries response status code should be 200

  @Negative_scenarioes_for_ResourceRegistries
  Scenario: To verify that after PUT request data should get update in DataBase (which is already deleted)
    When Update ResourceRegistryID
    Then The ResourceRegistries response status code should be 200
