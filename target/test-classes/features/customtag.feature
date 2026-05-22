Feature: CustomTag API testing

  @CustomTag
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @CustomTag
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @CustomTag
  Scenario: To verify that after POST request data should get create
    Given I have a CustomTag
    When Create a CustomTag using existing MessageId
    Then The CustomTag response status code should be 201
    Then Validate CustomTag API DB for db "social_comments_model_piqa" collection "CustomTag" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @CustomTag
  Scenario: To verify that after GET request all data should fetched
    When Fetch All CustomTag Details
    Then The CustomTag response status code should be 200

  @CustomTag
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch CustomTag Details with ID
    Then The CustomTag response status code should be 200

  @CustomTag
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update CustomTag
    Then The CustomTag response status code should be 200
    Then Validate CustomTag API DB for db "social_comments_model_piqa" collection "CustomTag" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @CustomTag
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch CustomTag
    Then The CustomTag response status code should be 200
    Then Validate CustomTag API DB for db "social_comments_model_piqa" collection "CustomTag" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Custom_Queries_For_CustomTag
  Scenario: To verify that after GET request FindByMessageIdAndIsRemovedFalse
    When FindByMessageIdAndIsRemovedFalse For CustomTag
    Then The CustomTag response status code should be 200

  @Custom_Queries_For_CustomTag
  Scenario: TO verify that after GET request FindByMessageIdInAndTypeAndIsRemovedFalse
    When FindByMessageIdInAndTypeAndIsRemovedFalse CustomTag
    Then The CustomTag response status code should be 200

  @CustomTag
  Scenario: To verify that after DELETE request data should get removed form DataBase
    When Delete CustomTag with ID
    Then The CustomTag response status code should be 204

  @Negative_scenarioes_for_CustomTag
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch CustomTag Details with ID
    Then The CustomTag response status code should be 200

  @Negative_scenarioes_for_CustomTag
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update CustomTag
    Then The CustomTag response status code should be 200
