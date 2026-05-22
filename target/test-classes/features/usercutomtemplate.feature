Feature: UserCutomTemplate API testing

  @UserCustomTemplate
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @UserCustomTemplate
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @UserCustomTemplate
  Scenario: To verify that after POST request data should get create
    Given I have a CustomTemplate
    When Create a CustomTemplate using existing MessageId
    Then The CustomTemplate response status code should be 201

  @UserCustomTemplate
  Scenario: To verify that after POST request data should get create
    Given I have a UserCustomTemplate
    When Create a UserCustomTemplate using existing CustomTemplateId
    Then The UserCustomTemplate response status code should be 201
    Then Validate UserCustomTemplate API DB for db "social_comments_model_piqa" collection "UserCustomTemplate" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @UserCustomTemplate
  Scenario: To verify that GET request fetched all data
    When Fetch All UserCustomTemplate Details
    Then The UserCustomTemplate response status code should be 200

  @UserCustomTemplate
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch UserCustomTemplate Details with ID
    Then The UserCustomTemplate response status code should be 200

  @UserCustomTemplate
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update UserCustomTemplate
    Then The UserCustomTemplate response status code should be 200
    Then Validate UserCustomTemplate API DB for db "social_comments_model_piqa" collection "UserCustomTemplate" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @UserCustomTemplate
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch UserCustomTemplate
    Then The UserCustomTemplate response status code should be 200
    Then Validate UserCustomTemplate API DB for db "social_comments_model_piqa" collection "UserCustomTemplate" excludingEverywhere "null" excludeFromRequest "id,createddate"

  #@Custom_Queries_For_UserCustomTemplate
  #Scenario: TO verify that after GET request findByCustomTemplateIdAndId
   # When FindByCustomTemplateIdAndId For UserCustomTemplate
    #Then The UserCustomTemplate response status code should be 200

  @Custom_Queries_For_UserCustomTemplate
  Scenario: To verify that after GET request FindByCustomTemplateIdAndId
   When FindByCustomTemplateIdInAndTypeAndUserId For UserCustomTemplate
  Then The UserCustomTemplate response status code should be 200

  @UserCustomTemplate
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete UserCustomTemplate with ID
    Then The UserCustomTemplate response status code should be 204

  @Negative_scenarioes_for_UserCustomTemplate
  Scenario: To verify that after GET with ID fetched correct data (Which is already is deleted)
    When Fetch UserCustomTemplate Details with ID
    Then The UserCustomTemplate response status code should be 200

  @Negative_scenarioes_for_UserCustomTemplate
  Scenario: To verify that after PUT request data should get update in DataBase (Which is already is deleted)
    When Update UserCustomTemplate
    Then The UserCustomTemplate response status code should be 200
