** Refactoring Report **

- Compiled and tested the code. All tests passed. 
- Analyzed existing functions. Defined the current configuration through characterization tests. Covered several edge cases. 
- I think I found a bug that makes the bot play a wildcard over a valid "skip". Leaving it as is for now. 
- Extracted several code blocks into meaningful functions. 
- Swapped isLegal() repeating definitions with a function call.
- I keep forgetting to add report changes as separate commits, sorry.
- At this point I have tried to extract card effects as separate classes. That way adding a new card would be much easier. Also card effect definitions do not belong in the gameplay loop. Hoever for that I had to either pass it game state variables and handle their changes or make them call Main class itself for the static gamestate variables. None of the options seemed right so I figured it was time to export gameState itself out of Main into a separate class. This also achieved the "Model" portion of Model-View-Controller design pattern. 
- Also I keep running the tests before every commit. Everything is working properly. 
- Since I had the gamestate singled out already I extracted the view and controller logic out of the Main function as well.  In Gameview I put everything that interacts with the player/spectator. The rest of the logic ended up in the controller. The controller sets the player up and runs the main game loop. It is also responsible or bot behavior. 
- Fixed vague variable definitions. Replaced them with meaningful names. Should have probably done this first.
- Player variables vere too spread out. Consolidated all player data into a single players list containing player class objects.  
- Code smells resolved so far: 
	Main class is disassembled
	Game loop code looks shorter because tasks are delegated to other functions. The loop is still the same though because we are not allowed to change behavior. The game is what it is. 
	CLI is fully contained in the View class. It is separated from game logic
	Duplicate legality checks are removed. 
	Cards are abstracted and standardized a bit but they're still primitive-heavy. Will work on that. 
	Parsing is no longer mixed with validation 
	scoring is no longer mixed with game completion. (fixed in the batch commit)
	Bot decisions are no longer mixed with rule definitions. (Still, isLegal is checked any time a bot plays. Maybe I should extract bot decisions out of controller and into a bot class.  I guessed the penalty card portion of the code was a safety net because neither the bots nor the player ever reach it so I left isLegal checks with bot deisions for now.)