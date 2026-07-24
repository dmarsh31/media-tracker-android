# Week 9 Reflection

**Name: Dustin M.** 
**Date: 7/23/26**

---

## Commits This Week

<!-- Paste a link to your commits for this week. The easiest way: go to your repo on GitHub,
     click "commits", and copy the URL after filtering by your name or branch. -->

******Link: https://github.com/dmarsh31/media-tracker-android/pull/13**

---

## Code Review

<!-- Every week you leave a review on a pod mate's pull request. Fill in both parts below.
     Part 1 is the link — I will verify the review exists on GitHub.
     Part 2 is your written assessment — what you actually looked at and what you found. -->

******Reviewed:** *Nathan Perfetti*
**Link to my review: https://github.com/perfettiful/media-tracker-android/pull/12**

### What I Looked At
    The media detail screen buttons and the api call that they were wired to. I also looked at the 
    library screen and the api calls connected with that

<!-- Walk through the code you reviewed. What was the PR trying to do? Which files or
     functions did you focus on? -->

### What I Noticed
    The api calls looked fine and the screens looked good exept, in his media detail he dosent dissable the 
    save button and it can be spammed. this could leave the ui/server in a unexpected state. Everything else
    I looked at looked good, i also saw i was tring out the optimistic update pattern you talked about in class
    didnt looked finished though
<!-- Be specific. Did you spot a potential bug? A pattern that could cause problems? Something
     done well that you want to call out? "I looked at the ViewModel and everything seemed fine"
     is not specific enough. Name the thing you noticed and explain why it matters. -->

### Comments I Left
    i would just disable or have some optimistic update pattern for the save button on media detail screen
<!-- Briefly summarize the comments you left on the PR. If you left a positive comment,
     say what it was. If you left a suggestion, say what you suggested and why. -->

---

## One Thing I Understood More Deeply
     I am understanding the CRUD workflow more now and how to interact with the database. the optimistic update pattern
    is another quality of life feature that i never tought of, but now i see its importance for a production app with real
    users. overall connecting ui and CRUD methods is making me think more and more on ways the user could break the app
    and makes me try and think of safe ways to implement these methods
<!-- Be specific. Don't write "I learned about ViewModels." Write what specifically clicked —
     what was confusing before, what made it make sense, and how you'd explain it to someone else.
     There are no wrong answers here. -->

---

## One Thing I'm Still Confused About
    When i should refresh my client data from api or just change the client data and send the api call. 
    for example in the library screen if someone changes a status should i just update the client list and 
    make the api and rollback if the api call fails (is that the proper optimistic update pattern).
<!-- Be honest. This is the most useful part of the reflection for me — it tells me where to
     spend more time in class. You will not lose points for being confused. -->

---

## Anything Else *(optional)*
    nope
<!-- Did you help a pod mate work through something? Did you discover something cool or frustrating?
     Did something from a previous week finally click? This is a good place to put it. -->

---

## Rubric

*You don't need to self-assess — this is here so you know what I'm looking at.*

| Section | Points | Full Credit | Half Credit | No Credit |
|:---|:---:|:---|:---|:---|
| **Reflection** | 10 | Specific, honest responses to "More Deeply" and "Still Confused" sections. Shows genuine thinking — not just "I learned X." | Responses are present but vague or generic ("I got better at Compose"). | Missing or one-word answers. |
| **Code Review** | 10 | Specific observation about the code with explanation of why it matters (or a substantive positive comment). Link to review present and verified. | A question or comment that shows you read the code, but lacks explanation. | "Looks good!" or equivalent. Missing link. Review not found on GitHub. |
| **Total** | **20** | | | |

**A note on the code review score:** I check that the review actually exists on GitHub before grading. The written summary here and the GitHub comment should match. If the review isn't there, the written summary can't earn credit.
