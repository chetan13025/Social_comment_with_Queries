Feature: UserRecipient API testing

  @UserRecipient
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @UserRecipient
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @UserRecipient
  Scenario: To verify that after POST request data should get create
    Given I have a UserRecipient
    When Create a UserRecipient using existing MessageId
    Then The UserRecipient response status code should be 201
    Then Validate UserRecipient API DB for db "social_comments_model_piqa" collection "UserRecipient" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @UserRecipient
  Scenario: To verify that GET request fetched all data
    When Fetch All UserRecipient Details
    Then The UserRecipient response status code should be 200

  @UserRecipient
  Scenario: To verify that GET with ID fetched correct data
    When Fetch UserRecipient Details with ID
    Then The UserRecipient response status code should be 200

  @UserRecipient
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update UserRecipient
    Then The UserRecipient response status code should be 200
    Then Validate UserRecipient API DB for db "social_comments_model_piqa" collection "UserRecipient" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @UserRecipient
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch UserRecipient
    Then The UserRecipient response status code should be 200
    Then Validate UserRecipient API DB for db "social_comments_model_piqa" collection "UserRecipient" excludingEverywhere "null" excludeFromRequest "id,createddate"

  @Custom_Queries_For_UserRecipient
  Scenario: To verify that after GET request FindByMessageId
    When FindByMessageId UserRecipient
    Then The UserRecipient response status code should be 200

  @UserRecipient
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When Delete UserRecipient with ID
    Then The UserRecipient response status code should be 204

  @Negative_Scenarioes_for_UserRecipient
  Scenario: To verify that GET with ID fetched correct data (Which is already is deleted)
    When Fetch UserRecipient Details with ID
    Then The UserRecipient response status code should be 200

  @Negative_Scenarioes_for_UserRecipient
  Scenario: To verify that after PUT request data should get update in DataBase (Which is aleady deleted)
    When Update UserRecipient
    Then The UserRecipient response status code should be 200
