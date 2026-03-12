Feature: Message API testing

  @Message
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @Message
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201
    Then Validate Message API DB for db "social_comments_model_piqa" collection "Message" excludingEverywhere "attachments,customtags,userrecipients,customelements,baseusermessages,resourcegraphresourceregistries,resourcegraphresourceid,customtemplates" excludeFromRequest "id,createddate,updateddate"

  @Message
  Scenario: To verify that GET request fetched all data
    When Fetch All Message Details
    Then The Message response status code should be 200

  @Message
  Scenario: To verif that  GET with ID request fetched correct data
    When Fetch Message Details with ID
    Then The Message response status code should be 200

  @Message
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update Message
    Then The Message response status code should be 200
    Then Validate Message API DB for db "social_comments_model_piqa" collection "Message" excludingEverywhere "attachments,customtags,userrecipients,customelements,baseusermessages,resourcegraphresourceregistries,resourcegraphresourceid,customtemplates" excludeFromRequest "id,createddate,updateddate"

  @Message
  Scenario: To verify that after PATCH request data should get update in  DataBase
    When Update Patch Message
    Then The Message response status code should be 200
    Then Validate Message API DB for db "social_comments_model_piqa" collection "Message" excludingEverywhere "attachments,customtags,userrecipients,customelements,baseusermessages,resourcegraphresourceregistries,resourcegraphresourceid,customtemplates" excludeFromRequest "id,createddate,updateddate"

  @Message
  Scenario: To verify that after DELETE request data should get reomved from DataBase
    When Delete Message with ID
    Then The Message response status code should be 204

  @Negative_scenarioes_for_Message
  Scenario: To verif that  GET with ID request fetched correct data (Which is already deleted)
    When Fetch Message Details with ID
    Then The Message response status code should be 200

  @Negative_scenarioes_for_Message
  Scenario: To verify that after PUT request data should get update in DataBase (Which is already deleted)
    When Update Message
    Then The Message response status code should be 200
