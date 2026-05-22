Feature: Attachment API testing

  @Attachment
  Scenario: To verify that after POST request data should create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @Attachment
  Scenario: To verify that after POST request data should create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @Attachment
  Scenario: To verify that after POST request data should get update in DataBase
    Given I have a Attachment
    When Create a Attachment using existing MessageId
    Then The Attachment response status code should be 201
    Then Validate Attachment API DB for db "social_comments_model_piqa" collection "Attachment" excludingEverywhere "messageid,attachments" excludeFromRequest "id,createddate,isremoved"

  @Attachment
  Scenario: TO verify that after GET request all data shoulde fetch
    When Fetch All Attachment Details
    Then The Attachment response status code should be 200

  @Attachment
  Scenario: To verify that after GET with ID correct data should get fetched
    When Fetch Attachment Details with ID
    Then The Attachment response status code should be 200

  @Attachment
  Scenario: To verify that after PUT request data should get removed from dataBase
    When Update Attachment
    Then The Attachment response status code should be 200
    Then Validate Attachment API DB for db "social_comments_model_piqa" collection "Attachment" excludingEverywhere "messageid,attachments" excludeFromRequest "id,createddate,isremoved"

  @Attachment
  Scenario: To verify that after PATCH request data should get removed from dataBase
    When Update Patch Attachment
    Then The Attachment response status code should be 200
    Then Validate Attachment API DB for db "social_comments_model_piqa" collection "Attachment" excludingEverywhere "messageid,attachments" excludeFromRequest "id,createddate,isremoved"

  @Custom_Queries_For_Attachment
  Scenario: To verify that after GET request FindByMessageIdAndIsRemoved
    When FindByMessageIdAndIsRemoved For Attachment
    Then The Attachment response status code should be 200

  @Attachment
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete Attachment with ID
    Then The Attachment response status code should be 204

  @Negative_scenarioes_for_Attachment
  Scenario: To verify that after GET with ID correct data should get fetched (Which is already deleted)
    When Fetch Attachment Details with ID
    Then The Attachment response status code should be 200

  @Negative_scenarioes_for_Attachment
  Scenario: To verify that after PUT request data should get removed from dataBase (Which is already deleted)
    When Update Attachment
    Then The Attachment response status code should be 200
