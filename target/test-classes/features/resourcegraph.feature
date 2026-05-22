Feature: ResorceGraph API testing

  @ResourceGraph
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201
    Then Validate API DB for db "social_comments_model_piqa" collection "ResourceGraph" excludingEverywhere "resourceregistries.*,deleted" excludeFromRequest "id,created_date"

  @ResourceGraph
  Scenario: To verify that after GET request all data should fetched
    When Fetch All ResourceID Details
    Then The Resource response status code should be 200

  @ResourceGraph
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch resourceID Details with ID
    Then The Resource response status code should be 200

  @ResourceGraph
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update ResourceID
    Then The Resource response status code should be 200
    Then Validate API DB for db "social_comments_model_piqa" collection "ResourceGraph" excludingEverywhere "resourceregistries.*,deleted" excludeFromRequest "id,created_date"

  @ResourceGraph
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch ResourceID
    Then The Resource response status code should be 200
    Then Validate API DB for db "social_comments_model_piqa" collection "ResourceGraph" excludingEverywhere "resourceregistries.*,deleted" excludeFromRequest "id,created_date"

  @Custom_Queries_For_ResourceGraph
  Scenario: To verify that after GET request ExistsByResourceId
    When ExistsByResourceId For resourceID
    Then I validate response is "true"
    Then The Resource response status code should be 200

  @Custom_Queries_For_ResourceGraph
  Scenario: To verify that after GET request FindByResourceId
    When FindByResourceId For resourceID
    Then The Resource response status code should be 200

  @ResourceGraph
  Scenario: To verify that after DELETE requet data should get removed from DataBase
    When Delete ResourceID with ID
    Then The Resource response status code should be 204

  @Negative_Scenarioes_for_ResourceGraph
  Scenario: To verify that after GET with ID fetched correct data (Which is already deleted)
    When Fetch resourceID Details with ID
    Then The Resource response status code should be 200

  @Negative_Scenarioes_for_ResourceGraph
  Scenario: To verify that after PUT request data should get update in DataBase (which is already deleted)
    When Update ResourceID
    Then The Resource response status code should be 200
