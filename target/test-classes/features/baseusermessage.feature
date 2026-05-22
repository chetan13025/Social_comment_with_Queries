Feature: BaseUserMessage

  @BaseUserMessage
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @BaseUserMessage
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @BaseUserMessage
  Scenario: To verify that after POST request data should ger create
    Given I have a BaseUserMessage
    When Create a BaseUserMessage using existing MessageId
    Then The BaseUserMessage response status code should be 201
    Then Validate BaseUserMessage API DB for db "social_comments_model_piqa" collection "BaseUserMessage" excludingEverywhere "messageid" excludeFromRequest "id,createddate,isremoved,updateddate"

  @BaseUserMessage
  Scenario: To verify that after GET request all data should fetched
    When Fetch All BaseUserMessage Details
    Then The BaseUserMessage response status code should be 200

  @BaseUserMessage
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch BaseUserMessage Details with ID
    Then The BaseUserMessage response status code should be 200

  @BaseUserMessage
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update BaseUserMessage
    Then The BaseUserMessage response status code should be 200
    Then Validate BaseUserMessage API DB for db "social_comments_model_piqa" collection "BaseUserMessage" excludingEverywhere "messageid" excludeFromRequest "id,createddate,isremoved,updateddate"

  @BaseUserMessage
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch BaseUserMessage
    Then The BaseUserMessage response status code should be 200
    Then Validate BaseUserMessage API DB for db "social_comments_model_piqa" collection "BaseUserMessage" excludingEverywhere "messageid" excludeFromRequest "id,createddate,isremoved,updateddate"

  @Custom_Queries_For_BaseUSerMessage
  Scenario: To verify that after get FindByMessageIdAndIsRemovedFalse
    When FindByMessageIdAndIsRemovedFalse For BaseUserMessage
    Then The BaseUserMessage response status code should be 200

  @BaseUserMessage
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete BaseUserMessage with ID
    Then The BaseUserMessage response status code should be 204

  @Negative_scenarioes_for_BaseUsermessage
  Scenario: To verify that after GET with ID fetched correct data (Which is already deleted)
    When Fetch BaseUserMessage Details with ID
    Then The BaseUserMessage response status code should be 200

  @Negative_scenarioes_for_BaseUsermessage
  Scenario: To verify that after PUT request data should get update in DataBase (Which is already deleted)
    When Update BaseUserMessage
    Then The BaseUserMessage response status code should be 200
