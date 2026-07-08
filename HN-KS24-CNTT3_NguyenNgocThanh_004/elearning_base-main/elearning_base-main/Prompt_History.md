# Nhiệm vụ 1:

## Part 1: 
Based on this source code, create an SRS.md file and include the following content in it.
* Data Structure Design: Identify the additional attributes that need to be added to the existing Entities to store reputation. Determine the new Entities required to manage questions, answers, and vote history (to ensure that each user can vote only once per answer).
* Data Synchronization Rules (Trigger/Cascade Logic): Define the processing logic that is executed whenever a vote action (upvote/downvote) occurs. Specify which data must be updated simultaneously (e.g., the answer's vote count and the author's reputation score) according to the scoring rules provided by the client.
* Penalty Rules: Clearly define the validation logic in the answer submission workflow to enforce answering permissions. Users whose reputation does not meet the required threshold must be prevented from submitting answers.

## Part 2: 
"The system shall provide a Q&A forum for each course, similar to Stack Overflow, to encourage student engagement. Users can post questions and submit answers. Other users may upvote or downvote each answer. The reputation system shall award +5 reputation points for each upvote and deduct 2 reputation points for each downvote. If a user's reputation drops below 0, the system shall automatically suspend the user's ability to post new answers until the restriction is lifted."

This section describes the new client feature for programming purposes. Check if the newly created SRS.md file contains a link to the displayed request.

# Nhiệm vụ 2:

## Part 1:
From the newly created SRS.md document, program the features into the base code according to the requirements: Requirement 1

Update the existing Entities and add any missing Entities and Repositories according to your database design.

## Part 2: 
Continuing from the previous section, please complete requirement 2.Requirement 2

Implement the Service layer to handle the core business logic:

Implement the methods for posting questions and submitting answers, ensuring they strictly follow the previously analyzed penalty rules.
Implement the voting functionality according to the defined reputation increase/decrease rules. Transactions must be used to guarantee data consistency when updating multiple related tables.

## Part 3: 
Continuing from the previous section, please complete requirement 3.Requirement 3

Implement the Controller layer to expose the required APIs for learners to participate in the Q&A system.

## Part 4:

Create comprehensive test scenarios for the following business workflow so that I can run the project and verify its behavior:

Use multiple user accounts to vote on the same answer.
Verify that reputation points are updated correctly based on the voting rules (+5 for each upvote and -2 for each downvote).
Confirm that a user is automatically restricted from performing privileged actions (such as posting new answers) when their reputation falls below zero.
Include clear preconditions, step-by-step test procedures, expected results, and edge cases to ensure the feature works correctly.

## Part 5:
Exception handling

Add or update the Global Exception Handler. When the system detects that a user attempts to submit an answer while their reputation < 0, the API must return an HTTP 403 (Forbidden) status code along with a clear and standardized error message for the frontend to handle appropriately.

