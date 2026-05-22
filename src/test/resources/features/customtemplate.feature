Feature: CustomTemplate API testing

  @CustomTemplate
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @CustomTemplate
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @CustomTemplate
  Scenario: To verify that after POST request data should get create
    Given I have a CustomTemplate
    When Create a CustomTemplate using existing MessageId
    Then The CustomTemplate response status code should be 201
    Then Validate CustomTemplate API DB for db "social_comments_model_piqa" collection "CustomTemplate" excludingEverywhere "null,usercustomtemplates" excludeFromRequest "id,createddate,updateddate"

  @CustomTemplate
  Scenario: To verify that after GET request all data should fetched
    When Fetch All CustomTemplate Details
    Then The CustomTemplate response status code should be 200

  @CustomTemplate
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch CustomTemplate Details with ID
    Then The CustomTemplate response status code should be 200

  @CustomTemplate
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update CustomTemplate
    Then The CustomTemplate response status code should be 200
    Then Validate CustomTemplate API DB for db "social_comments_model_piqa" collection "CustomTemplate" excludingEverywhere "null,usercustomtemplates" excludeFromRequest "id,createddate,updateddate"

  @CustomTemplate
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch CustomTemplate
    Then The CustomTemplate response status code should be 200
    Then Validate CustomTemplate API DB for db "social_comments_model_piqa" collection "CustomTemplate" excludingEverywhere "null,usercustomtemplates" excludeFromRequest "id,createddate,updateddate"

  @Custom_Queries_For_CustomTemplate
  Scenario: To verify that after GET request FindByMessageIdAndIsRemovedFalseOrderByIdDesc
    When FindByMessageIdAndIsRemovedFalseOrderByIdDesc For CustomTemplate
    Then The CustomTemplate response status code should be 200

  @Custom_Queries_For_CustomTemplate
  Scenario: To verify that after GET request FindByMessageIdAndIsCurrentAndIsRemovedFalse
    When FindByMessageIdAndIsCurrentAndIsRemovedFalse For CustomTemplate
    Then The CustomTemplate response status code should be 200

  @CustomTemplate
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete CustomTemplate with ID
    Then The CustomTemplate response status code should be 204

  @Negative_scenarioes_for_CustomTemplate
  Scenario: To verify that after GET with ID fetched correct data (Which is already deleted)
    When Fetch CustomTemplate Details with ID
    Then The CustomTemplate response status code should be 200

  @Negative_scenarioes_for_CustomTemplate
  Scenario: To verify that after PUT request data should get update in DataBase (Which is already deleted)
    When Update CustomTemplate
    Then The CustomTemplate response status code should be 200
