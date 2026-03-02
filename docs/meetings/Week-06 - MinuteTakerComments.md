
| Key  |  Value |
| ---   | --- |
| Date : | 18-12-2024 |
| Time : | 16:45 - 17:30 |
| Location : | PC Hall 3, Drebbelweg |
| Chair | Vlad Haivas |
| Minute Taker | Calin Cojocaru |
| Attendees : | Mees Leguit, Jerzy Karremans, Anuvrat Patil, Efe Erdem |
# Agenda Items :

  

## Introduction

### Opening by chair. (1 min)

### Check-in: How is everyone doing? (3 mins)
+ Holiday is coming!

### Announcements by the team (if any). (4 mins)

+ Vlad implemented markdown

+ Calin implemented search on the front end (still buggy) 

+ Jerzy added the add/remove notes

+	Efe did endpoints
+ Mees did editing titles and the UI for it (not fully functional yet) 
+ Anuvrat add function was fixed & added a bunch of tests (for edge-cases especially)

### Approval of the agenda: Does anyone have any additions? (1 mins)

+	Removing notes when there is none gives a ton of errors</b>

 ### Announcements by the TA. (7 min)

+ Group specific: no minutes from the previous meeting (Mees put it on!!!!)</b>

+ Buddycheck: really follow the AID model, TA passed us but he was really nice compared to other TA's

+ Code review: Really pay attention to feedback and the criteria rather than just meeting the basic and bonus requirements (there was also a bug where some couldn't see )

+ Meetings: everybody should roughly speak equally

+  Knockout Criteria:
	+ Anuvrat has a warning
	+ No one failed the course (hooray!)

  

## Content

### Discuss what basic requirements we are still lacking (7 mins)

 + Changing the title

+ Synchronization (saving the note content in the server)

+ Local CSS (i.e. allow the user to write CSS for their notes)

### Discuss whether there are still some basic requirements we would like to improve (5 mins)

+ !BUG -> TextBox should be on multiple lines

+ Responsiveness is not great (not proportionate for window size)

+ Search needs to be greatly improved on the front end

+ Highlight the matches

+ Create a navigation system to the search matches (lower priority)

+ Note summaries

+ Merge the 2 arrays for id and listView into one

+ !BUG -> Fix remove notes error

+ We should not allow duplicate titles (make an alert for it)

+ Work on the accessibility requirements (lower priority)

+ Test whether or not we can run 10 instances of Client

+ Saving the notes


### Decide the next features we should work on during the break + a general vision on what we would like to have before the start of week 7 (+ assigns) (10 mins)

+ Get a working version for each basic requirements
	
+ Get started working on extra requirements

+ Make note collections (i.e. folders basically) system

+ Embedded files (add, delete, docs, pics, etc.)

+ Tags + note references to other notes

+ Automated change sync (i.e. multiple users changing the same note live)

+ Multiple languages (should put all UI texts in separate notes from the code)

+ Should make default notes when booting up the server (mainly for testing)

### To do in the future:
+ responsiveness
+ accessibility
+ Testing whether the app runs on at least 10 clients
## Ending + summary

TODOs:

| Jerzy                          | Calin      | Mees                                     | Efe            | Anuvrat             | Vlad |
|--------------------------------|------------|-----------------------------------------|----------------|---------------------|--|
| Fix textbox                   | Fix search | Fix note title                          | Note summaries | !BONUS - MultiCollections | !BONUS - do embedded files|
| Fix deleting nothing           |            | No duplicate titles (alert the user)    | Accessibility  |                     |
| Saving notes                   |            | Multiple languages (+ translation files)|                |                     |
| Link files (note references)   |            |                                         |                |                     |
