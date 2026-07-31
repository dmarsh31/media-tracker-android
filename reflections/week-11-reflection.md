# Week 11 Reflection — Bonus Feature Sprint (Week 1 of 2)

*This week's reflection is different from the standard template. We're not doing Profile this week — instead, this is the first of two weeks building your assigned bonus feature (Write Review, Quotes, or Priorities). See `reflection-instructions.md` for naming/submission rules, which are unchanged; only the content below differs.*

**Name: Dustin**
**Date: 7/30/2026**
**My assigned bonus feature:** *Write Review*

---

## Commits This Week

<!-- Paste a link to your commits for this week. -->
 
**Link:**https://github.com/dmarsh31/media-tracker-android/pull/14

---

## Code Review

<!-- Code review continues as normal — same pod rotation, regardless of which bonus feature you or your pod mate are building. -->

**Reviewed:** *Nathan Perfetti*
**Link to my review:** https://github.com/perfettiful/media-tracker-android/pull/13

### What I Looked At
    Firstly looked at the new api methods GET /priorities and PUT /priorities and the repository to see if they were used 
    properly. The new PrioritiesScreen and PrioritiesViewModel, and the changes to LibraryScreen and LibraryViewModel
    mainly the parts where the user assigns a priority, Checked the navigation changes to make sure the new screen is reachable from the Library screen.


### What I Noticed
    I looked at the prioity.md to see if all the features for week 1/2 were ready and good. There were 2 things I noticed though 
    when using the SetPriorityDialog the default value is always "" for both hours and notes, if there is already a priority set
    that data disappears. next I noticed in his api repository he returns null and false for errors the UI wont be able to 
    tell what the error was


### Comments I Left
    overall looks good, great start for week 2/2 aswell
    
    seperate comments
    -api looks good, but just returns null and false, ui cant tell error. (does this really matter for use case though)
    -overall looks good, but if you edit an item that already has data for hours and notes it resets to "", just minor QOL
---

## Bonus Feature Progress

<!-- This is the most important section this week. Be concrete: which endpoint(s) did you wire?
     What's actually showing on screen with real data? What's still stubbed or fake?
     "I worked on my bonus feature" is not an answer. "I got POST /quotes working from Media Detail
     and quotes show up in a list on my profile, but I haven't wired edit or delete yet" is. -->

**What's working:** The API post and get are up you can see the reviews on the mediaDetail screen and the new
review screen works as intended with error handling for no stars and already reviewed items. I also pulled the 
Star row composable out to its own class like the guideline said. In all im all caught up to the week 1 target
on the bonus-feature-reviews.md

**What's still stubbed, fake, or not started:** currently I have no way of deleting or editing the reviews.
I also have no state for the reviews on the mediaDetailScreen they just pop in. I also have no tests on the starRatingRow like
it suggests in the .md

**What I'm blocked on, if anything:** nothing yet

---

## One Thing I Understood More Deeply
    Error handeling was the main thing that I spent time on this week and learned more about, for a 409 response code ment
    the user already posted a review, so i decided to make my own exeption class to throw and catch when it was detected,
    this was so the Repository didnt bunch it in with the other error codes. With my pod mates review I also am thinking alot more
    about user quality of life, like dimming out the post review button till the user is allowed to post instead of erroring out


<!-- Be specific. What clicked this week, building your own feature instead of following a handout step-by-step? -->

---

## One Thing I'm Still Confused About
    The main problem i had this week is the screen, I could not make a preview for my screen because i could
    not find out how to make it work with api reliant data so i had to keep refreshing the app to see my changes.
    but besides that I felt build out this feature went nicely 

<!-- Be honest. This tells me where to spend time in class next week. -->

---

## Anything Else *(optional)*
    no this week went smoothly
---

## Rubric

*You don't need to self-assess — this is here so you know what I'm looking at.*

| Section | Points | Full Credit | Half Credit | No Credit |
|:---|:---:|:---|:---|:---|
| **Reflection** | 10 | Concrete progress report (what's wired, what's not) plus specific, honest "Understood More Deeply" and "Still Confused" sections. | Present but vague — "I worked on my feature" with no specifics on what's actually working. | Missing or one-word answers. |
| **Code Review** | 10 | Specific observation about the code with explanation of why it matters (or a substantive positive comment). Link to review present and verified. | A question or comment that shows you read the code, but lacks explanation. | "Looks good!" or equivalent. Missing link. Review not found on GitHub. |
| **Total** | **20** | | | |

**A note on the code review score:** I check that the review actually exists on GitHub before grading. The written summary here and the GitHub comment should match.
