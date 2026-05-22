Feature: Reaction API testing

  @Reaction
  Scenario: To verify that after POST request data should get create
    Given I have a ResourceID
    When Create New ResourceID
    Then The Resource response status code should be 201

  @Reaction
  Scenario: To veify that after POST request data should get create
    Given I have a Message
    When Create a Message using existing ResourceId
    Then The Message response status code should be 201

  @Reaction
  Scenario: TO verify that after POST request data should get create
    Given I have a Reaction
    When Create a Reaction using existing MessageId
    Then The Reaction response status code should be 201
    Then Validate Reaction API DB for db "social_comments_model_piqa" collection "Reaction" excludingEverywhere "messageattachments,messagecustomtags,messagecustomtemplates,messageuserrecipients,messagecustomelements,messagebaseusermessages,messageresourcegraphid,messageresourcegraphresourceregistries,messageresourcegraphresourceid,messagehascustomtemplate,messagedecoratorlayer,messagehasuserrecipient,messagehaschildren,messageisedited,messageupdateddate,messagecontent,messagehasattachment,messageisremoved,messagemessagetype,messagecaseid,messageuserid,messagerootmessageid,messageparentid,messageexternalidentifiers,messagecreateddate,messageflagstatus,messagerolename,messagehascustomelement,messagehasreaction,messagehascustomtag,messagemessageprivacy" excludeFromRequest "id"

  @Reaction
  Scenario: To verify that after GET request all data should fetched
    When Fetch All Reaction Details
    Then The Reaction response status code should be 200

  @Reaction
  Scenario: To verify that after GET with ID fetched correct data
    When Fetch Reaction Details with ID
    Then The Reaction response status code should be 200

  @Reaction
  Scenario: To verify that after PUT request data should get update in DataBase
    When Update Reaction
    Then The Reaction response status code should be 200
    Then Validate Reaction API DB for db "social_comments_model_piqa" collection "Reaction" excludingEverywhere "messageattachments,messagecustomtags,messagecustomtemplates,messageuserrecipients,messagecustomelements,messagebaseusermessages,messageresourcegraphid,messageresourcegraphresourceregistries,messageresourcegraphresourceid,messagehascustomtemplate,messagedecoratorlayer,messagehasuserrecipient,messagehaschildren,messageisedited,messageupdateddate,messagecontent,messagehasattachment,messageisremoved,messagemessagetype,messagecaseid,messageuserid,messagerootmessageid,messageparentid,messageexternalidentifiers,messagecreateddate,messageflagstatus,messagerolename,messagehascustomelement,messagehasreaction,messagehascustomtag,messagemessageprivacy,messageresourcegraph" excludeFromRequest "id,updateddate"

  @Reaction
  Scenario: To verify that after PATCH request data should get update in DataBase
    When Update Patch Reaction
    Then The Reaction response status code should be 200
    Then Validate Reaction API DB for db "social_comments_model_piqa" collection "Reaction" excludingEverywhere "messageattachments,messagecustomtags,messagecustomtemplates,messageuserrecipients,messagecustomelements,messagebaseusermessages,messageresourcegraphid,messageresourcegraphresourceregistries,messageresourcegraphresourceid,messagehascustomtemplate,messagedecoratorlayer,messagehasuserrecipient,messagehaschildren,messageisedited,messageupdateddate,messagecontent,messagehasattachment,messageisremoved,messagemessagetype,messagecaseid,messageuserid,messagerootmessageid,messageparentid,messageexternalidentifiers,messagecreateddate,messageflagstatus,messagerolename,messagehascustomelement,messagehasreaction,messagehascustomtag,messagemessageprivacy,messageresourcegraph" excludeFromRequest "id,updateddate"

  @Custom_Queries_For_Reaction
  Scenario: To verify that after GET request CountByMessageIdAndMessageIsRemovedFalse
    When CountByMessageIdAndMessageIsRemovedFalse For Reaction
    # Then I validate Reaction response is "1"
    Then The Reaction response status code should be 200

  @Custom_Queries_For_Reaction
  Scenario: To verify that after FindByMessageIdAndUserIdAndRoleNameAndMessageIsRemovedFalse
    When FindByMessageIdAndUserIdAndRoleNameAndMessageIsRemovedFalse For Reaction
    Then The Reaction response status code should be 200

 # @Reaction
  #Scenario: To verify that after DELETE request data should get removed from DataBase
   # When Delete Reaction with ID
    #Then The Reaction response status code should be 204

  #@Negative_Scenarioes_for_Reaction
  #Scenario: To verify that after GET with ID fetched correct data (Which is already deleted)
   # When Fetch Reaction Details with ID
    #Then The Reaction response status code should be 200

  #@Negative_Scenarioes_for_Reaction
  #Scenario: To verify that after PUT request data should get update in DataBase (Which is already deleted)
   # When Update Reaction
    #Then The Reaction response status code should be 200
