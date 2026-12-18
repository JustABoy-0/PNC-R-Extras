# PNC-R-Extras
This mod was made partly in MCreator. (was used for gradle setup but code was done in VS Code).
This mod adds 3 new Programmer Puzzle Pieces including: the "Condition: Text" piece, the "Set Variable" piece and the "Run Command" piece. 
It adds more amror upgrade slots (5 more) but is very buggy (BETA) so use orginal ones first. Textures for new slots are VERY buggy and may not appear, take backups. 
It also adds A new text variable with the prefix "&"-player global and "&&" server global. 
The new text variable may be confusing, so here is a simple guide on how to use it:
To display it in a remote put in the label ```"${&your_player_var}"``` / ```"${&&your_server_var}"```, do the same in a drone text field if you want to use it in a drone.
To edit the text use the new Set Variable piece to join sub-strings, set it to a defined text piece, repeat it, etc or use the new text box in the remote.
To get the text box in the remote tou must get a label and put your var with no $ or {} just "&your_var" and you can put "&your_var:60" to make it 60 px long or ":30" any number really. 
There is also a new command system that you can put PNC:R or the text vars into eg ```"/pncrun tp JustABoy ${#my_home}"``` or ```"/pncrun give ${&&target_player} torch 64"```.
You can also get/set these text vars with /pnctext. 
And last is how to use the new kind of confusing Set Variable piece:
There are 3 inputs, the first two are where you add/subtract/divide/mul/set between, the third is the output variable. Right-click to cycle modes.
Also the GPS area tool will now work like this: Right-click once to set P1 and the second Right-click wil set P2 and shift-click to open the GUI.
WARNING: do not press I on the new programming puzzles unless you want a 
```NullPointerException```
 and crash as the info has not been linked to the manual.
