# Week 12 Reflection — Bonus Feature Sprint (Week 2 of 2, Final)

*Second and last week of bonus feature work. Week 13 has no build time — this is the last chance to get your feature demo-ready before Week 14. This template replaces the standard weekly reflection, same as last week.*

**Name:** Dustin M.
**Date:** 08/06/26
**My assigned bonus feature:** *Write Review*

---

## Commits This Week

**Link:** https://github.com/dmarsh31/media-tracker-android/pull/15

---

## Code Review

**Reviewed:** *Nathan Perfetti*
**Link to my review:** https://github.com/perfettiful/media-tracker-android/pull/14

### What I Looked At
I mainly focused on the priorities screen and view model and the library screen and view model I
looked at his test file as well. comparing it to the priorities.md on d2l

### What I Noticed
drag and reorder was implemented and looked good they also correctly distinguish priority from orderIndex
as the .md stated. One problem I saw was in the priorities screen he saves the order on a drag cancel which
I would expect to restore the original order. In his test file he also had extensive coverage on reordering, 
overall his bonus feature looked great.

### Comments I Left
-should onDragCancel call saveOrder(), I would expect it to restore the original order

-Nice having the 5-item limit enforced in the ViewModel too instead of relying only on the disabled
menu item. That should help prevent stale UI state from attempting to add a sixth priority.

-Nice quality of life feature, allowing users to still edit the priorities

---

## Bonus Feature — Final Status

<!-- Be concrete and honest. This is your last chance to flag something before demos.
     What does your feature actually do, end to end, right now? What's polished vs. rough?
     Is there anything you know is broken or half-done that you want on my radar before Week 14? -->

**What works end-to-end, right now:**
The reviews are complete to all specs in the .md file, the only thing that I did "compromise" on is
on the 409 double submit for a review, instead I avoided it all together and have a different popup for 
if the user has already reviewed a media, this then prefills the write review screen with the old review and.
lets the user change it.

**Tests written for this feature:**
I decided to do the star row, it only has one test which tries and presses star 4 and check to see 
if the value changes to 4.

**Known gaps or rough edges going into demos:**
at the beginning I didn't add extra loading for the reviews so it only shows the first 5
because I didn't think you would see more than 5 anyway, I am planning to fix it but if
this is still here I probably didn't have time


---

## One Thing I Understood More Deeply
I have learned this in other classes too but having a plan for your execution is CRUCIAL, In this bonus feature 
I would think of a way to show the user how to edit their review 3-4 times and I kept changing things because as I 
was making it I realized there was a better way to do it. Thinking of the complete "flow" of a feature helps (me at least) 
catch these silly slip ups early before I start working. I also have only done testing one other time so 
doing that gave me a little more experience with testing

<!-- Looking back across both bonus feature weeks — not just this week — what's the one thing that
     actually shifted in how you think about building a feature from scratch, start to finish? -->

---

## One Thing I'm Still Confused About
this week went pretty smooth, the time I felt like I was doing something wrong is when I was reusing my write review screen.
I wanted the title and the post button to change to Edit Review and Update, I just made them variables and changed them
by checking if the user has already reviewed the media, but it felt bulky and made me think there was a better solution.

---

## Anything Else *(optional)*
no

<!-- Anything about the bonus feature sprint as a whole — the two-week format, being assigned a
     feature rather than choosing it, whatever's on your mind — is fair game here. -->

---

## Rubric

*You don't need to self-assess — this is here so you know what I'm looking at.*

| Section | Points | Full Credit | Half Credit | No Credit |
|:---|:---:|:---|:---|:---|
| **Reflection** | 10 | Honest final-status report — what works end-to-end, what's rough, what's tested — plus a specific, genuine "Understood More Deeply" that reflects on the sprint as a whole, not just this week. | Present but vague, or only reports on this week rather than the feature's overall state. | Missing or one-word answers. |
| **Code Review** | 10 | Specific observation about the code with explanation of why it matters (or a substantive positive comment). Link to review present and verified. | A question or comment that shows you read the code, but lacks explanation. | "Looks good!" or equivalent. Missing link. Review not found on GitHub. |
| **Total** | **20** | | | |

**A note on the code review score:** same as every other week — I check the link before grading.
