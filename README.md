# Welcome to NetNote!

## How to run:
To run the app from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). You can then execute

	mvn clean install

to package and install the artifacts for the three subprojects. Afterwards, you can run ...

	cd server
	mvn spring-boot:run

to start the server or ...

	cd client
	mvn javafx:run

to run the client. Please note that the server needs to be running, before you can start the client.

## How to use (summary below):
With the server open and running the client, you are prompted to the default note saying "Welcome to NetNote!". From then, you can do various things, including:

### 1. Collections

- You can select the note collection<sup>1</sup> you want to use by clicking on the collection selector: the dropdown menu in front of "Collection: "
- You can change which collection your note belongs to by clicking on the collection changer: the dropdown menu next to your "Edit" button
- "\<view all\>" allows you to see all the notes across all note collections
- The "\<default\>" collection is the one you're initially in when you open the app
- "\<edit collections\>" brings you to a menu which allows you to:

  - See each collection's id
  - Add or remove collections
  - Change a collection's name
  - Choose a new collection to become the default one

### 2. Notes

- The menu on the left gives you the list of all notes inside the collection you are in
- The buttons on the bottom left allow you to add or remove notes, or refresh the app to update for potential changes by other users
- Adding a note while on the \<view all\> setting will add the note to the default collection
- The text area in the middle allows you to change the contents of the note
- The box on the right is a markdown parser for the contents of your note,  which are parsed dynamically
- You can edit the title of your note using the "Edit" button. The change should be visible instantly in the note list menu
### 3. Search
- You can use the search bar to filter notes by the presence of your sequence
- You will then only see, inside the list on the left, the list of notes containing at least one match with your search query, along with the numbers of matches found shown on the right of the note
- You can also choose how harsh the matches should be (i.e. if it should be case sensitive and if it should look for that whole word/sequence in particular, without any prefixes or suffixes)
- You can choose whether to search throughout all collections or just the one you are in

### Instruction summary 

- Select and edit note collections using the drop down menu in the top right
- Select a note from the list on the left
- Add, remove notes or refresh your sync with the server using the 3 buttons on the bottom left
- Use the text area in the middle of the screen to change the contents of your note
  - Note contents are dynamically parsed to markdown language in the box on the right
- Press the "Edit" button to change the title
- Open the dropdown next to the "Edit" button to move your note to another collection
- Use the search bar to filter the notes by sequences contained
  - Use the check-boxes for a more precise search

## Shortcuts
| Shortcut       | Purpose                                                        |
|----------------|----------------------------------------------------------------|
| CTRL + N       | add note OR add collection                                     |
| CTRL + R       | refresh                                                        |
| CTRL + DELETE  | remove note OR remove collection                               |
| ESC            | search or cancel                                               |
| ALT+C          | open the collection selector OR the collection picker dropdown |
| CTRL + E       | edit selected note                                             |
| CTRL + T       | open the tags dropdown                                         |
| CTRL + ALT + T | clear tags                                                     |
| ⬆️⬇️⬅️➡️ ENTER | can be used to navigate the app                                |