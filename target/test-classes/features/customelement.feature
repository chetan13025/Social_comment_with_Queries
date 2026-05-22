Feature: Customelement API testing

  @CustomElement
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @CustomElement
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @CustomElement
  Scenario: To verify that after POST request data should get create
    Given I have a CustomElement
    When Create a CustomElement using existing MessageId
    Then The CustomElement response status code should be 201
    Then Validate CustomElement API DB for db "social_comments_model_piqa" collection "CustomElement" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @CustomElement
  Scenario: To verify that after GET request fetched all data
    When Fetch All CustomElement Details
    Then The CustomElement response status code should be 200

  @CustomElement
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch CustomElement Details with ID
    Then The CustomElement response status code should be 200

  @CustomElement
  Scenario: To verify that after PUT request data should get update in Database
    When Update CustomElement
    Then The CustomElement response status code should be 200
    Then Validate CustomElement API DB for db "social_comments_model_piqa" collection "CustomElement" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @CustomElement
  Scenario: To verify that after PATCH request data should get update in Database
    When Update Patch CustomElement
    Then The CustomElement response status code should be 200
    Then Validate CustomElement API DB for db "social_comments_model_piqa" collection "CustomElement" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Custom_Queries_For_CustomElement
  Scenario: To verify that after GET requet FindByMessageIdAndIsRemovedFalse
    When FindByMessageIdAndIsRemovedFalse CustomElement
    Then The CustomElement response status code should be 200

  @CustomElement
  Scenario: To verify that after DELETE request data should get removed from dataBase
    When Delete CustomElement with ID
    Then The CustomElement response status code should be 204

  @Negative_scenarioes_for_Customelement
  Scenario: To verify that after GET with ID fetched correct data ( which is already deleted)
    When Fetch CustomElement Details with ID
    Then The CustomElement response status code should be 200

  @Negative_scenarioes_for_Customelement
  Scenario: To verify that after PUT request data should get update in Database (Which is already deleted)
    When Update CustomElement
    Then The CustomElement response status code should be 200
